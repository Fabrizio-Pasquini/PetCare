package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.enums.StatoPrenotazione;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Prenotazione;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO MySQL per gestire le prenotazioni sulla tabella prenotazioni
public class PrenotazioneDaoMySql extends AbstractMySqlDao implements PrenotazioneDAO {

    private static final String SELECT_BASE_PRENOTAZIONI =
            "SELECT id, proprietario_email, animale_id, struttura_id, servizio, "
                    + "data_inizio, data_fine, stato, motivo_rifiuto FROM prenotazioni ";

    private static final String QUERY_TROVA_PER_ID =
            SELECT_BASE_PRENOTAZIONI + "WHERE id = ?";

    private static final String QUERY_TROVA_PER_PROPRIETARIO =
            SELECT_BASE_PRENOTAZIONI + "WHERE proprietario_email = ? ORDER BY id";

    private static final String QUERY_TROVA_PER_STRUTTURA =
            SELECT_BASE_PRENOTAZIONI + "WHERE struttura_id = ? ORDER BY id";

    private static final String QUERY_INSERISCI_PRENOTAZIONE =
            "INSERT INTO prenotazioni (proprietario_email, animale_id, struttura_id, servizio, "
                    + "data_inizio, data_fine, stato, motivo_rifiuto) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String QUERY_AGGIORNA_PRENOTAZIONE =
            "UPDATE prenotazioni SET stato = ?, motivo_rifiuto = ? WHERE id = ?";

    // Salva una nuova prenotazione su MySQL e restituisce l'ID AUTO_INCREMENT generato
    @Override
    public int salva(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile salvare una prenotazione null.");
        }
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     QUERY_INSERISCI_PRENOTAZIONE, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, prenotazione.getProprietarioEmail());
            stmt.setInt(2, prenotazione.getAnimaleId());
            stmt.setInt(3, prenotazione.getStrutturaId());
            stmt.setString(4, prenotazione.getServizio().name());
            stmt.setObject(5, prenotazione.getDataInizio());
            stmt.setObject(6, prenotazione.getDataFine());
            stmt.setString(7, prenotazione.getStato().name());
            stmt.setString(8, prenotazione.getMotivoRifiuto());

            if (stmt.executeUpdate() == 0) {
                throw new DAOException("Inserimento prenotazione fallito: nessuna riga aggiunta.");
            }
            return leggiIdGenerato(stmt);
        } catch (SQLException e) {
            throw new DAOException("Errore durante il salvataggio della prenotazione.", e);
        }
    }

    // Cerca una prenotazione tramite ID; torna null se non esiste
    @Override
    public Prenotazione trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }
        List<Prenotazione> risultati = eseguiRicerca(
                QUERY_TROVA_PER_ID, id, "Errore durante la ricerca della prenotazione con ID: " + id);
        return risultati.isEmpty() ? null : risultati.getFirst();
    }

    // Restituisce tutte le prenotazioni fatte da un certo proprietario
    @Override
    public List<Prenotazione> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String email = proprietarioEmail.trim().toLowerCase();
        return eseguiRicerca(
                QUERY_TROVA_PER_PROPRIETARIO, email,
                "Errore durante il recupero delle prenotazioni per il proprietario: " + email);
    }

    // Restituisce tutte le prenotazioni associate a una certa struttura
    @Override
    public List<Prenotazione> trovaPerStruttura(int strutturaId) throws DAOException {
        if (strutturaId <= 0) {
            return new ArrayList<>();
        }
        return eseguiRicerca(
                QUERY_TROVA_PER_STRUTTURA, strutturaId,
                "Errore durante il recupero delle prenotazioni per la struttura con ID: " + strutturaId);
    }

    // Aggiorna lo stato e l'eventuale motivo di rifiuto della prenotazione su MySQL
    @Override
    public void aggiorna(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile aggiornare una prenotazione null.");
        }
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_AGGIORNA_PRENOTAZIONE)) {
            stmt.setString(1, prenotazione.getStato().name());
            stmt.setString(2, prenotazione.getMotivoRifiuto());
            stmt.setInt(3, prenotazione.getId());

            if (stmt.executeUpdate() == 0) {
                throw new DAOException("Prenotazione non trovata con ID: " + prenotazione.getId());
            }
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante l'aggiornamento della prenotazione con ID: " + prenotazione.getId(), e);
        }
    }

    // Legge la chiave AUTO_INCREMENT generata da MySQL dopo un INSERT
    private int leggiIdGenerato(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet chiavi = stmt.getGeneratedKeys()) {
            if (chiavi.next()) {
                return chiavi.getInt(1);
            }
            throw new DAOException("Inserimento prenotazione fallito: impossibile ottenere l'ID generato.");
        }
    }

    // Esegue una query di ricerca parametrizzata sulla tabella prenotazioni e mappa tutte le righe
    private List<Prenotazione> eseguiRicerca(String query, Object parametro, String messaggioErrore)
            throws DAOException {
        List<Prenotazione> risultato = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setObject(1, parametro);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    risultato.add(mappaRigaInPrenotazione(rs));
                }
            }
            return risultato;
        } catch (SQLException e) {
            throw new DAOException(messaggioErrore, e);
        }
    }

    // Ricostruisce una Prenotazione (con stato ed eventuale motivo rifiuto) dalla riga corrente del ResultSet
    private Prenotazione mappaRigaInPrenotazione(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        String servizioStr = rs.getString("servizio");
        String statoStr = rs.getString("stato");
        String motivoRifiuto = rs.getString("motivo_rifiuto");

        if (servizioStr == null || statoStr == null) {
            throw new DAOException("Servizio o stato mancante nel database per la prenotazione ID: " + id);
        }

        try {
            Prenotazione prenotazione = new Prenotazione(
                    id,
                    rs.getString("proprietario_email"),
                    rs.getInt("animale_id"),
                    rs.getInt("struttura_id"),
                    TipoServizio.valueOf(servizioStr.trim()),
                    rs.getObject("data_inizio", LocalDate.class),
                    rs.getObject("data_fine", LocalDate.class)
            );
            StatoPrenotazione stato = StatoPrenotazione.valueOf(statoStr.trim());
            String motivoPulito = (motivoRifiuto != null && motivoRifiuto.isEmpty()) ? null : motivoRifiuto;
            prenotazione.ripristinaStato(stato, motivoPulito);
            return prenotazione;
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati prenotazione corrotti nel database per l'ID: " + id, e);
        }
    }
}

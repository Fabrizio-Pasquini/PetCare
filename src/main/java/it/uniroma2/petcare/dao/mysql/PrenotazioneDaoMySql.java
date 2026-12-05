package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.enums.StatoPrenotazione;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.AttivitaDiario;
import it.uniroma2.petcare.model.Prenotazione;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione MySQL di PrenotazioneDAO.
 *
 * Gestisce due tabelle collegate: prenotazioni e attivita_diario.
 * - In scrittura (salva, aggiorna) usa transazioni esplicite affinché le modifiche
 *   su entrambe le tabelle riescano insieme o vengano annullate insieme.
 * - In lettura usa il caricamento in due fasi tramite DatiPrenotazione per chiudere
 *   il ResultSet principale prima di interrogare attivita_diario sulla stessa connessione.
 */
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

    private static final String QUERY_DIARIO_PRENOTAZIONE =
            "SELECT id, data, ora, titolo, descrizione FROM attivita_diario "
                    + "WHERE prenotazione_id = ? ORDER BY id";

    private static final String QUERY_ELIMINA_DIARIO =
            "DELETE FROM attivita_diario WHERE prenotazione_id = ?";

    private static final String QUERY_INSERISCI_ATTIVITA =
            "INSERT INTO attivita_diario (prenotazione_id, data, ora, titolo, descrizione) "
                    + "VALUES (?, ?, ?, ?, ?)";

    // Contenitore temporaneo per la Fase 1: salva i dati base prima di chiudere il ResultSet
    private record DatiPrenotazione(
            int id,
            String proprietarioEmail,
            int animaleId,
            int strutturaId,
            TipoServizio servizio,
            LocalDate dataInizio,
            LocalDate dataFine,
            StatoPrenotazione stato,
            String motivoRifiuto
    ) {
    }

    @Override
    public void salva(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile salvare una prenotazione null.");
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            salvaInTransazione(conn, prenotazione);
        } catch (SQLException e) {
            throw new DAOException("Errore di connessione durante il salvataggio della prenotazione.", e);
        }
    }

    @Override
    public Prenotazione trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            DatiPrenotazione dati = caricaDatiPerId(conn, id);
            return (dati == null) ? null : costruisciPrenotazione(conn, dati);
        } catch (SQLException e) {
            throw new DAOException("Errore durante la ricerca della prenotazione con ID: " + id, e);
        }
    }

    @Override
    public List<Prenotazione> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String emailNormalizzata = proprietarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection()) {
            List<DatiPrenotazione> listaDati = caricaDatiPerProprietario(conn, emailNormalizzata);
            return costruisciListaPrenotazioni(conn, listaDati);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il recupero delle prenotazioni per il proprietario: " + emailNormalizzata, e);
        }
    }

    @Override
    public List<Prenotazione> trovaPerStruttura(int strutturaId) throws DAOException {
        if (strutturaId <= 0) {
            return new ArrayList<>();
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            List<DatiPrenotazione> listaDati = caricaDatiPerStruttura(conn, strutturaId);
            return costruisciListaPrenotazioni(conn, listaDati);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il recupero delle prenotazioni per la struttura con ID: " + strutturaId, e);
        }
    }

    @Override
    public void aggiorna(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile aggiornare una prenotazione null.");
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            aggiornaInTransazione(conn, prenotazione);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore di connessione durante l'aggiornamento della prenotazione con ID: "
                            + prenotazione.getId(), e);
        }
    }

    // ========== TRANSAZIONI E SCRITTURA ==========

    /**
     * Inserisce la prenotazione (con ID generato da MySQL) e le eventuali attività del diario
     * in modo atomico: se qualcosa fallisce viene eseguito il rollback.
     */
    private void salvaInTransazione(Connection conn, Prenotazione prenotazione) throws DAOException {
        try {
            conn.setAutoCommit(false);

            int idGenerato = inserisciPrenotazione(conn, prenotazione);
            inserisciDiario(conn, idGenerato, prenotazione.getDiarioAttivita());

            conn.commit();
        } catch (SQLException e) {
            annullaTransazione(conn);
            throw new DAOException("Errore durante il salvataggio della prenotazione.", e);
        } catch (DAOException e) {
            annullaTransazione(conn);
            throw e;
        } finally {
            ripristinaAutoCommit(conn);
        }
    }

    /**
     * Aggiorna stato/motivo rifiuto e risincronizza il diario (DELETE + INSERT batch)
     * in un'unica transazione atomica.
     */
    private void aggiornaInTransazione(Connection conn, Prenotazione prenotazione) throws DAOException {
        try {
            conn.setAutoCommit(false);

            aggiornaStatoPrenotazione(conn, prenotazione);
            eliminaDiario(conn, prenotazione.getId());
            inserisciDiario(conn, prenotazione.getId(), prenotazione.getDiarioAttivita());

            conn.commit();
        } catch (SQLException e) {
            annullaTransazione(conn);
            throw new DAOException(
                    "Errore durante l'aggiornamento della prenotazione con ID: " + prenotazione.getId(), e);
        } catch (DAOException e) {
            annullaTransazione(conn);
            throw e;
        } finally {
            ripristinaAutoCommit(conn);
        }
    }

    // Inserisce la prenotazione e recupera la chiave primaria generata da AUTO_INCREMENT
    private int inserisciPrenotazione(Connection conn, Prenotazione prenotazione)
            throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(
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
            return estraiIdGenerato(stmt);
        }
    }

    private int estraiIdGenerato(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet chiavi = stmt.getGeneratedKeys()) {
            if (chiavi.next()) {
                return chiavi.getInt(1);
            }
            throw new DAOException("Inserimento prenotazione fallito: impossibile ottenere l'ID generato.");
        }
    }

    private void aggiornaStatoPrenotazione(Connection conn, Prenotazione prenotazione)
            throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_AGGIORNA_PRENOTAZIONE)) {
            stmt.setString(1, prenotazione.getStato().name());
            stmt.setString(2, prenotazione.getMotivoRifiuto());
            stmt.setInt(3, prenotazione.getId());

            if (stmt.executeUpdate() == 0) {
                throw new DAOException("Prenotazione non trovata con ID: " + prenotazione.getId());
            }
        }
    }

    private void eliminaDiario(Connection conn, int prenotazioneId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_ELIMINA_DIARIO)) {
            stmt.setInt(1, prenotazioneId);
            stmt.executeUpdate();
        }
    }

    // Inserisce tutte le attività del diario in un unico invio batch verso MySQL
    private void inserisciDiario(Connection conn, int prenotazioneId, List<AttivitaDiario> diario)
            throws SQLException {
        if (diario == null || diario.isEmpty()) {
            return;
        }
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_INSERISCI_ATTIVITA)) {
            stmt.setInt(1, prenotazioneId);
            for (AttivitaDiario attivita : diario) {
                stmt.setObject(2, attivita.getData());
                stmt.setObject(3, attivita.getOra());
                stmt.setString(4, attivita.getTitolo());
                stmt.setString(5, attivita.getDescrizione());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    // ========== FASE 1: LETTURA DATI BASE E CHIUSURA RESULTSET ==========

    private DatiPrenotazione caricaDatiPerId(Connection conn, int id) throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_ID)) {
            stmt.setInt(1, id);
            List<DatiPrenotazione> risultati = leggiListaDati(stmt);
            return risultati.isEmpty() ? null : risultati.get(0);
        }
    }

    private List<DatiPrenotazione> caricaDatiPerProprietario(Connection conn, String emailNormalizzata)
            throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_PROPRIETARIO)) {
            stmt.setString(1, emailNormalizzata);
            return leggiListaDati(stmt);
        }
    }

    private List<DatiPrenotazione> caricaDatiPerStruttura(Connection conn, int strutturaId)
            throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_STRUTTURA)) {
            stmt.setInt(1, strutturaId);
            return leggiListaDati(stmt);
        }
    }

    private List<DatiPrenotazione> leggiListaDati(PreparedStatement stmt) throws SQLException, DAOException {
        List<DatiPrenotazione> risultato = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                risultato.add(mappaRigaInDati(rs));
            }
        }
        return risultato;
    }

    private DatiPrenotazione mappaRigaInDati(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        String proprietarioEmail = rs.getString("proprietario_email");
        int animaleId = rs.getInt("animale_id");
        int strutturaId = rs.getInt("struttura_id");
        String servizioStr = rs.getString("servizio");
        LocalDate dataInizio = rs.getObject("data_inizio", LocalDate.class);
        LocalDate dataFine = rs.getObject("data_fine", LocalDate.class);
        String statoStr = rs.getString("stato");
        String motivoRifiuto = rs.getString("motivo_rifiuto");

        if (servizioStr == null || statoStr == null) {
            throw new DAOException("Servizio o stato mancante nel database per la prenotazione ID: " + id);
        }

        try {
            return new DatiPrenotazione(
                    id,
                    proprietarioEmail,
                    animaleId,
                    strutturaId,
                    TipoServizio.valueOf(servizioStr.trim()),
                    dataInizio,
                    dataFine,
                    StatoPrenotazione.valueOf(statoStr.trim()),
                    (motivoRifiuto != null && motivoRifiuto.isEmpty()) ? null : motivoRifiuto
            );
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati prenotazione corrotti nel database per l'ID: " + id, e);
        }
    }

    // ========== FASE 2: CARICAMENTO DIARIO E COSTRUZIONE OGGETTI ==========

    private List<Prenotazione> costruisciListaPrenotazioni(Connection conn, List<DatiPrenotazione> listaDati)
            throws SQLException, DAOException {
        List<Prenotazione> prenotazioni = new ArrayList<>();
        for (DatiPrenotazione dati : listaDati) {
            prenotazioni.add(costruisciPrenotazione(conn, dati));
        }
        return prenotazioni;
    }

    private Prenotazione costruisciPrenotazione(Connection conn, DatiPrenotazione dati)
            throws SQLException, DAOException {
        try {
            List<AttivitaDiario> diario = caricaDiario(conn, dati.id());
            Prenotazione prenotazione = new Prenotazione(
                    dati.id(),
                    dati.proprietarioEmail(),
                    dati.animaleId(),
                    dati.strutturaId(),
                    dati.servizio(),
                    dati.dataInizio(),
                    dati.dataFine()
            );
            prenotazione.ripristinaStato(dati.stato(), dati.motivoRifiuto(), diario);
            return prenotazione;
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati prenotazione non validi nel database per l'ID: " + dati.id(), e);
        }
    }

    private List<AttivitaDiario> caricaDiario(Connection conn, int prenotazioneId)
            throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_DIARIO_PRENOTAZIONE)) {
            stmt.setInt(1, prenotazioneId);
            return leggiListaAttivita(stmt);
        }
    }

    private List<AttivitaDiario> leggiListaAttivita(PreparedStatement stmt) throws SQLException, DAOException {
        List<AttivitaDiario> diario = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                diario.add(mappaRigaInAttivita(rs));
            }
        }
        return diario;
    }

    private AttivitaDiario mappaRigaInAttivita(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        LocalDate data = rs.getObject("data", LocalDate.class);
        LocalTime ora = rs.getObject("ora", LocalTime.class);
        String titolo = rs.getString("titolo");
        String descrizione = rs.getString("descrizione");

        try {
            return new AttivitaDiario(id, data, ora, titolo, descrizione);
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati attività diario corrotti nel database per l'ID: " + id, e);
        }
    }
}
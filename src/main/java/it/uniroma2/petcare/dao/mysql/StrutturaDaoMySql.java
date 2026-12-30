package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Struttura;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

// DAO MySQL in sola lettura per le strutture (tabella strutture + tabelle ponte servizi e animali)
public class StrutturaDaoMySql extends AbstractMySqlDao implements StrutturaDAO {

    private static final String SELECT_BASE_STRUTTURE =
            "SELECT id, nome, via, citta, posti_totali, tariffa_giornaliera, gestore_email FROM strutture ";

    private static final String QUERY_TROVA_PER_ID =
            SELECT_BASE_STRUTTURE + "WHERE id = ?";

    private static final String QUERY_TROVA_PER_GESTORE =
            SELECT_BASE_STRUTTURE + "WHERE gestore_email = ? ORDER BY id";

    private static final String QUERY_TROVA_TUTTE =
            SELECT_BASE_STRUTTURE + "ORDER BY id";

    private static final String QUERY_SERVIZI_STRUTTURA =
            "SELECT servizio FROM struttura_servizi WHERE struttura_id = ?";

    private static final String QUERY_ANIMALI_STRUTTURA =
            "SELECT tipo_animale FROM struttura_animali WHERE struttura_id = ?";

    // Appoggio temporaneo per chiudere il ResultSet principale prima di interrogare le tabelle ponte
    private record DatiStruttura(
            int id,
            String nome,
            Indirizzo indirizzo,
            int postiTotali,
            double tariffaGiornaliera,
            String gestoreEmail
    ) {
    }

    // Cerca una singola struttura tramite ID; torna null se non trovata
    @Override
    public Struttura trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }
        List<Struttura> risultati = eseguiRicerca(
                QUERY_TROVA_PER_ID, id, "Errore durante la ricerca della struttura con ID: " + id);
        return risultati.isEmpty() ? null : risultati.getFirst();
    }

    // Restituisce tutte le strutture gestite da un certo gestore
    @Override
    public List<Struttura> trovaPerGestore(String gestoreEmail) throws DAOException {
        if (gestoreEmail == null || gestoreEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String email = gestoreEmail.trim().toLowerCase();
        return eseguiRicerca(
                QUERY_TROVA_PER_GESTORE, email,
                "Errore durante il recupero delle strutture per il gestore: " + email);
    }

    // Restituisce tutte le strutture presenti nel database ordinate per ID
    @Override
    public List<Struttura> trovaTutte() throws DAOException {
        return eseguiRicerca(QUERY_TROVA_TUTTE, null, "Errore durante il recupero di tutte le strutture.");
    }

    // Carica prima i dati base (Fase 1) e poi per ciascuna struttura carica servizi e animali (Fase 2)
    private List<Struttura> eseguiRicerca(String query, Object parametro, String messaggioErrore)
            throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            List<DatiStruttura> listaDati = caricaDatiBase(conn, query, parametro);
            List<Struttura> strutture = new ArrayList<>();
            for (DatiStruttura dati : listaDati) {
                strutture.add(costruisciStruttura(conn, dati));
            }
            return strutture;
        } catch (SQLException e) {
            throw new DAOException(messaggioErrore, e);
        }
    }

    // Esegue la query sulla tabella strutture e chiude subito il ResultSet
    private List<DatiStruttura> caricaDatiBase(Connection conn, String query, Object parametro)
            throws SQLException, DAOException {
        List<DatiStruttura> risultato = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            if (parametro != null) {
                stmt.setObject(1, parametro);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    risultato.add(mappaRigaInDati(rs));
                }
            }
        }
        return risultato;
    }

    // Legge i campi base di una struttura dalla riga corrente del ResultSet
    private DatiStruttura mappaRigaInDati(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        try {
            Indirizzo indirizzo = new Indirizzo(rs.getString("citta"), rs.getString("via"));
            return new DatiStruttura(
                    id,
                    rs.getString("nome"),
                    indirizzo,
                    rs.getInt("posti_totali"),
                    rs.getDouble("tariffa_giornaliera"),
                    rs.getString("gestore_email")
            );
        } catch (IllegalArgumentException e) {
            throw new DAOException("Indirizzo struttura non valido nel database per l'ID: " + id, e);
        }
    }

    // Completa una struttura caricando servizi e animali dalle tabelle ponte
    private Struttura costruisciStruttura(Connection conn, DatiStruttura dati)
            throws SQLException, DAOException {
        try {
            Set<TipoServizio> servizi = caricaServizi(conn, dati.id());
            Set<TipoAnimale> animali = caricaAnimali(conn, dati.id());

            return new Struttura.Builder()
                    .id(dati.id())
                    .nome(dati.nome())
                    .indirizzo(dati.indirizzo())
                    .postiTotali(dati.postiTotali())
                    .tariffaGiornaliera(dati.tariffaGiornaliera())
                    .gestoreEmail(dati.gestoreEmail())
                    .serviziOfferti(servizi)
                    .tipiAnimaliAccettati(animali)
                    .build();
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati struttura corrotti nel database per l'ID: " + dati.id(), e);
        }
    }

    // Legge i servizi offerti dalla struttura dalla tabella ponte struttura_servizi
    private Set<TipoServizio> caricaServizi(Connection conn, int strutturaId) throws SQLException {
        Set<TipoServizio> servizi = EnumSet.noneOf(TipoServizio.class);
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_SERVIZI_STRUTTURA)) {
            stmt.setInt(1, strutturaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String valore = rs.getString("servizio");
                    if (valore != null && !valore.trim().isEmpty()) {
                        servizi.add(TipoServizio.valueOf(valore.trim()));
                    }
                }
            }
        }
        return servizi;
    }

    // Legge i tipi di animale accettati dalla tabella ponte struttura_animali
    private Set<TipoAnimale> caricaAnimali(Connection conn, int strutturaId) throws SQLException {
        Set<TipoAnimale> animali = EnumSet.noneOf(TipoAnimale.class);
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_ANIMALI_STRUTTURA)) {
            stmt.setInt(1, strutturaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String valore = rs.getString("tipo_animale");
                    if (valore != null && !valore.trim().isEmpty()) {
                        animali.add(TipoAnimale.valueOf(valore.trim()));
                    }
                }
            }
        }
        return animali;
    }
}

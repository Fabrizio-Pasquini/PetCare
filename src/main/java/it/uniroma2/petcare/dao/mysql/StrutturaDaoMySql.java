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

/**
 * Implementazione MySQL di StrutturaDAO (in sola lettura).
 *
 * I dati di una struttura sono distribuiti su tre tabelle del database:
 * - strutture: contiene i campi base (id, nome, indirizzo, posti, tariffa, gestore)
 * - struttura_servizi: contiene i servizi offerti (tabella ponte 1NF)
 * - struttura_animali: contiene i tipi di animali accettati (tabella ponte 1NF)
 *
 * Poiché ConnectionFactory condivide una sola connessione Singleton, il caricamento
 * avviene in due fasi separate per non tenere mai due ResultSet aperti insieme:
 * 1. Fase 1: legge i dati base dalla tabella strutture, li copia in memoria e chiude subito il ResultSet.
 * 2. Fase 2: per ogni struttura letta interroga le due tabelle ponte e costruisce l'oggetto Struttura completo.
 */
public class StrutturaDaoMySql extends AbstractMySqlDao implements StrutturaDAO {

    // Parte iniziale comune delle query SELECT sulla tabella strutture (evita SELECT * e duplicazioni)
    private static final String SELECT_BASE_STRUTTURE =
            "SELECT id, nome, via, citta, posti_totali, tariffa_giornaliera, gestore_email FROM strutture ";

    // Query di ricerca sulla tabella principale (i '?' sono parametri sostituiti in sicurezza dal PreparedStatement)
    private static final String QUERY_TROVA_PER_ID =
            SELECT_BASE_STRUTTURE + "WHERE id = ?";

    private static final String QUERY_TROVA_PER_GESTORE =
            SELECT_BASE_STRUTTURE + "WHERE gestore_email = ? ORDER BY id";

    private static final String QUERY_TROVA_TUTTE =
            SELECT_BASE_STRUTTURE + "ORDER BY id";
    // Query sulle due tabelle ponte per recuperare servizi e tipi di animali di una specifica struttura
    private static final String QUERY_SERVIZI_STRUTTURA =
            "SELECT servizio FROM struttura_servizi WHERE struttura_id = ?";

    private static final String QUERY_ANIMALI_STRUTTURA =
            "SELECT tipo_animale FROM struttura_animali WHERE struttura_id = ?";

    /**
     * Record interno usato come contenitore temporaneo nella Fase 1.
     * Salva i dati grezzi letti dalla tabella strutture prima di chiudere il ResultSet,
     * in attesa di completare l'oggetto Struttura con servizi e animali nella Fase 2.
     */
    private record DatiStruttura(
            int id,
            String nome,
            Indirizzo indirizzo,
            int postiTotali,
            double tariffaGiornaliera,
            String gestoreEmail
    ) {
    }

    /**
     * Cerca una singola struttura per ID.
     * Restituisce null se l'ID non è valido o se non esiste nessuna struttura corrispondente.
     */
    @Override
    public Struttura trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }

        // Ottiene il proxy della connessione Singleton (il try-with-resources non chiude la connessione reale)
        try (Connection conn = ConnectionFactory.getConnection()) {
            // Fase 1: legge solo la riga base dalla tabella strutture e chiude il ResultSet
            DatiStruttura dati = caricaDatiPerId(conn, id);
            if (dati == null) {
                return null;
            }
            // Fase 2: carica servizi e animali dalle tabelle ponte e costruisce l'oggetto Struttura
            return costruisciStruttura(conn, dati);
        } catch (SQLException e) {
            throw new DAOException("Errore durante la ricerca della struttura con ID: " + id, e);
        }
    }

    /**
     * Restituisce tutte le strutture gestite da un determinato gestore (identificato via email).
     * Se l'email è vuota o non ci sono strutture associate, restituisce una lista vuota.
     */
    @Override
    public List<Struttura> trovaPerGestore(String gestoreEmail) throws DAOException {
        if (gestoreEmail == null || gestoreEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // Normalizza l'email per allinearla al formato salvato nel database
        String emailNormalizzata = gestoreEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection()) {
            // Fase 1: legge tutte le righe base del gestore e chiude il ResultSet
            List<DatiStruttura> listaDati = caricaDatiPerGestore(conn, emailNormalizzata);
            // Fase 2: completa ogni struttura con servizi e animali dalle tabelle ponte
            return costruisciListaStrutture(conn, listaDati);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il recupero delle strutture per il gestore: " + emailNormalizzata, e);
        }
    }

    /**
     * Restituisce tutte le strutture presenti nel database ordinate per ID.
     */
    @Override
    public List<Struttura> trovaTutte() throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            // Fase 1: legge tutte le righe base dalla tabella strutture e chiude il ResultSet
            List<DatiStruttura> listaDati = caricaTuttiDati(conn);
            // Fase 2: completa ogni struttura con servizi e animali dalle tabelle ponte
            return costruisciListaStrutture(conn, listaDati);
        } catch (SQLException e) {
            throw new DAOException("Errore durante il recupero di tutte le strutture.", e);
        }
    }

    // ========== FASE 1: LETTURA DATI BASE E CHIUSURA RESULTSET ==========

    /**
     * Prepara ed esegue la SELECT per ID; il PreparedStatement viene chiuso automaticamente all'uscita.
     */
    private DatiStruttura caricaDatiPerId(Connection conn, int id) throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_ID)) {
            stmt.setInt(1, id);
            return leggiSingoliDati(stmt);
        }
    }

    /**
     * Prepara ed esegue la SELECT filtrata per email del gestore.
     */
    private List<DatiStruttura> caricaDatiPerGestore(Connection conn, String emailNormalizzata)
            throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_GESTORE)) {
            stmt.setString(1, emailNormalizzata);
            return leggiListaDati(stmt);
        }
    }

    /**
     * Prepara ed esegue la SELECT per ottenere tutte le strutture.
     */
    private List<DatiStruttura> caricaTuttiDati(Connection conn) throws SQLException, DAOException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_TUTTE)) {
            return leggiListaDati(stmt);
        }
    }

    /**
     * Esegue la query aspettandosi al massimo una riga (ricerca per chiave primaria).
     * Chiude il ResultSet prima di restituire il record temporaneo.
     */
    private DatiStruttura leggiSingoliDati(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return mappaRigaInDati(rs);
            }
            return null;
        }
    }

    /**
     * Esegue la query scorrendo tutte le righe trovate con while (rs.next())
     * e copiandole in memoria prima di chiudere il ResultSet.
     */
    private List<DatiStruttura> leggiListaDati(PreparedStatement stmt) throws SQLException, DAOException {
        List<DatiStruttura> risultato = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                risultato.add(mappaRigaInDati(rs));
            }
        }
        return risultato;
    }

    /**
     * Legge i campi base dalla riga corrente del ResultSet e crea il contenitore DatiStruttura.
     */
    private DatiStruttura mappaRigaInDati(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String via = rs.getString("via");
        String citta = rs.getString("citta");
        int postiTotali = rs.getInt("posti_totali");
        double tariffaGiornaliera = rs.getDouble("tariffa_giornaliera");
        String gestoreEmail = rs.getString("gestore_email");

        try {
            // Il costruttore di Indirizzo accetta i parametri nell'ordine (citta, via)
            return new DatiStruttura(
                    id,
                    nome,
                    new Indirizzo(citta, via),
                    postiTotali,
                    tariffaGiornaliera,
                    gestoreEmail
            );
        } catch (IllegalArgumentException e) {
            throw new DAOException("Indirizzo struttura non valido nel database per l'ID: " + id, e);
        }
    }

    // ========== FASE 2: CARICAMENTO TABELLE PONTE E COSTRUZIONE OGGETTI ==========

    /**
     * Converte l'intera lista di dati grezzi in una lista di oggetti Struttura completi.
     */
    private List<Struttura> costruisciListaStrutture(Connection conn, List<DatiStruttura> listaDati)
            throws SQLException, DAOException {
        List<Struttura> strutture = new ArrayList<>();
        for (DatiStruttura dati : listaDati) {
            strutture.add(costruisciStruttura(conn, dati));
        }
        return strutture;
    }

    /**
     * Completa una singola struttura caricando i servizi e i tipi di animali accettati
     * dalle tabelle ponte e assemblando l'oggetto finale tramite Struttura.Builder.
     */
    private Struttura costruisciStruttura(Connection conn, DatiStruttura dati)
            throws SQLException, DAOException {
        try {
            // Esegue due query distinte e sequenziali (mai annidate) sulle tabelle ponte
            Set<TipoServizio> serviziOfferti = caricaServizi(conn, dati.id());
            Set<TipoAnimale> tipiAnimaliAccettati = caricaAnimali(conn, dati.id());

            return new Struttura.Builder()
                    .id(dati.id())
                    .nome(dati.nome())
                    .indirizzo(dati.indirizzo())
                    .postiTotali(dati.postiTotali())
                    .tariffaGiornaliera(dati.tariffaGiornaliera())
                    .gestoreEmail(dati.gestoreEmail())
                    .serviziOfferti(serviziOfferti)
                    .tipiAnimaliAccettati(tipiAnimaliAccettati)
                    .build();
        } catch (IllegalArgumentException e) {
            // Cattura eventuali valori enum non validi o vincoli del Builder non rispettati
            throw new DAOException("Dati struttura corrotti nel database per l'ID: " + dati.id(), e);
        }
    }

    /**
     * Interroga la tabella ponte struttura_servizi per recuperare tutti i servizi di una struttura.
     */
    private Set<TipoServizio> caricaServizi(Connection conn, int strutturaId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_SERVIZI_STRUTTURA)) {
            stmt.setInt(1, strutturaId);
            return leggiServizi(stmt);
        }
    }

    /**
     * Scorre il ResultSet dei servizi e li converte da stringa SQL a valori dell'enum TipoServizio.
     */
    private Set<TipoServizio> leggiServizi(PreparedStatement stmt) throws SQLException {
        Set<TipoServizio> servizi = EnumSet.noneOf(TipoServizio.class);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String valore = rs.getString("servizio");
                if (valore != null && !valore.trim().isEmpty()) {
                    servizi.add(TipoServizio.valueOf(valore.trim()));
                }
            }
        }
        return servizi;
    }

    /**
     * Interroga la tabella ponte struttura_animali per recuperare tutti i tipi di animali accettati.
     */
    private Set<TipoAnimale> caricaAnimali(Connection conn, int strutturaId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_ANIMALI_STRUTTURA)) {
            stmt.setInt(1, strutturaId);
            return leggiAnimali(stmt);
        }
    }

    /**
     * Scorre il ResultSet degli animali e li converte da stringa SQL a valori dell'enum TipoAnimale.
     */
    private Set<TipoAnimale> leggiAnimali(PreparedStatement stmt) throws SQLException {
        Set<TipoAnimale> animali = EnumSet.noneOf(TipoAnimale.class);
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String valore = rs.getString("tipo_animale");
                if (valore != null && !valore.trim().isEmpty()) {
                    animali.add(TipoAnimale.valueOf(valore.trim()));
                }
            }
        }
        return animali;
    }
}
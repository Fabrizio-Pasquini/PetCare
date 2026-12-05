package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Notifica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione MySQL di NotificaDAO.
 *
 * Gestisce il salvataggio, la lettura, il conteggio e l'aggiornamento dello
 * stato di lettura delle notifiche sulla tabella notifiche.
 * Ogni metodo opera su una singola tabella con una sola istruzione SQL,
 * quindi non richiede né transazioni manuali né lettura in due fasi.
 */
public class NotificaDaoMySql extends AbstractMySqlDao implements NotificaDAO {

    // Inserimento con ID generato automaticamente da MySQL (AUTO_INCREMENT)
    private static final String QUERY_INSERISCI_AUTO_ID =
            "INSERT INTO notifiche (destinatario_email, messaggio, data_ora, letta) VALUES (?, ?, ?, ?)";

    // Inserimento con ID esplicito (usato solo se la notifica ha già un ID positivo assegnato)
    private static final String QUERY_INSERISCI_CON_ID =
            "INSERT INTO notifiche (id, destinatario_email, messaggio, data_ora, letta) VALUES (?, ?, ?, ?, ?)";

    // Recupera tutte le notifiche di un destinatario in ordine di inserimento
    private static final String QUERY_TROVA_PER_DESTINATARIO =
            "SELECT id, destinatario_email, messaggio, data_ora, letta "
                    + "FROM notifiche WHERE destinatario_email = ? ORDER BY id";

    // Conta direttamente lato database le notifiche non lette senza caricare gli oggetti in RAM
    private static final String QUERY_CONTA_NON_LETTE =
            "SELECT COUNT(*) FROM notifiche WHERE destinatario_email = ? AND letta = FALSE";

    // Aggiorna in un'unica istruzione tutte le notifiche non lette dell'utente
    private static final String QUERY_SEGNA_TUTTE_LETTE =
            "UPDATE notifiche SET letta = TRUE WHERE destinatario_email = ? AND letta = FALSE";

    /**
     * Salva una nuova notifica nel database.
     * Se l'ID della notifica è minore o uguale a 0, lascia a MySQL il compito di
     * generarlo tramite AUTO_INCREMENT; altrimenti utilizza l'ID già presente.
     */
    @Override
    public void salva(Notifica notifica) throws DAOException {
        if (notifica == null) {
            throw new DAOException("Impossibile salvare una notifica null.");
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            if (notifica.getId() > 0) {
                inserisciConId(conn, notifica);
            } else {
                inserisciConAutoId(conn, notifica);
            }
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il salvataggio della notifica per: " + notifica.getDestinatarioEmail(), e);
        }
    }

    /**
     * Restituisce tutte le notifiche destinate all'utente identificato dalla sua email.
     */
    @Override
    public List<Notifica> trovaPerDestinatario(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String emailNormalizzata = destinatarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_DESTINATARIO)) {
            stmt.setString(1, emailNormalizzata);
            return leggiListaNotifiche(stmt);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il recupero delle notifiche per: " + emailNormalizzata, e);
        }
    }

    /**
     * Conta quante notifiche non ancora lette sono presenti per l'utente.
     */
    @Override
    public int contaNonLette(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return 0;
        }

        String emailNormalizzata = destinatarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_CONTA_NON_LETTE)) {
            stmt.setString(1, emailNormalizzata);
            return leggiConteggio(stmt);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il conteggio delle notifiche non lette per: " + emailNormalizzata, e);
        }
    }

    /**
     * Segna come lette tutte le notifiche non lette dell'utente in una sola UPDATE.
     */
    @Override
    public void segnaTutteComeLette(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return;
        }

        String emailNormalizzata = destinatarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_SEGNA_TUTTE_LETTE)) {
            stmt.setString(1, emailNormalizzata);
            // executeUpdate() si usa per INSERT, UPDATE e DELETE (non restituisce un ResultSet)
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante l'aggiornamento delle notifiche come lette per: " + emailNormalizzata, e);
        }
    }

    // ========== METODI PRIVATI DI SUPPORTO ==========

    /**
     * Esegue l'INSERT lasciando generare l'ID a MySQL.
     */
    private void inserisciConAutoId(Connection conn, Notifica notifica) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_INSERISCI_AUTO_ID)) {
            stmt.setString(1, notifica.getDestinatarioEmail());
            stmt.setString(2, notifica.getMessaggio());
            // setObject gestisce direttamente java.time.LocalDateTime senza usare java.sql.Timestamp
            stmt.setObject(3, notifica.getDataOra());
            stmt.setBoolean(4, notifica.isLetta());
            stmt.executeUpdate();
        }
    }

    /**
     * Esegue l'INSERT mantenendo l'ID già specificato nell'oggetto Notifica.
     */
    private void inserisciConId(Connection conn, Notifica notifica) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(QUERY_INSERISCI_CON_ID)) {
            stmt.setInt(1, notifica.getId());
            stmt.setString(2, notifica.getDestinatarioEmail());
            stmt.setString(3, notifica.getMessaggio());
            stmt.setObject(4, notifica.getDataOra());
            stmt.setBoolean(5, notifica.isLetta());
            stmt.executeUpdate();
        }
    }

    /**
     * Scorre tutte le righe del ResultSet e le converte in oggetti Notifica.
     */
    private List<Notifica> leggiListaNotifiche(PreparedStatement stmt) throws SQLException, DAOException {
        List<Notifica> risultato = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                risultato.add(mappaResultSetInNotifica(rs));
            }
        }
        return risultato;
    }

    /**
     * Legge il risultato numerico di una query SELECT COUNT(*) dalla prima colonna (indice 1).
     */
    private int leggiConteggio(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * Mappa la riga corrente del ResultSet in un oggetto Notifica usando il costruttore
     * completo a 5 parametri per preservare data/ora originali e stato di lettura.
     */
    private Notifica mappaResultSetInNotifica(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        String destinatarioEmail = rs.getString("destinatario_email");
        String messaggio = rs.getString("messaggio");
        // Legge la colonna DATETIME direttamente come LocalDateTime (evita java.sql.Timestamp su SonarQube)
        LocalDateTime dataOra = rs.getObject("data_ora", LocalDateTime.class);
        boolean letta = rs.getBoolean("letta");

        try {
            return new Notifica(id, destinatarioEmail, messaggio, dataOra, letta);
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati notifica corrotti nel database per l'ID: " + id, e);
        }
    }
}
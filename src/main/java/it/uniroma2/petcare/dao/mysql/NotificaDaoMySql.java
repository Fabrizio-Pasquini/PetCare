package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Notifica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// DAO MySQL per salvare e leggere le notifiche dalla tabella notifiche
public class NotificaDaoMySql extends AbstractMySqlDao implements NotificaDAO {

    private static final String QUERY_INSERISCI =
            "INSERT INTO notifiche (destinatario_email, messaggio, data_ora, letta) VALUES (?, ?, ?, ?)";

    private static final String QUERY_TROVA_PER_DESTINATARIO =
            "SELECT id, destinatario_email, messaggio, data_ora, letta "
                    + "FROM notifiche WHERE destinatario_email = ? ORDER BY id";

    private static final String QUERY_CONTA_NON_LETTE =
            "SELECT COUNT(*) FROM notifiche WHERE destinatario_email = ? AND letta = FALSE";

    private static final String QUERY_SEGNA_TUTTE_LETTE =
            "UPDATE notifiche SET letta = TRUE WHERE destinatario_email = ? AND letta = FALSE";

    // Salva una nuova notifica lasciando generare l'ID a MySQL tramite AUTO_INCREMENT e restituisce l'ID assegnato
    @Override
    public int salva(Notifica notifica) throws DAOException {
        if (notifica == null) {
            throw new DAOException("Impossibile salvare una notifica null.");
        }

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_INSERISCI, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, notifica.getDestinatarioEmail());
            stmt.setString(2, notifica.getMessaggio());
            stmt.setObject(3, notifica.getDataOra());
            stmt.setBoolean(4, notifica.isLetta());
            if (stmt.executeUpdate() == 0) {
                throw new DAOException("Inserimento notifica fallito: nessuna riga aggiunta.");
            }
            return leggiIdGenerato(stmt);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il salvataggio della notifica per: " + notifica.getDestinatarioEmail(), e);
        }
    }

    // Restituisce tutte le notifiche ricevute da un utente, ordinate per ID
    @Override
    public List<Notifica> trovaPerDestinatario(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String email = destinatarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_DESTINATARIO)) {
            stmt.setString(1, email);
            return leggiListaNotifiche(stmt);
        } catch (SQLException e) {
            throw new DAOException("Errore durante il recupero delle notifiche per: " + email, e);
        }
    }

    // Conta direttamente su MySQL quante notifiche non lette ha un utente
    @Override
    public int contaNonLette(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return 0;
        }

        String email = destinatarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_CONTA_NON_LETTE)) {
            stmt.setString(1, email);
            return leggiConteggio(stmt);
        } catch (SQLException e) {
            throw new DAOException("Errore durante il conteggio delle notifiche non lette per: " + email, e);
        }
    }

    // Segna come lette tutte le notifiche ancora non lette dell'utente
    @Override
    public void segnaTutteComeLette(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return;
        }

        String email = destinatarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_SEGNA_TUTTE_LETTE)) {
            stmt.setString(1, email);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Errore durante l'aggiornamento delle notifiche come lette per: " + email, e);
        }
    }

    // Legge la chiave AUTO_INCREMENT generata da MySQL dopo l'INSERT della notifica
    private int leggiIdGenerato(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet chiavi = stmt.getGeneratedKeys()) {
            if (chiavi.next()) {
                return chiavi.getInt(1);
            }
            throw new DAOException("Inserimento notifica fallito: impossibile ottenere l'ID generato.");
        }
    }

    // Scorre tutte le righe del ResultSet e le trasforma in oggetti Notifica
    private List<Notifica> leggiListaNotifiche(PreparedStatement stmt) throws SQLException, DAOException {
        List<Notifica> risultato = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                risultato.add(mappaRigaInNotifica(rs));
            }
        }
        return risultato;
    }

    // Legge il risultato della SELECT COUNT(*) dalla prima colonna
    private int leggiConteggio(PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Ricostruisce una Notifica dal ResultSet mantenendo data originale e stato di lettura
    private Notifica mappaRigaInNotifica(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        try {
            return new Notifica(
                    id,
                    rs.getString("destinatario_email"),
                    rs.getString("messaggio"),
                    rs.getObject("data_ora", LocalDateTime.class),
                    rs.getBoolean("letta")
            );
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati notifica corrotti nel database per l'ID: " + id, e);
        }
    }
}

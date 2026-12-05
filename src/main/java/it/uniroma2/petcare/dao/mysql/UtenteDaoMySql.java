package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.GestoreStruttura;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Proprietario;
import it.uniroma2.petcare.model.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Implementazione MySQL di UtenteDAO.
 *
 * Gestisce il recupero degli utenti (Proprietario e GestoreStruttura) dalla
 * tabella utenti utilizzando la strategia Single Table Inheritance tramite la
 * colonna discriminatore tipo.
 */
public class UtenteDaoMySql extends AbstractMySqlDao implements UtenteDAO {

    private static final String TIPO_PROPRIETARIO = "PROPRIETARIO";
    private static final String TIPO_GESTORE = "GESTORE_STRUTTURA";

    private static final String QUERY_TROVA_PER_EMAIL =
            "SELECT email, password, nome, cognome, telefono, via, citta, partita_iva, tipo "
                    + "FROM utenti WHERE email = ?";

    @Override
    public Utente trovaPerEmail(String email) throws DAOException {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        String emailNormalizzata = email.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_EMAIL)) {
            stmt.setString(1, emailNormalizzata);
            return leggiRisultato(stmt);
        } catch (SQLException e) {
            throw new DAOException("Errore durante la ricerca dell'utente per email: " + emailNormalizzata, e);
        }
    }

    /**
     * Esegue la query preparata e converte l'eventuale riga trovata in un oggetto Utente.
     */
    private Utente leggiRisultato(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return mappaResultSetInUtente(rs);
            }
            return null;
        }
    }

    /**
     * Mappa una riga del ResultSet in un'istanza di Proprietario o GestoreStruttura.
     */
    private Utente mappaResultSetInUtente(ResultSet rs) throws SQLException, DAOException {
        String email = rs.getString("email");
        String password = rs.getString("password");
        String nome = rs.getString("nome");
        String cognome = rs.getString("cognome");
        String telefono = rs.getString("telefono");
        String via = rs.getString("via");
        String citta = rs.getString("citta");
        String partitaIva = rs.getString("partita_iva");
        String tipo = rs.getString("tipo");

        Indirizzo indirizzo = new Indirizzo(citta, via);

        if (TIPO_PROPRIETARIO.equalsIgnoreCase(tipo)) {
            return new Proprietario(nome, cognome, indirizzo, telefono, email, password);
        }
        if (TIPO_GESTORE.equalsIgnoreCase(tipo)) {
            return new GestoreStruttura(nome, cognome, indirizzo, telefono, email, password, partitaIva);
        }

        throw new DAOException("Tipo utente non riconosciuto nel database: " + tipo);
    }
}
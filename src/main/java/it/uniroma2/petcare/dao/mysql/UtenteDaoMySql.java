package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.enums.TipoUtente;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.GestoreStruttura;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Proprietario;
import it.uniroma2.petcare.model.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// DAO MySQL per leggere gli utenti (sia proprietari che gestori) dalla tabella utenti
public class UtenteDaoMySql extends AbstractMySqlDao implements UtenteDAO {

    private static final String QUERY_TROVA_PER_EMAIL =
            "SELECT email, password, nome, cognome, telefono, via, citta, partita_iva, tipo "
                    + "FROM utenti WHERE email = ?";

    // Cerca un utente nel database usando l'email; torna null se non esiste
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

    // Esegue la query e se trova una riga la trasforma in un oggetto Utente
    private Utente leggiRisultato(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return mappaRigaInUtente(rs);
            }
            return null;
        }
    }

    // Legge i campi dal ResultSet e crea un Proprietario o un GestoreStruttura in base alla colonna tipo
    private Utente mappaRigaInUtente(ResultSet rs) throws SQLException, DAOException {
        String email = rs.getString("email");
        String password = rs.getString("password");
        String nome = rs.getString("nome");
        String cognome = rs.getString("cognome");
        String telefono = rs.getString("telefono");
        String via = rs.getString("via");
        String citta = rs.getString("citta");
        String partitaIva = rs.getString("partita_iva");
        String tipoStr = rs.getString("tipo");

        if (tipoStr == null || tipoStr.trim().isEmpty()) {
            throw new DAOException("Tipo utente mancante nel database per l'email: " + email);
        }

        try {
            TipoUtente tipo = TipoUtente.valueOf(tipoStr.trim());
            Indirizzo indirizzo = new Indirizzo(citta, via);

            if (tipo == TipoUtente.PROPRIETARIO_ANIMALE) {
                return new Proprietario(nome, cognome, indirizzo, telefono, email, password);
            }
            return new GestoreStruttura(nome, cognome, indirizzo, telefono, email, password, partitaIva);
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati utente non validi nel database per l'email: " + email, e);
        }
    }
}

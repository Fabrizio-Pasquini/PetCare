package it.uniroma2.petcare.dao.mysql;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.ConnectionFactory;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Animale;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO MySQL in sola lettura per recuperare gli animali dalla tabella animali
public class AnimaleDaoMySql extends AbstractMySqlDao implements AnimaleDAO {

    private static final String COLONNE_ANIMALE =
            "id, nome, tipo_animale, razza, sesso, data_nascita, peso, "
                    + "microchip, percorso_libretto_pdf, proprietario_email";

    private static final String QUERY_TROVA_PER_ID =
            "SELECT " + COLONNE_ANIMALE + " FROM animali WHERE id = ?";

    private static final String QUERY_TROVA_PER_PROPRIETARIO =
            "SELECT " + COLONNE_ANIMALE + " FROM animali WHERE proprietario_email = ? ORDER BY id";

    // Cerca un singolo animale tramite il suo ID; torna null se non esiste
    @Override
    public Animale trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }
        List<Animale> risultati = eseguiRicerca(
                QUERY_TROVA_PER_ID, id, "Errore durante la ricerca dell'animale con ID: " + id);
        return risultati.isEmpty() ? null : risultati.getFirst();
    }

    // Restituisce tutti gli animali registrati da un certo proprietario
    @Override
    public List<Animale> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String email = proprietarioEmail.trim().toLowerCase();
        return eseguiRicerca(
                QUERY_TROVA_PER_PROPRIETARIO, email,
                "Errore durante il recupero degli animali per il proprietario: " + email);
    }

    // Apre connessione e PreparedStatement, imposta il parametro e legge la lista risultante
    private List<Animale> eseguiRicerca(String query, Object parametro, String messaggioErrore)
            throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setObject(1, parametro);
            return leggiListaAnimali(stmt);
        } catch (SQLException e) {
            throw new DAOException(messaggioErrore, e);
        }
    }

    // Scorre tutte le righe del ResultSet e le converte in oggetti Animale
    private List<Animale> leggiListaAnimali(PreparedStatement stmt) throws SQLException, DAOException {
        List<Animale> risultato = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                risultato.add(mappaRigaInAnimale(rs));
            }
        }
        return risultato;
    }

    // Ricostruisce un oggetto Animale a partire dalla riga corrente del ResultSet
    private Animale mappaRigaInAnimale(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        String tipoAnimaleStr = rs.getString("tipo_animale");

        if (tipoAnimaleStr == null || tipoAnimaleStr.trim().isEmpty()) {
            throw new DAOException("Tipo animale mancante nel database per l'ID: " + id);
        }

        try {
            return new Animale.Builder()
                    .id(id)
                    .nome(rs.getString("nome"))
                    .tipoAnimale(TipoAnimale.valueOf(tipoAnimaleStr.trim()))
                    .razza(rs.getString("razza"))
                    .sesso(rs.getString("sesso"))
                    .dataNascita(rs.getObject("data_nascita", LocalDate.class))
                    .peso(rs.getDouble("peso"))
                    .microchip(rs.getString("microchip"))
                    .percorsoLibrettoPdf(rs.getString("percorso_libretto_pdf"))
                    .proprietarioEmail(rs.getString("proprietario_email"))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati animale corrotti nel database per l'ID: " + id, e);
        }
    }
}

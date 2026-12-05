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

/**
 * Implementazione MySQL di AnimaleDAO.
 *
 * Gestisce il recupero in sola lettura degli animali registrati nella tabella
 * animali per ID o per email del proprietario.
 */
public class AnimaleDaoMySql extends AbstractMySqlDao implements AnimaleDAO {

    private static final String COLONNE_ANIMALE =
            "id, nome, tipo_animale, razza, sesso, data_nascita, peso, "
                    + "microchip, percorso_libretto_pdf, proprietario_email";

    private static final String QUERY_TROVA_PER_ID =
            "SELECT " + COLONNE_ANIMALE + " FROM animali WHERE id = ?";

    private static final String QUERY_TROVA_PER_PROPRIETARIO =
            "SELECT " + COLONNE_ANIMALE + " FROM animali WHERE proprietario_email = ? ORDER BY id";

    @Override
    public Animale trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_ID)) {
            stmt.setInt(1, id);
            return leggiSingoloAnimale(stmt);
        } catch (SQLException e) {
            throw new DAOException("Errore durante la ricerca dell'animale con ID: " + id, e);
        }
    }

    @Override
    public List<Animale> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String emailNormalizzata = proprietarioEmail.trim().toLowerCase();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(QUERY_TROVA_PER_PROPRIETARIO)) {
            stmt.setString(1, emailNormalizzata);
            return leggiListaAnimali(stmt);
        } catch (SQLException e) {
            throw new DAOException(
                    "Errore durante il recupero degli animali per il proprietario: " + emailNormalizzata, e);
        }
    }

    /**
     * Esegue la query preparata e restituisce il singolo animale trovato, oppure null.
     */
    private Animale leggiSingoloAnimale(PreparedStatement stmt) throws SQLException, DAOException {
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return mappaResultSetInAnimale(rs);
            }
            return null;
        }
    }

    /**
     * Esegue la query preparata e converte tutte le righe trovate in una lista di animali.
     */
    private List<Animale> leggiListaAnimali(PreparedStatement stmt) throws SQLException, DAOException {
        List<Animale> risultato = new ArrayList<>();
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                risultato.add(mappaResultSetInAnimale(rs));
            }
        }
        return risultato;
    }

    /**
     * Mappa la riga corrente del ResultSet in un oggetto Animale tramite il suo Builder.
     */
    private Animale mappaResultSetInAnimale(ResultSet rs) throws SQLException, DAOException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String tipoAnimaleStr = rs.getString("tipo_animale");
        String razza = rs.getString("razza");
        String sesso = rs.getString("sesso");
        LocalDate dataNascita = rs.getObject("data_nascita", LocalDate.class);
        double peso = rs.getDouble("peso");
        String microchip = rs.getString("microchip");
        String percorsoLibretto = rs.getString("percorso_libretto_pdf");
        String proprietarioEmail = rs.getString("proprietario_email");

        if (tipoAnimaleStr == null) {
            throw new DAOException("Tipo animale mancante nel database per l'ID: " + id);
        }

        try {
            return new Animale.Builder()
                    .id(id)
                    .nome(nome)
                    .tipoAnimale(TipoAnimale.valueOf(tipoAnimaleStr))
                    .razza(razza)
                    .sesso(sesso)
                    .dataNascita(dataNascita)
                    .peso(peso)
                    .microchip(microchip)
                    .percorsoLibrettoPdf(percorsoLibretto)
                    .proprietarioEmail(proprietarioEmail)
                    .build();
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati animale corrotti nel database per l'ID: " + id, e);
        }
    }
}
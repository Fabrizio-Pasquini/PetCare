package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.DemoDataProvider;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Animale;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

// DAO CSV in sola lettura per recuperare gli animali dal file data/animali.csv
public class AnimaleDaoCsv extends AbstractCsvDao implements AnimaleDAO {

    private static final String FILE_NAME = "animali.csv";
    private static final String[] HEADER = {
            "id", "nome", "tipo_animale", "razza", "sesso",
            "data_nascita", "peso", "microchip", "percorso_libretto_pdf", "proprietario_email"
    };

    private static final int COL_ID = 0;
    private static final int COL_NOME = 1;
    private static final int COL_TIPO_ANIMALE = 2;
    private static final int COL_RAZZA = 3;
    private static final int COL_SESSO = 4;
    private static final int COL_DATA_NASCITA = 5;
    private static final int COL_PESO = 6;
    private static final int COL_MICROCHIP = 7;
    private static final int COL_PERCORSO_LIBRETTO = 8;
    private static final int COL_PROPRIETARIO_EMAIL = 9;

    public AnimaleDaoCsv() {
        super(FILE_NAME, HEADER);
        inizializzaAnimaliDemo();
    }

    // Se il file animali.csv e' vuoto, scrive gli animali demo forniti da DemoDataProvider
    private void inizializzaAnimaliDemo() {
        try {
            if (!leggiTutteLeRighe().isEmpty()) {
                return;
            }
            for (Animale animale : DemoDataProvider.creaAnimaliDemo()) {
                aggiungiRiga(convertiInRiga(animale));
            }
        } catch (DAOException e) {
            logger.log(Level.SEVERE, "Errore durante l'inizializzazione degli animali demo nel CSV.", e);
        }
    }

    // Cerca un singolo animale tramite il suo ID; torna null se non esiste
    @Override
    public synchronized Animale trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }
        String[] riga = trovaRigaPerValore(COL_ID, String.valueOf(id));
        if (riga.length < HEADER.length) {
            return null;
        }
        return mappaRigaInAnimale(riga);
    }

    // Restituisce tutti gli animali registrati da un certo proprietario
    @Override
    public synchronized List<Animale> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        List<Animale> risultato = new ArrayList<>();
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return risultato;
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_PROPRIETARIO_EMAIL, proprietarioEmail.trim().toLowerCase());
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInAnimale(riga));
            }
        }
        return risultato;
    }

    // Trasforma un Animale nell'array di campi pronto per essere scritto come riga CSV
    private String[] convertiInRiga(Animale animale) {
        return new String[]{
                String.valueOf(animale.getId()),
                animale.getNome(),
                animale.getTipoAnimale().name(),
                animale.getRazza(),
                animale.getSesso(),
                animale.getDataNascita().toString(),
                String.valueOf(animale.getPeso()),
                animale.getMicrochip(),
                animale.getPercorsoLibrettoPdf(),
                animale.getProprietarioEmail()
        };
    }

    // Ricostruisce un oggetto Animale leggendo e validando i campi della riga CSV
    private Animale mappaRigaInAnimale(String[] riga) throws DAOException {
        try {
            return new Animale.Builder()
                    .id(Integer.parseInt(riga[COL_ID].trim()))
                    .nome(riga[COL_NOME])
                    .tipoAnimale(TipoAnimale.valueOf(riga[COL_TIPO_ANIMALE].trim()))
                    .razza(riga[COL_RAZZA])
                    .sesso(riga[COL_SESSO])
                    .dataNascita(LocalDate.parse(riga[COL_DATA_NASCITA].trim()))
                    .peso(Double.parseDouble(riga[COL_PESO].trim()))
                    .microchip(riga[COL_MICROCHIP])
                    .percorsoLibrettoPdf(riga[COL_PERCORSO_LIBRETTO])
                    .proprietarioEmail(riga[COL_PROPRIETARIO_EMAIL])
                    .build();
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Dati animale corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }
}

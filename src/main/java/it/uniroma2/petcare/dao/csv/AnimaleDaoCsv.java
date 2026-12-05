package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Animale;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/*
 * Implementazione su file CSV di AnimaleDAO in sola lettura.
 * Precarica gli animali demo nel file data/animali.csv se è vuoto.
 */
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
        super(FILE_NAME);
        inizializzaAnimaliDemo();
    }

    @Override
    protected String[] getHeader() {
        return HEADER;
    }

    private void inizializzaAnimaliDemo() {
        try {
            if (!leggiTutteLeRighe().isEmpty()) {
                return;
            }

            int prossimoId = 1;

            Animale a1 = new Animale.Builder()
                    .id(prossimoId++)
                    .nome("Fido")
                    .tipoAnimale(TipoAnimale.CANE)
                    .razza("Labrador Retriever")
                    .sesso("Maschio")
                    .dataNascita(LocalDate.of(2021, 5, 14))
                    .peso(28.5)
                    .microchip("380260000123456")
                    .percorsoLibrettoPdf("libretti/fido_libretto.pdf")
                    .proprietarioEmail("proprietario1@petcare.it")
                    .build();

            Animale a2 = new Animale.Builder()
                    .id(prossimoId++)
                    .nome("Micio")
                    .tipoAnimale(TipoAnimale.GATTO)
                    .razza("Europeo")
                    .sesso("Maschio")
                    .dataNascita(LocalDate.of(2022, 9, 3))
                    .peso(4.2)
                    .microchip("")
                    .percorsoLibrettoPdf("libretti/micio_libretto.pdf")
                    .proprietarioEmail("proprietario1@petcare.it")
                    .build();

            Animale a3 = new Animale.Builder()
                    .id(prossimoId++)
                    .nome("Luna")
                    .tipoAnimale(TipoAnimale.CANE)
                    .razza("Border Collie")
                    .sesso("Femmina")
                    .dataNascita(LocalDate.of(2020, 11, 20))
                    .peso(18.0)
                    .microchip("380260000654321")
                    .percorsoLibrettoPdf("libretti/luna_libretto.pdf")
                    .proprietarioEmail("proprietario2@petcare.it")
                    .build();

            Animale a4 = new Animale.Builder()
                    .id(prossimoId)
                    .nome("Neve")
                    .tipoAnimale(TipoAnimale.CONIGLIO)
                    .razza("Ariete Nano")
                    .sesso("Femmina")
                    .dataNascita(LocalDate.of(2023, 3, 10))
                    .peso(1.6)
                    .microchip(null)
                    .percorsoLibrettoPdf("libretti/neve_libretto.pdf")
                    .proprietarioEmail("proprietario2@petcare.it")
                    .build();

            aggiungiRiga(convertiInRiga(a1));
            aggiungiRiga(convertiInRiga(a2));
            aggiungiRiga(convertiInRiga(a3));
            aggiungiRiga(convertiInRiga(a4));
        } catch (DAOException e) {
            logger.log(Level.SEVERE, "Errore durante l'inizializzazione degli animali demo nel CSV.", e);
        }
    }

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

    // Mappa una riga del CSV in un oggetto Animale, gestendo eventuali eccezioni di parsing
    private Animale mappaRigaInAnimale(String[] riga) throws DAOException {
        try {
            return new Animale.Builder()
                    .id(Integer.parseInt(riga[COL_ID]))
                    .nome(riga[COL_NOME])
                    .tipoAnimale(TipoAnimale.valueOf(riga[COL_TIPO_ANIMALE]))
                    .razza(riga[COL_RAZZA])
                    .sesso(riga[COL_SESSO])
                    .dataNascita(LocalDate.parse(riga[COL_DATA_NASCITA]))
                    .peso(Double.parseDouble(riga[COL_PESO]))
                    .microchip(riga[COL_MICROCHIP])
                    .percorsoLibrettoPdf(riga[COL_PERCORSO_LIBRETTO])
                    .proprietarioEmail(riga[COL_PROPRIETARIO_EMAIL])
                    .build();
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Dati animale corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }
}
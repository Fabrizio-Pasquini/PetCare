package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Struttura;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

/*
 * Implementazione su file CSV di StrutturaDAO in sola lettura.
 * Precarica le strutture demo nel file data/strutture.csv se è vuoto.
 */
public class StrutturaDaoCsv extends AbstractCsvDao implements StrutturaDAO {
    private static final String EMAIL_GESTORE_1 = "gestore1@petcare.it";
    private static final String EMAIL_GESTORE_2 = "gestore2@petcare.it";
    private static final String FILE_NAME = "strutture.csv";
    private static final String SUB_SEPARATORE = ",";
    private static final String[] HEADER = {
            "id", "nome", "via", "citta", "posti_totali", "tariffa_giornaliera",
            "gestore_email", "servizi_offerti", "tipi_animali_accettati"
    };

    private static final int COL_ID = 0;
    private static final int COL_NOME = 1;
    private static final int COL_VIA = 2;
    private static final int COL_CITTA = 3;
    private static final int COL_POSTI_TOTALI = 4;
    private static final int COL_TARIFFA = 5;
    private static final int COL_GESTORE_EMAIL = 6;
    private static final int COL_SERVIZI = 7;
    private static final int COL_TIPI_ANIMALI = 8;

    public StrutturaDaoCsv() {
        super(FILE_NAME);
        inizializzaStruttureDemo();
    }

    @Override
    protected String[] getHeader() {
        return HEADER;
    }

    private void inizializzaStruttureDemo() {
        try {
            if (!leggiTutteLeRighe().isEmpty()) {
                return;
            }

            int prossimoId = 1;

            Struttura s1 = new Struttura.Builder()
                    .id(prossimoId++)
                    .nome("Pet Resort Villa Borghese")
                    .indirizzo(new Indirizzo("Roma", "Via Veneto 88"))
                    .tariffaGiornaliera(40.0)
                    .postiTotali(10)
                    .serviziOfferti(EnumSet.allOf(TipoServizio.class))
                    .tipiAnimaliAccettati(EnumSet.allOf(TipoAnimale.class))
                    .gestoreEmail(EMAIL_GESTORE_2)
                    .build();

            Struttura s2 = new Struttura.Builder()
                    .id(prossimoId++)
                    .nome("Oasi degli Animali")
                    .indirizzo(new Indirizzo("Roma", "Via Appia Nuova 710"))
                    .tariffaGiornaliera(20.0)
                    .postiTotali(20)
                    .serviziOfferti(EnumSet.of(TipoServizio.PENSIONE))
                    .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.GATTO, TipoAnimale.CONIGLIO))
                    .gestoreEmail(EMAIL_GESTORE_1)
                    .build();


            Struttura s3 = new Struttura.Builder()
                    .id(prossimoId++)
                    .nome("Clinica e Pensione San Francesco")
                    .indirizzo(new Indirizzo("Monterotondo", "Via Salaria 112"))
                    .tariffaGiornaliera(30.0)
                    .postiTotali(8)
                    .serviziOfferti(EnumSet.of(TipoServizio.VISITA_VETERINARIA, TipoServizio.PENSIONE, TipoServizio.FISIOTERAPIA))
                    .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.CANE))
                    .gestoreEmail(EMAIL_GESTORE_1)
                    .build();

            Struttura s4 = new Struttura.Builder()
                    .id(prossimoId)
                    .nome("Clinica e Pensione San Marco")
                    .indirizzo(new Indirizzo("Rieti", "Via Roma 58"))
                    .tariffaGiornaliera(30.0)
                    .postiTotali(8)
                    .serviziOfferti(EnumSet.of(TipoServizio.VISITA_VETERINARIA, TipoServizio.PENSIONE, TipoServizio.FISIOTERAPIA))
                    .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.CANE))
                    .gestoreEmail(EMAIL_GESTORE_1)
                    .build();

            aggiungiRiga(convertiInRiga(s1));
            aggiungiRiga(convertiInRiga(s2));
            aggiungiRiga(convertiInRiga(s3));
            aggiungiRiga(convertiInRiga(s4));
        } catch (DAOException e) {
            logger.log(Level.SEVERE, "Errore durante l'inizializzazione delle strutture demo nel CSV.", e);
        }
    }

    @Override
    public synchronized Struttura trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }
        String[] riga = trovaRigaPerValore(COL_ID, String.valueOf(id));
        if (riga.length < HEADER.length) {
            return null;
        }
        return mappaRigaInStruttura(riga);
    }

    @Override
    public synchronized List<Struttura> trovaPerGestore(String gestoreEmail) throws DAOException {
        List<Struttura> risultato = new ArrayList<>();
        if (gestoreEmail == null || gestoreEmail.trim().isEmpty()) {
            return risultato;
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_GESTORE_EMAIL, gestoreEmail.trim().toLowerCase());
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInStruttura(riga));
            }
        }
        return risultato;
    }

    @Override
    public synchronized List<Struttura> trovaTutte() throws DAOException {
        List<Struttura> risultato = new ArrayList<>();
        for (String[] riga : leggiTutteLeRighe()) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInStruttura(riga));
            }
        }
        return risultato;
    }

    private String[] convertiInRiga(Struttura struttura) {
        return new String[]{
                String.valueOf(struttura.getId()),
                struttura.getNome(),
                struttura.getVia(),
                struttura.getCitta(),
                String.valueOf(struttura.getPostiTotali()),
                String.valueOf(struttura.getTariffaGiornaliera()),
                struttura.getGestoreEmail(),
                serializzaServizi(struttura.getServiziOfferti()),
                serializzaAnimali(struttura.getTipiAnimaliAccettati())
        };
    }

    private Struttura mappaRigaInStruttura(String[] riga) throws DAOException {
        // controllo garantisce che esistano tutte le colonne precedenti, ma non garantisce che siano valide (es. numeri negativi o stringhe vuote)
        if (riga == null || riga.length <= COL_TIPI_ANIMALI) {
            throw new DAOException("Riga CSV incompleta per la struttura.");
        }
        try {
            return new Struttura.Builder()
                    .id(Integer.parseInt(riga[COL_ID]))
                    .nome(riga[COL_NOME])
                    .indirizzo(new Indirizzo(riga[COL_CITTA], riga[COL_VIA]))
                    .postiTotali(Integer.parseInt(riga[COL_POSTI_TOTALI]))
                    .tariffaGiornaliera(Double.parseDouble(riga[COL_TARIFFA]))
                    .gestoreEmail(riga[COL_GESTORE_EMAIL])
                    .serviziOfferti(deserializzaServizi(riga[COL_SERVIZI]))
                    .tipiAnimaliAccettati(deserializzaAnimali(riga[COL_TIPI_ANIMALI]))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati struttura corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }

    private String serializzaServizi(Set<TipoServizio> servizi) {
        List<String> nomi = new ArrayList<>();
        for (TipoServizio servizio : servizi) {
            nomi.add(servizio.name());
        }
        return String.join(SUB_SEPARATORE, nomi);
    }

    private Set<TipoServizio> deserializzaServizi(String valore) {
        Set<TipoServizio> servizi = EnumSet.noneOf(TipoServizio.class);
        if (valore == null || valore.trim().isEmpty()) {
            return servizi;
        }
        for (String token : valore.split(SUB_SEPARATORE)) {
            if (!token.trim().isEmpty()) {
                servizi.add(TipoServizio.valueOf(token.trim()));
            }
        }
        return servizi;
    }

    private String serializzaAnimali(Set<TipoAnimale> animali) {
        List<String> nomi = new ArrayList<>();
        for (TipoAnimale animale : animali) {
            nomi.add(animale.name());
        }
        return String.join(SUB_SEPARATORE, nomi);
    }

    private Set<TipoAnimale> deserializzaAnimali(String valore) {
        Set<TipoAnimale> animali = EnumSet.noneOf(TipoAnimale.class);
        if (valore == null || valore.trim().isEmpty()) {
            return animali;
        }
        for (String token : valore.split(SUB_SEPARATORE)) {
            if (!token.trim().isEmpty()) {
                animali.add(TipoAnimale.valueOf(token.trim()));
            }
        }
        return animali;
    }
}
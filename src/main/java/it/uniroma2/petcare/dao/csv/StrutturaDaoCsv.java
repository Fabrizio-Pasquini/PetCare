package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.DemoDataProvider;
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

// DAO CSV in sola lettura per recuperare le strutture dal file data/strutture.csv
public class StrutturaDaoCsv extends AbstractCsvDao implements StrutturaDAO {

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
        super(FILE_NAME, HEADER);
        inizializzaStruttureDemo();
    }

    // Se il file strutture.csv e' vuoto, scrive le strutture demo fornite da DemoDataProvider
    private void inizializzaStruttureDemo() {
        try {
            if (!leggiTutteLeRighe().isEmpty()) {
                return;
            }
            for (Struttura struttura : DemoDataProvider.creaStruttureDemo()) {
                aggiungiRiga(convertiInRiga(struttura));
            }
        } catch (DAOException e) {
            logger.log(Level.SEVERE, "Errore durante l'inizializzazione delle strutture demo nel CSV.", e);
        }
    }

    // Cerca una singola struttura tramite ID; torna null se non esiste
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

    // Restituisce tutte le strutture gestite da un certo gestore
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

    // Restituisce tutte le strutture presenti nel file CSV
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

    // Trasforma una Struttura nell'array di campi pronto per essere scritto come riga CSV
    private String[] convertiInRiga(Struttura struttura) {
        return new String[]{
                String.valueOf(struttura.getId()),
                struttura.getNome(),
                struttura.getVia(),
                struttura.getCitta(),
                String.valueOf(struttura.getPostiTotali()),
                String.valueOf(struttura.getTariffaGiornaliera()),
                struttura.getGestoreEmail(),
                serializzaEnum(struttura.getServiziOfferti()),
                serializzaEnum(struttura.getTipiAnimaliAccettati())
        };
    }

    // Ricostruisce una Struttura leggendo e validando tutti i campi della riga CSV
    private Struttura mappaRigaInStruttura(String[] riga) throws DAOException {
        if (riga == null || riga.length < HEADER.length) {
            throw new DAOException("Riga CSV incompleta per la struttura.");
        }
        try {
            return new Struttura.Builder()
                    .id(Integer.parseInt(riga[COL_ID].trim()))
                    .nome(riga[COL_NOME])
                    .indirizzo(new Indirizzo(riga[COL_CITTA], riga[COL_VIA]))
                    .postiTotali(Integer.parseInt(riga[COL_POSTI_TOTALI].trim()))
                    .tariffaGiornaliera(Double.parseDouble(riga[COL_TARIFFA].trim()))
                    .gestoreEmail(riga[COL_GESTORE_EMAIL])
                    .serviziOfferti(deserializzaEnum(riga[COL_SERVIZI], TipoServizio.class))
                    .tipiAnimaliAccettati(deserializzaEnum(riga[COL_TIPI_ANIMALI], TipoAnimale.class))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati struttura corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }

    // Converte un insieme di enum in una stringa separata da virgole (es. "CANE,GATTO")
    private <E extends Enum<E>> String serializzaEnum(Set<E> valori) {
        List<String> nomi = new ArrayList<>();
        for (E valore : valori) {
            nomi.add(valore.name());
        }
        return String.join(SUB_SEPARATORE, nomi);
    }

    // Ricostruisce un EnumSet a partire da una stringa di nomi enum separati da virgole
    private <E extends Enum<E>> Set<E> deserializzaEnum(String testo, Class<E> tipoEnum) {
        Set<E> risultato = EnumSet.noneOf(tipoEnum);
        if (testo == null || testo.trim().isEmpty()) {
            return risultato;
        }
        for (String token : testo.split(SUB_SEPARATORE)) {
            if (!token.trim().isEmpty()) {
                risultato.add(Enum.valueOf(tipoEnum, token.trim()));
            }
        }
        return risultato;
    }
}

package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.enums.StatoPrenotazione;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.AttivitaDiario;
import it.uniroma2.petcare.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/*
 * Implementazione su file CSV di PrenotazioneDAO.
 * Salva prenotazioni e relative attività del diario nel file data/prenotazioni.csv.
 * Il file parte vuoto e viene popolato dinamicamente durante l'utilizzo dell'applicazione.
 */
public class PrenotazioneDaoCsv extends AbstractCsvDao implements PrenotazioneDAO {

    private static final String FILE_NAME = "prenotazioni.csv";
    // Separatori interni per salvare l'intera lista del diario in un'unica cella CSV senza conflitti con ";"
    private static final String SEP_ATTIVITA = "|";
    private static final String SEP_CAMPO_ATTIVITA = "~";

    private static final String[] HEADER = {
            "id", "proprietario_email", "animale_id", "struttura_id", "servizio",
            "data_inizio", "data_fine", "stato", "motivo_rifiuto", "diario_attivita"
    };

    // Indici delle colonne per evitare "magic numbers" nel codice
    private static final int COL_ID = 0;
    private static final int COL_PROPRIETARIO_EMAIL = 1;
    private static final int COL_ANIMALE_ID = 2;
    private static final int COL_STRUTTURA_ID = 3;
    private static final int COL_SERVIZIO = 4;
    private static final int COL_DATA_INIZIO = 5;
    private static final int COL_DATA_FINE = 6;
    private static final int COL_STATO = 7;
    private static final int COL_MOTIVO_RIFIUTO = 8;
    private static final int COL_DIARIO = 9;

    // Numero atteso di campi per ogni singola AttivitaDiario (id, data, ora, titolo, descrizione)
    private static final int CAMPI_ATTIVITA = 5;

    public PrenotazioneDaoCsv() {
        super(FILE_NAME);
    }

    @Override
    protected String[] getHeader() {
        return HEADER;
    }

    // Salva una nuova prenotazione in coda al file, generando automaticamente l'ID se non è ancora assegnato
    @Override
    public synchronized void salva(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile salvare una prenotazione null.");
        }
        int id = prenotazione.getId() > 0 ? prenotazione.getId() : calcolaProssimoId(COL_ID);
        aggiungiRiga(convertiInRiga(id, prenotazione));
    }

    // Cerca una prenotazione specifica tramite il suo ID univoco
    @Override
    public synchronized Prenotazione trovaPerId(int id) throws DAOException {
        if (id <= 0) {
            return null;
        }
        String[] riga = trovaRigaPerValore(COL_ID, String.valueOf(id));
        if (riga.length < HEADER.length) {
            return null;
        }
        return mappaRigaInPrenotazione(riga);
    }

    // Restituisce tutte le prenotazioni effettuate da un determinato proprietario
    @Override
    public synchronized List<Prenotazione> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        List<Prenotazione> risultato = new ArrayList<>();
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return risultato;
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_PROPRIETARIO_EMAIL, proprietarioEmail.trim().toLowerCase());
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInPrenotazione(riga));
            }
        }
        return risultato;
    }

    // Restituisce tutte le prenotazioni associate a una struttura (usato dal gestore e per il calcolo disponibilità)
    @Override
    public synchronized List<Prenotazione> trovaPerStruttura(int strutturaId) throws DAOException {
        List<Prenotazione> risultato = new ArrayList<>();
        if (strutturaId <= 0) {
            return risultato;
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_STRUTTURA_ID, String.valueOf(strutturaId));
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInPrenotazione(riga));
            }
        }
        return risultato;
    }

    // Aggiorna una prenotazione esistente (es. cambio stato, motivo rifiuto o nuove voci nel diario) riscrivendo il file
    @Override
    public synchronized void aggiorna(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile aggiornare una prenotazione null.");
        }
        List<String[]> righe = leggiTutteLeRighe();
        String idTarget = String.valueOf(prenotazione.getId());
        boolean trovata = false;

        for (int i = 0; i < righe.size(); i++) {
            String[] riga = righe.get(i);
            if (riga.length > COL_ID && riga[COL_ID].equals(idTarget)) {
                righe.set(i, convertiInRiga(prenotazione.getId(), prenotazione));
                trovata = true;
                break;
            }
        }

        if (!trovata) {
            throw new DAOException("Prenotazione non trovata con ID: " + prenotazione.getId());
        }
        riscriviFile(righe);
    }

    // Trasforma l'oggetto Prenotazione in un array di stringhe pronto per essere scritto come riga CSV
    private String[] convertiInRiga(int id, Prenotazione prenotazione) {
        return new String[]{
                String.valueOf(id),
                prenotazione.getProprietarioEmail(),
                String.valueOf(prenotazione.getAnimaleId()),
                String.valueOf(prenotazione.getStrutturaId()),
                prenotazione.getServizio().name(),
                prenotazione.getDataInizio().toString(),
                prenotazione.getDataFine().toString(),
                prenotazione.getStato().name(),
                prenotazione.getMotivoRifiuto() == null ? "" : prenotazione.getMotivoRifiuto(),
                serializzaDiario(prenotazione.getDiarioAttivita())
        };
    }

    // Ricostruisce l'oggetto Prenotazione leggendo i campi da una riga del file CSV
    private Prenotazione mappaRigaInPrenotazione(String[] riga) throws DAOException {
        try {
            Prenotazione prenotazione = new Prenotazione(
                    Integer.parseInt(riga[COL_ID]),
                    riga[COL_PROPRIETARIO_EMAIL],
                    Integer.parseInt(riga[COL_ANIMALE_ID]),
                    Integer.parseInt(riga[COL_STRUTTURA_ID]),
                    TipoServizio.valueOf(riga[COL_SERVIZIO]),
                    LocalDate.parse(riga[COL_DATA_INIZIO]),
                    LocalDate.parse(riga[COL_DATA_FINE])
            );

            // Ripristina stato, eventuale motivo di rifiuto e lista del diario già salvati su file
            StatoPrenotazione stato = StatoPrenotazione.valueOf(riga[COL_STATO]);
            String motivoRifiuto = riga[COL_MOTIVO_RIFIUTO].isEmpty() ? null : riga[COL_MOTIVO_RIFIUTO];
            List<AttivitaDiario> diario = deserializzaDiario(riga[COL_DIARIO]);

            prenotazione.ripristinaStato(stato, motivoRifiuto, diario);
            return prenotazione;
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Dati prenotazione corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }

    // Converte la lista di attività del diario in una singola stringa (es. "1~2026-12-03~09:30~Pasto~Crocchette|2~...")
    private String serializzaDiario(List<AttivitaDiario> attivita) {
        if (attivita == null || attivita.isEmpty()) {
            return "";
        }
        List<String> blocchi = new ArrayList<>();
        for (AttivitaDiario a : attivita) {
            String blocco = a.getId()
                    + SEP_CAMPO_ATTIVITA + a.getData()
                    + SEP_CAMPO_ATTIVITA + a.getOra()
                    + SEP_CAMPO_ATTIVITA + pulisciTestoDiario(a.getTitolo())
                    + SEP_CAMPO_ATTIVITA + pulisciTestoDiario(a.getDescrizione());
            blocchi.add(blocco);
        }
        return String.join(SEP_ATTIVITA, blocchi);
    }

    // Spezza la cella del diario sul separatore "|" per ricostruire la lista di AttivitaDiario
    private List<AttivitaDiario> deserializzaDiario(String valore) {
        List<AttivitaDiario> diario = new ArrayList<>();
        if (valore == null || valore.trim().isEmpty()) {
            return diario;
        }
        // Pattern.quote tratta "|" come carattere letterale e non come operatore OR delle espressioni regolari
        String[] blocchi = valore.split(Pattern.quote(SEP_ATTIVITA));
        for (String blocco : blocchi) {
            if (!blocco.trim().isEmpty()) {
                diario.add(mappaBloccoInAttivita(blocco));
            }
        }
        return diario;
    }

    // Ricostruisce una singola AttivitaDiario a partire dal blocco separato da "~"
    private AttivitaDiario mappaBloccoInAttivita(String blocco) {
        // Il limite -1 mantiene anche il campo descrizione se vuoto in fondo al blocco
        String[] campi = blocco.split(Pattern.quote(SEP_CAMPO_ATTIVITA), -1);
        if (campi.length < CAMPI_ATTIVITA) {
            throw new IllegalArgumentException("Formato attività diario non valido: " + blocco);
        }
        return new AttivitaDiario(
                Integer.parseInt(campi[0]),
                LocalDate.parse(campi[1]),
                LocalTime.parse(campi[2]),
                campi[3],
                campi[4]
        );
    }

    // Evita che eventuali "|" o "~" nel testo inserito dal gestore rompano il formato del diario
    private String pulisciTestoDiario(String testo) {
        if (testo == null) {
            return "";
        }
        return testo.replace(SEP_ATTIVITA, "/").replace(SEP_CAMPO_ATTIVITA, "-").trim();
    }
}
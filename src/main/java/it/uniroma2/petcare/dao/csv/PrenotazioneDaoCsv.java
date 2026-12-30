package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.enums.StatoPrenotazione;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Prenotazione;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// DAO CSV per gestire le prenotazioni nel file data/prenotazioni.csv
public class PrenotazioneDaoCsv extends AbstractCsvDao implements PrenotazioneDAO {

    private static final String FILE_NAME = "prenotazioni.csv";
    private static final String[] HEADER = {
            "id", "proprietario_email", "animale_id", "struttura_id", "servizio",
            "data_inizio", "data_fine", "stato", "motivo_rifiuto"
    };

    private static final int COL_ID = 0;
    private static final int COL_PROPRIETARIO_EMAIL = 1;
    private static final int COL_ANIMALE_ID = 2;
    private static final int COL_STRUTTURA_ID = 3;
    private static final int COL_SERVIZIO = 4;
    private static final int COL_DATA_INIZIO = 5;
    private static final int COL_DATA_FINE = 6;
    private static final int COL_STATO = 7;
    private static final int COL_MOTIVO_RIFIUTO = 8;

    public PrenotazioneDaoCsv() {
        super(FILE_NAME, HEADER);
    }

    // Salva una nuova prenotazione in coda al file assegnandole un nuovo ID progressivo e lo restituisce
    @Override
    public synchronized int salva(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile salvare una prenotazione null.");
        }
        int id = calcolaProssimoId(COL_ID);
        aggiungiRiga(convertiInRiga(id, prenotazione));
        return id;
    }

    // Cerca una singola prenotazione tramite ID; torna null se non esiste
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

    // Restituisce tutte le prenotazioni fatte da un certo proprietario
    @Override
    public synchronized List<Prenotazione> trovaPerProprietario(String proprietarioEmail) throws DAOException {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return new ArrayList<>();
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_PROPRIETARIO_EMAIL, proprietarioEmail.trim().toLowerCase());
        return mappaRigheInPrenotazioni(righe);
    }

    // Restituisce tutte le prenotazioni associate a una certa struttura
    @Override
    public synchronized List<Prenotazione> trovaPerStruttura(int strutturaId) throws DAOException {
        if (strutturaId <= 0) {
            return new ArrayList<>();
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_STRUTTURA_ID, String.valueOf(strutturaId));
        return mappaRigheInPrenotazioni(righe);
    }

    // Aggiorna stato e motivo di rifiuto di una prenotazione esistente riscrivendo il file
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

    // Converte una lista di righe CSV valide in oggetti Prenotazione
    private List<Prenotazione> mappaRigheInPrenotazioni(List<String[]> righe) throws DAOException {
        List<Prenotazione> risultato = new ArrayList<>();
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInPrenotazione(riga));
            }
        }
        return risultato;
    }

    // Trasforma una Prenotazione nell'array di campi pronto per essere scritto come riga CSV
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
                prenotazione.getMotivoRifiuto() == null ? "" : prenotazione.getMotivoRifiuto()
        };
    }

    // Ricostruisce una Prenotazione (con stato ed eventuale motivo rifiuto) da una riga CSV
    private Prenotazione mappaRigaInPrenotazione(String[] riga) throws DAOException {
        try {
            Prenotazione prenotazione = new Prenotazione(
                    Integer.parseInt(riga[COL_ID].trim()),
                    riga[COL_PROPRIETARIO_EMAIL],
                    Integer.parseInt(riga[COL_ANIMALE_ID].trim()),
                    Integer.parseInt(riga[COL_STRUTTURA_ID].trim()),
                    TipoServizio.valueOf(riga[COL_SERVIZIO].trim()),
                    LocalDate.parse(riga[COL_DATA_INIZIO].trim()),
                    LocalDate.parse(riga[COL_DATA_FINE].trim())
            );

            StatoPrenotazione stato = StatoPrenotazione.valueOf(riga[COL_STATO].trim());
            String motivoRifiuto = riga[COL_MOTIVO_RIFIUTO].isEmpty() ? null : riga[COL_MOTIVO_RIFIUTO];

            prenotazione.ripristinaStato(stato, motivoRifiuto);
            return prenotazione;
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Dati prenotazione corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }
}

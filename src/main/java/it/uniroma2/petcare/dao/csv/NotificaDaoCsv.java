package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Notifica;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// DAO CSV per salvare e leggere gli avvisi della campanella nel file data/notifiche.csv
public class NotificaDaoCsv extends AbstractCsvDao implements NotificaDAO {

    private static final String FILE_NAME = "notifiche.csv";
    private static final String[] HEADER = {
            "id", "destinatario_email", "messaggio", "data_ora", "letta"
    };

    private static final int COL_ID = 0;
    private static final int COL_DESTINATARIO_EMAIL = 1;
    private static final int COL_MESSAGGIO = 2;
    private static final int COL_DATA_ORA = 3;
    private static final int COL_LETTA = 4;

    public NotificaDaoCsv() {
        super(FILE_NAME, HEADER);
    }

    // Salva una nuova notifica in coda al file assegnandole un nuovo ID progressivo e lo restituisce
    @Override
    public synchronized int salva(Notifica notifica) throws DAOException {
        if (notifica == null) {
            throw new DAOException("Impossibile salvare una notifica null.");
        }
        int id = calcolaProssimoId(COL_ID);
        aggiungiRiga(convertiInRiga(id, notifica));
        return id;
    }

    // Restituisce tutte le notifiche destinate a un certo utente
    @Override
    public synchronized List<Notifica> trovaPerDestinatario(String destinatarioEmail) throws DAOException {
        List<Notifica> risultato = new ArrayList<>();
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return risultato;
        }
        List<String[]> righe = trovaTutteRighePerValore(COL_DESTINATARIO_EMAIL, destinatarioEmail.trim().toLowerCase());
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length) {
                risultato.add(mappaRigaInNotifica(riga));
            }
        }
        return risultato;
    }

    // Conta le notifiche non ancora lette senza dover ricostruire gli oggetti Notifica completi
    @Override
    public synchronized int contaNonLette(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return 0;
        }
        int conteggio = 0;
        List<String[]> righe = trovaTutteRighePerValore(COL_DESTINATARIO_EMAIL, destinatarioEmail.trim().toLowerCase());
        for (String[] riga : righe) {
            if (riga.length >= HEADER.length && !Boolean.parseBoolean(riga[COL_LETTA].trim())) {
                conteggio++;
            }
        }
        return conteggio;
    }

    // Segna come lette tutte le notifiche non lette dell'utente e riscrive il file solo se cambia qualcosa
    @Override
    public synchronized void segnaTutteComeLette(String destinatarioEmail) throws DAOException {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return;
        }
        String emailTarget = destinatarioEmail.trim().toLowerCase();
        List<String[]> righe = leggiTutteLeRighe();
        boolean modificata = false;

        for (String[] riga : righe) {
            if (riga.length >= HEADER.length
                    && riga[COL_DESTINATARIO_EMAIL].equalsIgnoreCase(emailTarget)
                    && !Boolean.parseBoolean(riga[COL_LETTA].trim())) {
                riga[COL_LETTA] = String.valueOf(true);
                modificata = true;
            }
        }

        if (modificata) {
            riscriviFile(righe);
        }
    }

    // Trasforma una Notifica nell'array di campi pronto per essere scritto come riga CSV
    private String[] convertiInRiga(int id, Notifica notifica) {
        return new String[]{
                String.valueOf(id),
                notifica.getDestinatarioEmail(),
                notifica.getMessaggio(),
                notifica.getDataOra().toString(),
                String.valueOf(notifica.isLetta())
        };
    }

    // Ricostruisce una Notifica dal CSV mantenendo data originale e stato di lettura
    private Notifica mappaRigaInNotifica(String[] riga) throws DAOException {
        try {
            return new Notifica(
                    Integer.parseInt(riga[COL_ID].trim()),
                    riga[COL_DESTINATARIO_EMAIL],
                    riga[COL_MESSAGGIO],
                    LocalDateTime.parse(riga[COL_DATA_ORA].trim()),
                    Boolean.parseBoolean(riga[COL_LETTA].trim())
            );
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Dati notifica corrotti nel file CSV per l'ID: " + riga[COL_ID], e);
        }
    }
}

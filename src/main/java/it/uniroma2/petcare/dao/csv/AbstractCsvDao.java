package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.exception.DAOException;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// Classe base per tutti i DAO su file CSV nella cartella data/.
// Centralizza la creazione del file, lettura/scrittura righe, ricerca per colonna e calcolo dell'ID.
public abstract class AbstractCsvDao {

    protected static final String CSV_BASE_DIR = "data";
    protected static final String SEPARATORE = ";";

    protected final Logger logger;
    protected final Path csvPath;
    private final String[] header;

    // Riceve nome file e intestazione direttamente dal figlio, cosi' evita chiamate a metodi astratti nel costruttore
    protected AbstractCsvDao(String nomeFile, String[] header) {
        if (header == null || header.length == 0) {
            throw new IllegalArgumentException("L'intestazione del CSV non può essere vuota.");
        }
        this.logger = Logger.getLogger(this.getClass().getName());
        this.csvPath = Path.of(CSV_BASE_DIR, nomeFile);
        this.header = header.clone();
        inizializzaFileCsv();
    }

    // Se il file CSV non esiste ancora, crea la cartella data/ e scrive la riga di intestazione
    private void inizializzaFileCsv() {
        if (Files.exists(csvPath)) {
            return;
        }
        try {
            Path cartella = csvPath.getParent();
            if (cartella != null) {
                Files.createDirectories(cartella);
            }
            riscriviFile(new ArrayList<>());
        } catch (IOException | DAOException e) {
            logger.log(Level.SEVERE, e, () -> "Errore durante l'inizializzazione del file CSV: " + csvPath);
        }
    }

    // Legge tutto il file saltando la prima riga (intestazione) e restituisce ogni riga divisa sul separatore ";"
    protected synchronized List<String[]> leggiTutteLeRighe() throws DAOException {
        List<String[]> righe = new ArrayList<>();
        if (!Files.exists(csvPath)) {
            return righe;
        }
        try {
            List<String> linee = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (int i = 1; i < linee.size(); i++) {
                String linea = linee.get(i);
                if (!linea.trim().isEmpty()) {
                    // Il limite -1 serve a non perdere eventuali campi vuoti in fondo alla riga
                    righe.add(linea.split(SEPARATORE, -1));
                }
            }
        } catch (IOException e) {
            throw new DAOException("Errore durante la lettura del file CSV: " + csvPath.getFileName(), e);
        }
        return righe;
    }

    // Aggiunge una singola riga in coda al file CSV senza dover riscrivere tutto il resto
    protected synchronized void aggiungiRiga(String[] riga) throws DAOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                csvPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(formattaRiga(riga));
            writer.newLine();
        } catch (IOException e) {
            throw new DAOException("Errore durante la scrittura nel file CSV: " + csvPath.getFileName(), e);
        }
    }

    // Sovrascrive l'intero file CSV partendo dall'intestazione e scrivendo tutte le righe passate
    protected synchronized void riscriviFile(List<String[]> righeDati) throws DAOException {
        try (BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8)) {
            writer.write(formattaRiga(header));
            writer.newLine();
            for (String[] riga : righeDati) {
                writer.write(formattaRiga(riga));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DAOException("Errore durante l'aggiornamento del file CSV: " + csvPath.getFileName(), e);
        }
    }

    // Cerca la prima riga che ha un certo valore nella colonna indicata; torna array vuoto se non trova nulla
    protected synchronized String[] trovaRigaPerValore(int indiceColonna, String valore) throws DAOException {
        if (valore == null) {
            return new String[0];
        }
        String target = valore.trim();
        for (String[] riga : leggiTutteLeRighe()) {
            if (riga.length > indiceColonna && riga[indiceColonna].equalsIgnoreCase(target)) {
                return riga;
            }
        }
        return new String[0];
    }

    // Come trovaRigaPerValore ma restituisce tutte le righe che corrispondono al valore cercato
    protected synchronized List<String[]> trovaTutteRighePerValore(int indiceColonna, String valore) throws DAOException {
        List<String[]> risultati = new ArrayList<>();
        if (valore == null) {
            return risultati;
        }
        String target = valore.trim();
        for (String[] riga : leggiTutteLeRighe()) {
            if (riga.length > indiceColonna && riga[indiceColonna].equalsIgnoreCase(target)) {
                risultati.add(riga);
            }
        }
        return risultati;
    }

    // Scorre tutti gli ID presenti nel CSV e restituisce (ID massimo + 1), simulando l'AUTO_INCREMENT
    protected synchronized int calcolaProssimoId(int indiceColonnaId) throws DAOException {
        int maxId = 0;
        for (String[] riga : leggiTutteLeRighe()) {
            if (riga.length > indiceColonnaId) {
                try {
                    int id = Integer.parseInt(riga[indiceColonnaId]);
                    if (id > maxId) {
                        maxId = id;
                    }
                } catch (NumberFormatException _) {
                    logger.log(Level.WARNING, "ID non valido nel CSV: {0}", riga[indiceColonnaId]);
                }
            }
        }
        return maxId + 1;
    }

    // Pulisce tutti i campi e li unisce con ";" per formare una riga CSV valida
    private String formattaRiga(String[] campi) {
        String[] puliti = new String[campi.length];
        for (int i = 0; i < campi.length; i++) {
            puliti[i] = pulisciCampo(campi[i]);
        }
        return String.join(SEPARATORE, puliti);
    }

    // Sostituisce ";" e caratteri di a capo cosi' un testo inserito dall'utente non rompe le colonne del CSV
    private String pulisciCampo(String valore) {
        if (valore == null) {
            return "";
        }
        return valore.replace(SEPARATORE, ",").replace("\n", " ").replace("\r", " ").trim();
    }
}

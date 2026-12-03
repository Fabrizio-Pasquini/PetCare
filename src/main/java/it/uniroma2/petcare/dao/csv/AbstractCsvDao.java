package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.exception.DAOException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * Classe base astratta per tutti i DAO su file CSV.
 * Gestisce la creazione del file, lettura, scrittura, ricerca per colonna e calcolo dell'ID.
 */
public abstract class AbstractCsvDao {

    protected static final String CSV_BASE_DIR = "data/";
    protected static final String SEPARATORE = ";";

    protected final Logger logger;
    protected final File csvFile;

    protected AbstractCsvDao(String nomeFile) {
        this.logger = Logger.getLogger(this.getClass().getName());
        this.csvFile = new File(CSV_BASE_DIR + nomeFile);
        inizializzaFileCsv();
    }

    // Ogni sottoclasse definisce le colonne della propria intestazione
    protected abstract String[] getHeader();

    // Crea il file CSV se non esiste e scrive l'intestazione
    private void inizializzaFileCsv() {
        if (csvFile.exists()) {
            return;
        }
        File cartella = csvFile.getParentFile();
        if (cartella != null && !cartella.exists() && !cartella.mkdirs()) {
            logger.log(Level.WARNING, "Impossibile creare la cartella: {0}", cartella.getPath());
        }
        try {
            riscriviFile(new ArrayList<>());
        } catch (DAOException e) {
            // Eseguito dal logger solo se il livello di log è impostato su SEVERE, evitando la costruzione della stringa se non necessario
            logger.log(Level.SEVERE, e, () -> "Errore durante l'inizializzazione del file CSV: " + csvFile.getPath());
        }
    }

    // Ritorna una lista di array di stringhe, dove ogni array rappresenta una riga del CSV (escludendo l'intestazione)
    protected synchronized List<String[]> leggiTutteLeRighe() throws DAOException {
        List<String[]> righe = new ArrayList<>();
        if (!csvFile.exists()) {
            return righe;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return righe;
            }
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    // Il limite -1 mantiene anche eventuali campi vuoti in fondo alla riga
                    righe.add(linea.split(SEPARATORE, -1));
                }
            }
        } catch (IOException e) {
            throw new DAOException("Errore durante la lettura del file CSV: " + csvFile.getName(), e);
        }
        return righe;
    }

    // Aggiunge una nuova riga al file CSV (senza riscrivere l'intero file)
    protected synchronized void aggiungiRiga(String[] riga) throws DAOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvFile, true), StandardCharsets.UTF_8))) {
            writer.write(formattaRiga(riga));
            writer.newLine();
        } catch (IOException e) {
            throw new DAOException("Errore durante la scrittura nel file CSV: " + csvFile.getName(), e);
        }
    }

    // Riscrive l'intero file CSV con le righe fornite, sovrascrivendo il contenuto precedente
    protected synchronized void riscriviFile(List<String[]> righeDati) throws DAOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvFile, false), StandardCharsets.UTF_8))) {
            writer.write(formattaRiga(getHeader()));
            writer.newLine();
            for (String[] riga : righeDati) {
                writer.write(formattaRiga(riga));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DAOException("Errore durante l'aggiornamento del file CSV: " + csvFile.getName(), e);
        }
    }

    // Cerca la prima riga che corrisponde al valore specificato in una colonna specifica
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

    // Cerca tutte le righe che corrispondono al valore specificato in una colonna specifica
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

    // Calcola il prossimo ID disponibile leggendo tutte le righe e trovando il massimo ID esistente nella colonna specificata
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

    // Evita che eventuali ";" o "a capo" nei testi rompano la struttura del CSV
    protected String pulisciCampo(String valore) {
        if (valore == null) {
            return "";
        }
        return valore.replace(SEPARATORE, ",").replace("\n", " ").replace("\r", " ").trim();
    }

    // Converte un array di campi in una riga CSV, separando i campi con il separatore definito
    private String formattaRiga(String[] campi) {
        String[] puliti = new String[campi.length];
        for (int i = 0; i < campi.length; i++) {
            puliti[i] = pulisciCampo(campi[i]);
        }
        return String.join(SEPARATORE, puliti);
    }
}
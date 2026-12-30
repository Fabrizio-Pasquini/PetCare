package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.DemoDataProvider;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.enums.TipoUtente;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.GestoreStruttura;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Proprietario;
import it.uniroma2.petcare.model.Utente;

import java.util.logging.Level;

// DAO CSV per leggere gli utenti (sia proprietari che gestori) dal file data/utenti.csv
public class UtenteDaoCsv extends AbstractCsvDao implements UtenteDAO {

    private static final String FILE_NAME = "utenti.csv";
    private static final String[] HEADER = {
            "email", "password", "nome", "cognome", "via", "citta", "telefono", "tipo", "partita_iva"
    };

    private static final int COL_EMAIL = 0;
    private static final int COL_PASSWORD = 1;
    private static final int COL_NOME = 2;
    private static final int COL_COGNOME = 3;
    private static final int COL_VIA = 4;
    private static final int COL_CITTA = 5;
    private static final int COL_TELEFONO = 6;
    private static final int COL_TIPO = 7;
    private static final int COL_PARTITA_IVA = 8;

    public UtenteDaoCsv() {
        super(FILE_NAME, HEADER);
        inizializzaUtentiDemo();
    }

    // Se il file utenti.csv e' vuoto, scrive i 4 utenti demo forniti da DemoDataProvider
    private void inizializzaUtentiDemo() {
        try {
            if (!leggiTutteLeRighe().isEmpty()) {
                return;
            }
            for (Utente utente : DemoDataProvider.creaUtentiDemo()) {
                aggiungiRiga(convertiInRiga(utente));
            }
        } catch (DAOException e) {
            logger.log(Level.SEVERE, "Errore durante l'inizializzazione degli utenti demo nel CSV.", e);
        }
    }

    // Cerca un utente nel CSV usando l'email; torna null se non esiste
    @Override
    public synchronized Utente trovaPerEmail(String email) throws DAOException {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String[] riga = trovaRigaPerValore(COL_EMAIL, email.trim().toLowerCase());
        if (riga.length < HEADER.length) {
            return null;
        }
        return mappaRigaInUtente(riga);
    }

    // Trasforma un Utente nell'array di campi pronto per essere scritto come riga CSV
    private String[] convertiInRiga(Utente utente) {
        String partitaIva = (utente instanceof GestoreStruttura gestore) ? gestore.getPartitaIva() : "";
        return new String[]{
                utente.getEmail(),
                utente.getPassword(),
                utente.getNome(),
                utente.getCognome(),
                utente.getVia(),
                utente.getCitta(),
                utente.getTelefono(),
                utente.getTipo().name(),
                partitaIva
        };
    }

    // Ricostruisce un Proprietario o un GestoreStruttura leggendo i campi dalla riga CSV
    private Utente mappaRigaInUtente(String[] riga) throws DAOException {
        try {
            TipoUtente tipo = TipoUtente.valueOf(riga[COL_TIPO].trim());
            Indirizzo indirizzo = new Indirizzo(riga[COL_CITTA], riga[COL_VIA]);

            if (tipo == TipoUtente.PROPRIETARIO_ANIMALE) {
                return new Proprietario(
                        riga[COL_NOME],
                        riga[COL_COGNOME],
                        indirizzo,
                        riga[COL_TELEFONO],
                        riga[COL_EMAIL],
                        riga[COL_PASSWORD]
                );
            }
            return new GestoreStruttura(
                    riga[COL_NOME],
                    riga[COL_COGNOME],
                    indirizzo,
                    riga[COL_TELEFONO],
                    riga[COL_EMAIL],
                    riga[COL_PASSWORD],
                    riga[COL_PARTITA_IVA]
            );
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati utente corrotti nel file CSV per l'email: " + riga[COL_EMAIL], e);
        }
    }
}

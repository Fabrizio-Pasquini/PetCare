package it.uniroma2.petcare.dao.csv;

import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.enums.TipoUtente;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.GestoreStruttura;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Proprietario;
import it.uniroma2.petcare.model.Utente;
import java.util.logging.Level;

/*
 * Implementazione su file CSV di UtenteDAO.
 * Salva sia Proprietari che Gestori Struttura nel file data/utenti.csv distinguendoli tramite la colonna "tipo".
 */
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
        super(FILE_NAME);
        inizializzaUtentiDemo();
    }

    @Override
    protected String[] getHeader() {
        return HEADER;
    }

    private void inizializzaUtentiDemo() {
        try {
            if (!leggiTutteLeRighe().isEmpty()) {
                return;
            }

            Utente p1 = new Proprietario(
                    "Mario", "Rossi", new Indirizzo("Via Roma 10", "Roma"),
                    "3331112222", "proprietario1@petcare.it", "MarioRossi1234"
            );
            Utente p2 = new Proprietario(
                    "Giulia", "Bianchi", new Indirizzo("Via Milano 25", "Roma"),
                    "3332223333", "proprietario2@petcare.it", "GiuliaBianchi1234"
            );
            Utente g1 = new GestoreStruttura(
                    "Luca", "Verdi", new Indirizzo("Via Appia 50", "Roma"),
                    "3334445555", "gestore1@petcare.it", "Gestore1234", "12345678901"
            );
            Utente g2 = new GestoreStruttura(
                    "Sara", "Neri", new Indirizzo("Via Tuscolana 88", "Roma"),
                    "3336667777", "gestore2@petcare.it", "SaraNeri1234", "98765432109"
            );

            aggiungiRiga(convertiInRiga(p1));
            aggiungiRiga(convertiInRiga(p2));
            aggiungiRiga(convertiInRiga(g1));
            aggiungiRiga(convertiInRiga(g2));
        } catch (DAOException e) {
            logger.log(Level.SEVERE, "Errore durante l'inizializzazione degli utenti demo nel CSV.", e);
        }
    }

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

    private String[] convertiInRiga(Utente utente) {
        String partitaIva = "";
        if (utente instanceof GestoreStruttura gestore) {
            partitaIva = gestore.getPartitaIva();
        }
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

    // trova la riga corrispondente a un utente e la mappa in un oggetto Utente (Proprietario o GestoreStruttura)
    private Utente mappaRigaInUtente(String[] riga) throws DAOException {
        try {
            TipoUtente tipo = TipoUtente.valueOf(riga[COL_TIPO]);
            Indirizzo indirizzo = new Indirizzo(riga[COL_VIA], riga[COL_CITTA]);

            if (tipo == TipoUtente.PROPRIETARIO_ANIMALE) {
                return new Proprietario(
                        riga[COL_NOME],
                        riga[COL_COGNOME],
                        indirizzo,
                        riga[COL_TELEFONO],
                        riga[COL_EMAIL],
                        riga[COL_PASSWORD]
                );
            } else {
                return new GestoreStruttura(
                        riga[COL_NOME],
                        riga[COL_COGNOME],
                        indirizzo,
                        riga[COL_TELEFONO],
                        riga[COL_EMAIL],
                        riga[COL_PASSWORD],
                        riga[COL_PARTITA_IVA]
                );
            }
        } catch (IllegalArgumentException e) {
            throw new DAOException("Dati utente corrotti nel file CSV per l'email: " + riga[COL_EMAIL], e);
        }
    }
}
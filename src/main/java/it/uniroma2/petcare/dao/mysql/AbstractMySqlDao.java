package it.uniroma2.petcare.dao.mysql;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Classe base astratta per le implementazioni MySQL dei DAO.
 *
 * Fornisce le funzionalità comuni a tutti i DAO MySQL: logging centralizzato
 * e metodi di supporto per la gestione sicura delle transazioni.
 */
public abstract class AbstractMySqlDao {

    protected final Logger logger;

    protected AbstractMySqlDao() {
        this.logger = Logger.getLogger(this.getClass().getName());
    }

    /**
     * Esegue il rollback di una transazione in modo sicuro.
     *
     * @param connessione la connessione su cui eseguire il rollback
     */
    protected void annullaTransazione(Connection connessione) {
        if (connessione != null) {
            try {
                connessione.rollback();
                logger.info("Rollback della transazione eseguito con successo.");
            } catch (SQLException ex) {
                logger.log(Level.SEVERE, "Errore durante il rollback della transazione.", ex);
            }
        }
    }

    /**
     * Ripristina l'auto-commit a true in modo sicuro.
     *
     * @param connessione la connessione da ripristinare
     */
    protected void ripristinaAutoCommit(Connection connessione) {
        if (connessione != null) {
            try {
                connessione.setAutoCommit(true);
            } catch (SQLException ex) {
                logger.log(Level.SEVERE, "Errore durante il ripristino dell'auto-commit.", ex);
            }
        }
    }
}
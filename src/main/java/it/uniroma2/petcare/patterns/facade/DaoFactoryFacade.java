package it.uniroma2.petcare.patterns.facade;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.enums.PersistenceType;
import it.uniroma2.petcare.patterns.factory.CsvDaoFactory;
import it.uniroma2.petcare.patterns.factory.DaoAbstractFactory;
import it.uniroma2.petcare.patterns.factory.MemoryDaoFactory;
import it.uniroma2.petcare.patterns.factory.MySqlDaoFactory;

/**
 * Punto di accesso unico al layer di persistenza.
 *
 * Combina tre design pattern GoF:
 * - Singleton: garantisce un'unica istanza condivisa in tutta l'applicazione.
 * - Facade: nasconde la creazione e la gestione delle factory dietro semplici metodi get*Dao().
 * - Abstract Factory: delega a activeFactory la creazione coerente dei DAO per la modalità scelta.
 */
@SuppressWarnings("java:S6548")
public class DaoFactoryFacade {

    // Unica istanza Singleton della Facade
    private static DaoFactoryFacade instance;

    // Modalità di persistenza attualmente attiva e relativa factory concreta
    private PersistenceType persistenceType;
    private DaoAbstractFactory activeFactory;

    // Riferimenti ai DAO già istanziati (creazione pigra / lazy initialization)
    private UtenteDAO utenteDao;
    private AnimaleDAO animaleDao;
    private StrutturaDAO strutturaDao;
    private NotificaDAO notificaDao;
    private PrenotazioneDAO prenotazioneDao;

    /**
     * Costruttore privato (Singleton): imposta MEMORY come modalità predefinita sicura,
     * modificabile all'avvio dell'applicazione tramite setPersistenceType(...).
     */
    private DaoFactoryFacade() {
        inizializzaFactory(PersistenceType.MEMORY);
    }

    /**
     * Restituisce l'unica istanza di DaoFactoryFacade, creandola al primo utilizzo.
     */
    public static synchronized DaoFactoryFacade getInstance() {
        if (instance == null) {
            instance = new DaoFactoryFacade();
        }
        return instance;
    }

    /**
     * Cambia la modalità di persistenza attiva (MYSQL, CSV o MEMORY),
     * aggiorna la factory concreta e azzera i DAO precedentemente creati.
     */
    public synchronized void setPersistenceType(PersistenceType type) {
        if (type == null) {
            throw new IllegalArgumentException("Il tipo di persistenza non può essere null.");
        }
        inizializzaFactory(type);
    }

    /**
     * Restituisce la modalità di persistenza attualmente configurata.
     */
    public synchronized PersistenceType getPersistenceType() {
        return persistenceType;
    }

    // ========== METODI FACADE PER ACCEDERE AI DAO ==========

    /**
     * Restituisce il DAO degli utenti della modalità attiva, creandolo solo la prima volta.
     */
    public synchronized UtenteDAO getUtenteDao() {
        if (utenteDao == null) {
            utenteDao = activeFactory.getUtenteDao();
        }
        return utenteDao;
    }

    /**
     * Restituisce il DAO degli animali della modalità attiva, creandolo solo la prima volta.
     */
    public synchronized AnimaleDAO getAnimaleDao() {
        if (animaleDao == null) {
            animaleDao = activeFactory.getAnimaleDao();
        }
        return animaleDao;
    }

    /**
     * Restituisce il DAO delle strutture della modalità attiva, creandolo solo la prima volta.
     */
    public synchronized StrutturaDAO getStrutturaDao() {
        if (strutturaDao == null) {
            strutturaDao = activeFactory.getStrutturaDao();
        }
        return strutturaDao;
    }

    /**
     * Restituisce il DAO delle notifiche della modalità attiva, creandolo solo la prima volta.
     */
    public synchronized NotificaDAO getNotificaDao() {
        if (notificaDao == null) {
            notificaDao = activeFactory.getNotificaDao();
        }
        return notificaDao;
    }

    /**
     * Restituisce il DAO delle prenotazioni della modalità attiva, creandolo solo la prima volta.
     */
    public synchronized PrenotazioneDAO getPrenotazioneDao() {
        if (prenotazioneDao == null) {
            prenotazioneDao = activeFactory.getPrenotazioneDao();
        }
        return prenotazioneDao;
    }

    // ========== METODI PRIVATI DI SUPPORTO ==========

    /**
     * Istanzia la factory concreta corrispondente al tipo scelto e svuota i DAO in cache.
     * Usato sia dal costruttore sia da setPersistenceType per evitare chiamate a metodi
     * sovrascrivibili dentro il costruttore (regola SonarQube java:S1699).
     */
    private void inizializzaFactory(PersistenceType type) {
        this.persistenceType = type;

        switch (type) {
            case MYSQL:
                this.activeFactory = new MySqlDaoFactory();
                break;
            case CSV:
                this.activeFactory = new CsvDaoFactory();
                break;
            case MEMORY:
                this.activeFactory = new MemoryDaoFactory();
                break;
            default:
                throw new IllegalArgumentException("Tipo di persistenza non supportato: " + type);
        }

        svuotaCacheDao();
    }

    /**
     * Azzera tutti i riferimenti ai DAO così che alla chiamata successiva vengano
     * ricreati dalla nuova factory concreta.
     */
    private void svuotaCacheDao() {
        this.utenteDao = null;
        this.animaleDao = null;
        this.strutturaDao = null;
        this.notificaDao = null;
        this.prenotazioneDao = null;
    }
}
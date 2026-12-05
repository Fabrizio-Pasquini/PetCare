package it.uniroma2.petcare.dao;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Factory per la connessione al database che utilizza il pattern Singleton (GoF).
 *
 * Mantiene una singola connessione al database per l'applicazione. Carica la
 * configurazione dal file db.properties e fornisce la riconnessione automatica
 * se necessario. Adatta ad applicazioni single-threaded.
 */
public class ConnectionFactory {

    private static final Logger LOGGER = Logger.getLogger(ConnectionFactory.class.getName());
    private static final String CONFIG_FILE = "db.properties";
    private static final int VALIDATION_TIMEOUT_SECONDS = 2;

    private static Connection connection;
    private static String connectionUrl;
    private static String user;
    private static String pass;

    private ConnectionFactory() {
        // Costruttore privato per impedire l'istanziazione diretta
    }

    /**
     * Carica la configurazione dal file db.properties.
     */
    private static void caricaConfigurazione() throws SQLException {
        try (InputStream input = ConnectionFactory.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new SQLException("File di configurazione non trovato nel classpath: " + CONFIG_FILE);
            }
            Properties properties = new Properties();
            properties.load(input);
            connectionUrl = properties.getProperty("db.url");
            user = properties.getProperty("db.user");
            pass = properties.getProperty("db.password");
            LOGGER.info("Configurazione del database caricata con successo.");
        } catch (IOException e) {
            throw new SQLException("Errore durante la lettura di " + CONFIG_FILE, e);
        }
    }

    /**
     * Inizializza la connessione al database.
     */
    private static void inizializzaConnessione() throws SQLException {
        if (connectionUrl == null || connectionUrl.isBlank()) {
            caricaConfigurazione();
        }
        if (connectionUrl == null || connectionUrl.isBlank() || user == null || user.isBlank()) {
            throw new SQLException("Configurazione incompleta nel file " + CONFIG_FILE);
        }
        connection = DriverManager.getConnection(connectionUrl, user, pass);
        LOGGER.info("Connessione al database stabilita con successo.");
    }

    /**
     * Restituisce la connessione al database, riconnettendosi se necessario.
     * Restituisce un proxy che ignora close() per proteggere il singleton.
     *
     * @return la connessione attiva al database (proxy non chiudibile)
     * @throws SQLException se la connessione fallisce
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            LOGGER.info("Connessione chiusa o assente, riconnessione in corso...");
            inizializzaConnessione();
        }
        return creaProxyNonChiudibile(connection);
    }

    /**
     * Crea un proxy che delega tutti i metodi alla connessione reale
     * ma ignora le chiamate a close(), proteggendo il ciclo di vita del singleton.
     */
    private static Connection creaProxyNonChiudibile(Connection realConnection) {
        return (Connection) Proxy.newProxyInstance(
                ConnectionFactory.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        return null;
                    }
                    try {
                        return method.invoke(realConnection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    /**
     * Verifica se la connessione al database è valida.
     *
     * @return true se la connessione è valida
     */
    public static synchronized boolean testConnection() {
        try (Connection conn = getConnection()) {
            return !conn.isClosed() && conn.isValid(VALIDATION_TIMEOUT_SECONDS);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Test di connessione al database fallito.", e);
            return false;
        }
    }

    /**
     * Chiude la connessione al database.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    LOGGER.info("Connessione al database chiusa con successo.");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Errore durante la chiusura della connessione al database.", e);
            } finally {
                connection = null;
            }
        }
    }
}
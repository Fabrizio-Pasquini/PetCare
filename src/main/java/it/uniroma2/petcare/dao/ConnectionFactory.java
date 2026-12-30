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

// Factory Singleton per la connessione al database MySQL.
// Carica i parametri da db.properties, verifica che la connessione sia ancora attiva e la riconnette se cade.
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

    // Legge URL, utente e password dal file db.properties nel classpath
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

    // Apre una nuova connessione fisica verso MySQL caricando prima la configurazione se serve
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

    // Restituisce un proxy della connessione attiva, riconnettendosi se e' chiusa o scaduta per inattivita'
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(VALIDATION_TIMEOUT_SECONDS)) {
            chiudiConnessione();
            LOGGER.info("Connessione chiusa, assente o scaduta: riconnessione in corso...");
            inizializzaConnessione();
        }
        return creaProxyNonChiudibile(connection);
    }

    // Crea un proxy che ignora close() nei try-with-resources per proteggere la connessione Singleton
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

    // Verifica se MySQL e' raggiungibile; in caso negativo chiude eventuali risorse aperte evitando leak
    public static synchronized boolean testConnessione() {
        try (Connection conn = getConnection()) {
            boolean valida = !conn.isClosed() && conn.isValid(VALIDATION_TIMEOUT_SECONDS);
            if (!valida) {
                chiudiConnessione();
            }
            return valida;
        } catch (SQLException e) {
            chiudiConnessione();
            LOGGER.log(Level.WARNING, "Test di connessione al database fallito.", e);
            return false;
        }
    }

    // Chiude la connessione fisica al database e azzera il riferimento Singleton
    public static synchronized void chiudiConnessione() {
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

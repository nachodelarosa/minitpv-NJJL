package org.iesvdm.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase para manejar la conexión a la base de datos MySQL
 */
public class DatabaseConnection {
    
    private static final String PROPERTIES_FILE = "database.properties";
    private static DatabaseConnection instance;
    private Connection connection;
    private Properties properties;
    
    /**
     * Constructor privado para implementar patrón Singleton
     */
    private DatabaseConnection() {
        loadProperties();
    }
    
    /**
     * Obtiene la única instancia de DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Carga las propiedades de configuración desde el archivo
     */
    private void loadProperties() {
        properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IOException("No se encontró el archivo " + PROPERTIES_FILE);
            }
            properties.load(input);
            String driver = properties.getProperty("db.driver");
            Class.forName(driver);
            System.out.println("Driver JDBC cargado correctamente: " + driver);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error al cargar las propiedades: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Obtiene una conexión a la base de datos
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = createConnection();
        }
        return connection;
    }
    
    /**
     * Crea una nueva conexión a la base de datos
     */
    private Connection createConnection() throws SQLException {
        String host = properties.getProperty("db.host", "localhost");
        String port = properties.getProperty("db.port", "3306");
        String database = properties.getProperty("db.name", "minitpv");
        String user = properties.getProperty("db.user", "root");
        String password = properties.getProperty("db.password", "root");
        String timezone = properties.getProperty("db.timezone", "UTC");
        
        String url = String.format("jdbc:mysql://%s:%s/%s",
                host, port, database);
        
        System.out.println("Intentando conectar a: " + url);
        Connection conn = DriverManager.getConnection(url, user, password);
        System.out.println("Conexión establecida correctamente");
        return conn;
    }
    
    /**
     * Cierra la conexión a la base de datos
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Conexión cerrada");
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
    
    /**
     * Verifica si hay una conexión activa
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}

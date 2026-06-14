package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DBConnection {
    private static String dbHost;
    private static String dbPort;
    private static String dbName;
    private static String dbUser;
    private static String dbPassword;

    private static Connection connection = null;

    static {
        // Load properties
        Properties props = new Properties();
        String propertiesPath = "resources/db.properties";
        if (!Files.exists(Paths.get(propertiesPath))) {
            propertiesPath = "SportsGroundBookingSystem/resources/db.properties";
        }

        try (InputStream input = Files.newInputStream(Paths.get(propertiesPath))) {
            props.load(input);
            dbHost = props.getProperty("db.host", "localhost");
            dbPort = props.getProperty("db.port", "3306");
            dbName = props.getProperty("db.name", "sports_ground_booking");
            dbUser = props.getProperty("db.user", "root");
            dbPassword = props.getProperty("db.password", "");
        } catch (IOException e) {
            System.err.println("Warning: Could not read db.properties. Using default settings.");
            dbHost = "localhost";
            dbPort = "3306";
            dbName = "sports_ground_booking";
            dbUser = "root";
            dbPassword = "";
        }

        // Load MySQL JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: MySQL JDBC driver not found: " + e.getMessage());
        }
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            // First step: connect to MySQL server without specific database to create it if it doesn't exist.
            String serverUrl = "jdbc:mysql://" + dbHost + ":" + dbPort + "/?useSSL=false&allowPublicKeyRetrieval=true";
            try (Connection conn = DriverManager.getConnection(serverUrl, dbUser, dbPassword);
                 Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE DATABASE IF NOT EXISTS " + dbName);
            } catch (SQLException e) {
                System.err.println("Warning: Could not check/create database: " + e.getMessage());
            }

            // Connect to the actual database
            String dbUrl = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            initializeDatabase(connection);
        }
        return connection;
    }

    private static void initializeDatabase(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            String schema = "";
            String sqlPath = "resources/database.sql";
            if (!Files.exists(Paths.get(sqlPath))) {
                sqlPath = "SportsGroundBookingSystem/resources/database.sql";
            }

            try {
                if (Files.exists(Paths.get(sqlPath))) {
                    schema = new String(Files.readAllBytes(Paths.get(sqlPath)));
                } else {
                    schema = getFallbackSchema();
                }
            } catch (IOException e) {
                schema = getFallbackSchema();
            }

            // Split and execute SQL statements. Note that MySQL scripts may have USE statements.
            String[] queries = schema.split(";");
            for (String query : queries) {
                String cleanQuery = query.trim();
                if (!cleanQuery.isEmpty()) {
                    stmt.execute(cleanQuery);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error initializing MySQL database schema: " + e.getMessage());
        }
    }

    private static String getFallbackSchema() {
        return "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "role ENUM('CUSTOMER', 'ADMIN') NOT NULL" +
                ") ENGINE=InnoDB;" +
                "CREATE TABLE IF NOT EXISTS grounds (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "type VARCHAR(50) NOT NULL," +
                "price_per_hour DECIMAL(10, 2) NOT NULL," +
                "location VARCHAR(150) NOT NULL," +
                "is_available TINYINT(1) DEFAULT 1" +
                ") ENGINE=InnoDB;" +
                "CREATE TABLE IF NOT EXISTS bookings (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "user_id INT NOT NULL," +
                "ground_id INT NOT NULL," +
                "booking_date DATE NOT NULL," +
                "start_time TIME NOT NULL," +
                "end_time TIME NOT NULL," +
                "total_amount DECIMAL(10, 2) NOT NULL," +
                "status ENUM('PENDING', 'CONFIRMED', 'CANCELLED') NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY (ground_id) REFERENCES grounds(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB;" +
                "CREATE TABLE IF NOT EXISTS payments (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "booking_id INT NOT NULL," +
                "amount DECIMAL(10, 2) NOT NULL," +
                "payment_date DATETIME NOT NULL," +
                "payment_method VARCHAR(50) NOT NULL," +
                "status ENUM('SUCCESS', 'FAILED') NOT NULL," +
                "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE" +
                ") ENGINE=InnoDB;";
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing MySQL connection: " + e.getMessage());
            }
        }
    }
}

package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.File;

public class DataBaseConnection {

    // Cale relativă la directorul de lucru al proiectului
    private static final String DB_PATH = System.getProperty("user.dir") + File.separator + "game_data.db";
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    private Connection connection;

    public DataBaseConnection() {
        connect();
    }

    private void connect() {
        try {
            Class.forName("org.sqlite.JDBC");

            // Asigură-te că folderul părinte există (util dacă pui DB_PATH într-un subfolder)
            File dbFile = new File(DB_PATH);
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            connection = DriverManager.getConnection(URL);

            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA journal_mode=DELETE;");
                st.execute("PRAGMA synchronous=NORMAL;");
                st.execute("PRAGMA busy_timeout=3000;");
            }

            System.out.println("[DB] Conexiune stabilita: " + DB_PATH + " (Mod: DELETE)");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] Driver SQLite JDBC nu a fost gasit: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB] Eroare la conectare: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            System.err.println("[DB] Eroare la verificarea conexiunii: " + e.getMessage());
        }
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Conexiune inchisa.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Eroare la inchiderea conexiunii: " + e.getMessage());
        }
    }
}
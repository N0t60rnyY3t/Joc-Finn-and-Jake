package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DataBaseManager {

    private static DataBaseManager instance;
    private final DataBaseConnection dbConnection;

    private DataBaseManager() {
        dbConnection = new DataBaseConnection();
        initializeTables();
    }

    public static synchronized DataBaseManager getInstance() {
        if (instance == null) {
            instance = new DataBaseManager();
        }
        return instance;
    }

    private void initializeTables() {
        String createGameSave = """
                CREATE TABLE IF NOT EXISTS game_save (
                    id                INTEGER PRIMARY KEY AUTOINCREMENT,
                    slot              INTEGER NOT NULL UNIQUE,
                    level             TEXT    NOT NULL,
                    finn_x            REAL    NOT NULL DEFAULT 0,
                    finn_y            REAL    NOT NULL DEFAULT 0,
                    finn_health       INTEGER NOT NULL DEFAULT 100,
                    jake_x            REAL    NOT NULL DEFAULT 0,
                    jake_y            REAL    NOT NULL DEFAULT 0,
                    jake_health       INTEGER NOT NULL DEFAULT 100,
                    score             INTEGER NOT NULL DEFAULT 0,
                    wave_index        INTEGER NOT NULL DEFAULT 0,
                    enemy_health_json TEXT    NOT NULL DEFAULT '[]',
                    rune_state_json   TEXT    NOT NULL DEFAULT '[]',
                    save_date         TEXT    NOT NULL DEFAULT (datetime('now'))
                );
                """;

        String createScores = """
                CREATE TABLE IF NOT EXISTS scores (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_name TEXT    NOT NULL,
                    score       INTEGER NOT NULL,
                    level       TEXT    NOT NULL,
                    date        TEXT    NOT NULL DEFAULT (datetime('now'))
                );
                """;

        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(createGameSave);
            stmt.execute(createScores);
            System.out.println("[DB] Tabele initializate cu succes.");
        } catch (SQLException e) {
            System.err.println("[DB] Eroare la initializarea tabelelor: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return dbConnection.getConnection();
    }

    //just in case - nu mai tin minte de ce am scris metoda asta
    public synchronized void shutdown() {
        dbConnection.closeConnection();
        instance = null;
        System.out.println("[DB] DatabaseManager oprit.");
    }
}
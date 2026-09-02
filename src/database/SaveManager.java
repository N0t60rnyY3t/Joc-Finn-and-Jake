package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class SaveManager {

    private static final int MAX_SLOTS = 3;
    private final DataBaseManager dbManager;

    public SaveManager() {
        this.dbManager = DataBaseManager.getInstance();
    }

    public int getNextFreeSlot() {
        for (int i = 1; i <= MAX_SLOTS; i++) {
            if (!slotExists(i)) return i;
        }
        return -1;
    }

    public boolean saveGame(SaveData data) {
        if (main.Game.hardcoreMode) {
            System.out.println("[SaveManager] Salvarea dezactivată în Hardcore Mode!");
            return false;
        }
        if (data.getSlot() < 1 || data.getSlot() > MAX_SLOTS) {
            System.err.println("[SaveManager] Slot invalid: " + data.getSlot());
            return false;
        }

        String sql = """
            INSERT OR REPLACE INTO game_save
                (slot, level,
                 finn_x, finn_y, finn_health,
                 jake_x, jake_y, jake_health,
                 score, wave_index,
                 enemy_health_json, rune_state_json,
                 save_date)
            VALUES
                (?, ?,
                 ?, ?, ?,
                 ?, ?, ?,
                 ?, ?,
                 ?, ?,
                 datetime('now'))
            """;

        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setInt   (1,  data.getSlot());
            ps.setString(2,  data.getLevel());
            ps.setDouble(3,  data.getFinnX());
            ps.setDouble(4,  data.getFinnY());
            ps.setInt   (5,  data.getFinnHealth());
            ps.setDouble(6,  data.getJakeX());
            ps.setDouble(7,  data.getJakeY());
            ps.setInt   (8,  data.getJakeHealth());
            ps.setInt   (9,  data.getScore());
            ps.setInt   (10, data.getWaveIndex());
            ps.setString(11, data.getEnemyHealthJson());
            ps.setString(12, data.getRuneStateJson());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("[SaveManager] SUCCES: slot=" + data.getSlot()
                        + " level=" + data.getLevel()
                        + " wave=" + data.getWaveIndex()
                        + " enemies=" + data.getEnemyHealthJson()
                        + " runes=" + data.getRuneStateJson());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la saveGame(): " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public SaveData loadGame(int slot) {
        if (main.Game.hardcoreMode) {
            System.out.println("[SaveManager] Încărcarea dezactivată în Hardcore Mode!");
            return null;
        }
        if (slot < 1 || slot > MAX_SLOTS) {
            System.err.println("[SaveManager] Slot invalid: " + slot);
            return null;
        }

        String sql = "SELECT * FROM game_save WHERE slot = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, slot);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                SaveData data = extractSaveData(rs);
                System.out.println("[SaveManager] Incarcat: " + data);
                return data;
            } else {
                System.out.println("[SaveManager] Slotul " + slot + " este gol.");
            }
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la loadGame(): " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private SaveData extractSaveData(ResultSet rs) throws SQLException {
        SaveData data = new SaveData();
        data.setSlot    (rs.getInt   ("slot"));
        data.setLevel   (rs.getString("level"));
        data.setFinnX   (rs.getDouble("finn_x"));
        data.setFinnY   (rs.getDouble("finn_y"));
        data.setFinnHealth(rs.getInt ("finn_health"));
        data.setScore   (rs.getInt   ("score"));
        data.setSaveDate(rs.getString("save_date"));

        data.setJakeX          (safeDouble (rs, "jake_x",            0));
        data.setJakeY          (safeDouble (rs, "jake_y",            0));
        data.setJakeHealth     (safeInt    (rs, "jake_health",        0));
        data.setWaveIndex      (safeInt    (rs, "wave_index",         0));
        data.setEnemyHealthJson(safeString (rs, "enemy_health_json", "[]"));
        data.setRuneStateJson  (safeString (rs, "rune_state_json",   "[]"));
        return data;
    }

    private double safeDouble(ResultSet rs, String col, double def) {
        try { return rs.getDouble(col); } catch (SQLException e) { return def; }
    }
    private int safeInt(ResultSet rs, String col, int def) {
        try { return rs.getInt(col); } catch (SQLException e) { return def; }
    }
    private String safeString(ResultSet rs, String col, String def) {
        try {
            String v = rs.getString(col);
            return v != null ? v : def;
        } catch (SQLException e) { return def; }
    }

    public void saveProgress(int level) {
        // Progresul unei rulari Hardcore nu trebuie sa modifice progresul normal.
        if (main.Game.hardcoreMode) {
            System.out.println("[SaveManager] Progresul persistent este dezactivat in Hardcore Mode!");
            return;
        }
        try (PrintWriter out = new PrintWriter("unlocked_level.txt")) {
            out.println(level);
            System.out.println("[SaveManager] Progres global salvat: nivel deblocat = " + level);
        } catch (Exception e) {
            System.out.println("Eroare la salvarea progresului global: " + e.getMessage());
        }
    }

    public int loadProgress() {
        File file = new File("unlocked_level.txt");
        if (!file.exists()) return 1;
        try (Scanner sc = new Scanner(file)) {
            if (sc.hasNextInt()) return sc.nextInt();
        } catch (Exception e) {
            System.out.println("Eroare la incarcarea progresului global: " + e.getMessage());
        }
        return 1;
    }

    public List<SaveData> loadAllSaves() {
        List<SaveData> saves = new ArrayList<>();
        String sql = "SELECT * FROM game_save ORDER BY slot ASC";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) saves.add(extractSaveData(rs));
            System.out.println("[SaveManager] " + saves.size() + " save(uri) gasite.");
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la loadAllSaves(): " + e.getMessage());
        }
        return saves;
    }

    public boolean deleteSave(int slot) {
        String sql = "DELETE FROM game_save WHERE slot = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, slot);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la deleteSave(): " + e.getMessage());
        }
        return false;
    }

    public boolean addScore(String playerName, int score, String level) {
        String sql = "INSERT INTO scores (player_name, score, level, date) VALUES (?, ?, ?, datetime('now'))";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, playerName);
            ps.setInt   (2, score);
            ps.setString(3, level);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la addScore(): " + e.getMessage());
        }
        return false;
    }

    public List<String[]> getTopScores(int limit) {
        List<String[]> top = new ArrayList<>();
        String sql = "SELECT player_name, score, level, date FROM scores ORDER BY score DESC LIMIT ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                top.add(new String[]{
                        rs.getString("player_name"),
                        String.valueOf(rs.getInt("score")),
                        rs.getString("level"),
                        rs.getString("date")
                });
            }
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la getTopScores(): " + e.getMessage());
        }
        return top;
    }

    public boolean slotExists(int slot) {
        String sql = "SELECT COUNT(*) FROM game_save WHERE slot = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, slot);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[SaveManager] Eroare la slotExists(): " + e.getMessage());
        }
        return false;
    }
}

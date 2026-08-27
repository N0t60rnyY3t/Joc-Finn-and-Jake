package database;

public class SaveData {

    private int slot;
    private String level;
    private double finnX;
    private double finnY;
    private int finnHealth;
    private int score;
    private String saveDate;

    private double jakeX = 0;
    private double jakeY = 0;
    private int jakeHealth = 0;

    private String enemyHealthJson = "[]";
    private int waveIndex = 0;
    private String runeStateJson = "[]";

    public SaveData() {
    }

    public SaveData(int slot, String level, double finnX, double finnY,
                    int finnHealth, int score) {
        this.slot = slot;
        this.level = level;
        this.finnX = finnX;
        this.finnY = finnY;
        this.finnHealth = finnHealth;
        this.score = score;
    }

    public SaveData(int slot, String level,
                    double finnX, double finnY, int finnHealth,
                    double jakeX, double jakeY, int jakeHealth,
                    int score, int waveIndex,
                    String enemyHealthJson, String runeStateJson) {
        this.slot = slot;
        this.level = level;
        this.finnX = finnX;
        this.finnY = finnY;
        this.finnHealth = finnHealth;
        this.jakeX = jakeX;
        this.jakeY = jakeY;
        this.jakeHealth = jakeHealth;
        this.score = score;
        this.waveIndex = waveIndex;
        this.enemyHealthJson = enemyHealthJson != null ? enemyHealthJson : "[]";
        this.runeStateJson = runeStateJson != null ? runeStateJson : "[]";
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    // --- Finn Getters / Setters ---
    public double getFinnX() {
        return finnX;
    }

    public void setFinnX(double finnX) {
        this.finnX = finnX;
    }

    public double getFinnY() {
        return finnY;
    }

    public void setFinnY(double finnY) {
        this.finnY = finnY;
    }

    public int getFinnHealth() {
        return finnHealth;
    }

    public void setFinnHealth(int finnHealth) {
        this.finnHealth = finnHealth;
    }

    // --- Алиасы для обратной совместимости ---
    @Deprecated public double getPlayerX() { return getFinnX(); }
    @Deprecated public void setPlayerX(double x) { setFinnX(x); }
    @Deprecated public double getPlayerY() { return getFinnY(); }
    @Deprecated public void setPlayerY(double y) { setFinnY(y); }
    @Deprecated public int getHealth() { return getFinnHealth(); }
    @Deprecated public void setHealth(int hp) { setFinnHealth(hp); }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getSaveDate() {
        return saveDate;
    }

    public void setSaveDate(String saveDate) {
        this.saveDate = saveDate;
    }

    public double getJakeX() {
        return jakeX;
    }

    public void setJakeX(double jakeX) {
        this.jakeX = jakeX;
    }

    public double getJakeY() {
        return jakeY;
    }

    public void setJakeY(double jakeY) {
        this.jakeY = jakeY;
    }

    public int getJakeHealth() {
        return jakeHealth;
    }

    public void setJakeHealth(int jakeHealth) {
        this.jakeHealth = jakeHealth;
    }

    public String getEnemyHealthJson() {
        return enemyHealthJson;
    }

    public void setEnemyHealthJson(String j) {
        this.enemyHealthJson = j != null ? j : "[]";
    }

    public int getWaveIndex() {
        return waveIndex;
    }

    public void setWaveIndex(int waveIndex) {
        this.waveIndex = waveIndex;
    }

    public String getRuneStateJson() {
        return runeStateJson;
    }

    public void setRuneStateJson(String j) {
        this.runeStateJson = j != null ? j : "[]";
    }

    public static String toJsonIntArray(int[] values) {
        if (values == null || values.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            sb.append(values[i]);
            if (i < values.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    public static int[] fromJsonIntArray(String json) {
        if (json == null || json.isBlank() || json.equals("[]")) return new int[0];
        String inner = json.trim().replaceAll("[\\[\\] ]", "");
        if (inner.isEmpty()) return new int[0];
        String[] parts = inner.split(",");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                result[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException ignored) {
                result[i] = 0;
            }
        }
        return result;
    }

    public static String toJsonBoolArray(boolean[] values) {
        if (values == null || values.length == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            sb.append(values[i]);
            if (i < values.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    public static boolean[] fromJsonBoolArray(String json) {
        if (json == null || json.isBlank() || json.equals("[]")) return new boolean[0];
        String inner = json.trim().replaceAll("[\\[\\] ]", "");
        if (inner.isEmpty()) return new boolean[0];
        String[] parts = inner.split(",");
        boolean[] result = new boolean[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = "true".equalsIgnoreCase(parts[i].trim());
        }
        return result;
    }

    @Override
    public String toString() {
        return String.format(
                "SaveData{slot=%d, level='%s', finn=(%.0f,%.0f,hp=%d), jake=(%.0f,%.0f,hp=%d), " +
                        "coins=%d, wave=%d, enemies=%s, runes=%s, date='%s'}",
                slot, level, finnX, finnY, finnHealth,
                jakeX, jakeY, jakeHealth,
                score, waveIndex, enemyHealthJson, runeStateJson, saveDate
        );
    }
}
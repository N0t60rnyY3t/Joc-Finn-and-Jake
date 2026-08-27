package exception;

/**
 * Aruncată când un nivel nu poate fi încărcat:
 * - fișierul nivelului nu există
 * - datele nivelului sunt corupte / invalide
 */
public class LevelLoadException extends Exception {

    private final String levelName;

    public LevelLoadException(String levelName) {
        super("Nivelul '" + levelName + "' nu a putut fi încărcat!");
        this.levelName = levelName;
    }

    public LevelLoadException(String levelName, String reason) {
        super("Nivelul '" + levelName + "' nu a putut fi încărcat: " + reason);
        this.levelName = levelName;
    }

    public LevelLoadException(String levelName, Throwable cause) {
        super("Nivelul '" + levelName + "' nu a putut fi încărcat!", cause);
        this.levelName = levelName;
    }

    public String getLevelName() {
        return levelName;
    }
}
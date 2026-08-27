package exception;

/**
 * Aruncată când un jucător moare:
 * - cădere în lavă
 * - lovit de monstru fără să aibă iteme
 * - cădere infinită (out of bounds)
 */
public class DeathException extends Exception {

    public enum Cause {
        LAVA,
        MONSTER,
        FALL,
        DARKNESS
    }

    private final Cause cause;

    public DeathException(String message, Cause cause) {
        super(message);
        this.cause = cause;
    }

    public DeathException(String message) {
        this(message, Cause.MONSTER);
    }

    public Cause getCause2() {
        return cause;
    }
}
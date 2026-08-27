package player;

import main.AudioManager;

public class Health {

    public static final int MAX_HEARTS = 3;

    private int currentHealth;
    private final int maxHealth;

    private int damageCooldown = 0;
    private static final int DAMAGE_COOLDOWN_TICKS = 60;

    public Health() {
        this.maxHealth     = MAX_HEARTS;
        this.currentHealth = MAX_HEARTS;
    }

    public Health(int startingHealth) {
        this.maxHealth     = MAX_HEARTS;
        this.currentHealth = Math.min(Math.max(startingHealth, 0), MAX_HEARTS);
    }

    public boolean takeDamage(int amount) {
        if (damageCooldown > 0 || currentHealth <= 0) return false;

        currentHealth -= amount;
        if (currentHealth < 0) currentHealth = 0;

        playHitSound();

        damageCooldown = DAMAGE_COOLDOWN_TICKS;

        return currentHealth <= 0;
    }

    public void heal(int amount) {
        currentHealth = Math.min(currentHealth + amount, maxHealth);
    }

    public boolean isAlive() {
        return currentHealth > 0;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void update() {
        if (damageCooldown > 0) damageCooldown--;
    }

    public void reset() {
        currentHealth  = maxHealth;
        damageCooldown = 0;
    }

    public boolean isInvincible() {
        return damageCooldown > 0;
    }

    private void playHitSound() {
        try {
            AudioManager am = AudioManager.getInstance();
            if (am != null) {
                am.playSFX("hit");
            }
        } catch (Exception e) {
            System.out.println("[Health] Sunet hit indisponibil: " + e.getMessage());
        }
    }
}
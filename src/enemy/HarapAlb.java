package enemy;

import graphics.Animation;
import graphics.Assets;
import main.Game;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class HarapAlb {

    public static final int WIDTH  = 150;
    public static final int HEIGHT = 150;

    private static final int   PROJ_SIZE    = 12;
    private static final float PROJ_SPEED   = 5f;
    private static final int   SHOOT_DELAY  = 70; // frames intre lansari

    private float x, y;
    private int shootTimer = 0;
    private int health = 20;
    private boolean enraged = false;
    private boolean enrageTriggered = false;

    private Animation idleAnim;
    private final List<Projectile> projectiles = new ArrayList<>();

    public HarapAlb(float x, float y) {
        this.x = x;
        this.y = y;

        idleAnim = new Animation(200);
        idleAnim.setFrames(Assets.harapiddle); // ← Modifică aici!
    }

    public void takeDamage(int amount) {
        health -= amount;
        if (health < 0) health = 0;
        if (!enrageTriggered && health <= getMaxHealth() / 2) {
            enraged = true;
            enrageTriggered = true;
        }
    }

    public boolean isEnraged()  { return enraged; }
    public void clearEnraged()  { enraged = false; }

    public boolean isAlive()        { return health > 0; }
    public int    getHealth()       { return health;      }
    public int    getMaxHealth()    { return 20;          }
    public void   kill()            { health = 0;         }
    public void   setHealth(int hp) { health = Math.max(0, hp); }

    public void update(float targetX, float targetY) {
        idleAnim.update();

        shootTimer++;
        if (shootTimer >= SHOOT_DELAY) {
            shootTimer = 0;

            // origine = centrul lui HarapAlb
            float cx = x + 10;
            float cy = y + 10;

            // directie spre tinta
            float dx = targetX - cx;
            float dy = targetY - cy;
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            if (len > 0) {
                float vx = dx / len * PROJ_SPEED;
                float vy = dy / len * PROJ_SPEED;
                projectiles.add(new Projectile(cx - PROJ_SIZE / 2f, cy - PROJ_SIZE / 2f, vx, vy));
            }
        }

        for (Projectile p : projectiles) p.update();
        projectiles.removeIf(Projectile::isOutOfBounds);
    }

    public void draw(Graphics g) {
        for (Projectile p : projectiles) p.draw(g);

        BufferedImage frame = idleAnim.getCurrentFrame();
        if (frame != null) {
            g.drawImage(frame, Math.round(x), Math.round(y), WIDTH, HEIGHT, null);
        }
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public Rectangle getBounds() { return new Rectangle(Math.round(x), Math.round(y), WIDTH, HEIGHT); }
    public List<Projectile> getProjectiles() { return projectiles; }

    public static class Projectile {
        private float x, y;
        private final float vx, vy;
        private static final int SIZE = 12;

        public Projectile(float x, float y, float vx, float vy) {
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
        }

        public void update() { x += vx; y += vy; }

        public boolean isOutOfBounds() {
            return x < -50 || x > Game.WIDTH + 50 || y < -50 || y > Game.HEIGHT + 50;
        }

        public void draw(Graphics g) {
            g.setColor(new Color(140, 210, 255, 200));
            g.fillOval(Math.round(x), Math.round(y), SIZE, SIZE);
            g.setColor(new Color(200, 240, 255));
            g.drawOval(Math.round(x), Math.round(y), SIZE, SIZE);
        }

        public Rectangle getBounds() {
            return new Rectangle(Math.round(x), Math.round(y), SIZE, SIZE);
        }
    }
}
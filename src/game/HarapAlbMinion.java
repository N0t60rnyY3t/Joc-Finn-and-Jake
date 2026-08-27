package game;

import player.Player;
import graphics.Animation;
import graphics.Assets;
import main.ResourceLoader;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class HarapAlbMinion {
    public static final int WIDTH  = 64;
    public static final int HEIGHT = 64;

    private float x, y;
    private float velY = 0f;
    private boolean onGround = false;
    private static final float GRAVITY       = 0.55f;
    private static final float MAX_FALL_SPEED = 14f;
    private int hp = 3;
    private float speed = 1.8f;
    private boolean active = true;

    private Animation walkAnim, attackAnim, currentAnim;
    private boolean isAttacking  = false;
    private int     attackCooldown = 0;

    private BufferedImage heartIcon;

    private boolean coinDropped = false;
    private List<Coin> coinPool;

    public enum HitBy { NONE, FINN, JAKE }
    private HitBy lastHitBy = HitBy.NONE;

    public HarapAlbMinion(float x, float y) {
        this(x, y, null);
    }

    public HarapAlbMinion(float x, float y, List<Coin> coinPool) {
        this.x        = x;
        this.y        = y;
        this.coinPool = coinPool;

        walkAnim = new Animation(200);
        walkAnim.setFrames(Assets.minionWalk);

        attackAnim = new Animation(150);
        attackAnim.setFrames(Assets.minionAttack);

        currentAnim = walkAnim;
        heartIcon   = ResourceLoader.getHeartTexture();
    }

    public void setCoinPool(List<Coin> pool) {
        this.coinPool = pool;
    }

    // ── 2. Перегруженный главный update (с поддержкой разделения) ──
    public void update(Player finn, Player jake,
                       List<map.PlatformTile> platforms,
                       List<HarapAlbMinion> minions) {
        if (!active) return;

        if (attackCooldown > 0) attackCooldown--;

        float distFinn = Math.abs(finn.getX() - this.x);
        float distJake = Math.abs(jake.getX() - this.x);

        float targetX;
        if (finn.isAlive() && jake.isAlive()) {
            targetX = (distFinn < distJake) ? finn.getX() : jake.getX();
        } else if (finn.isAlive()) {
            targetX = finn.getX();
        } else {
            targetX = jake.getX();
        }

        float dist = Math.min(distFinn, distJake);

        // Увеличиваем дистанцию остановки/атаки (было 60, сделаем 65-70)
        if (dist < 65) {
            isAttacking = true;
            currentAnim = attackAnim;
        } else {
            isAttacking = false;
            currentAnim = walkAnim;
            if (this.x < targetX) x += speed;
            else if (this.x > targetX) x -= speed;
        }

        // ── Применяем отталкивание от других мобов ──
        applySeparation(minions);

        // Гравитация и платформы
        velY += GRAVITY;
        if (velY > MAX_FALL_SPEED) velY = MAX_FALL_SPEED;
        y += velY;

        onGround = false;
        if (platforms != null) {
            Rectangle mBounds = getBounds();
            for (map.PlatformTile tile : platforms) {
                if (tile.getHeight() <= 20) continue;
                Rectangle tBounds = tile.getBounds();
                if (!mBounds.intersects(tBounds)) continue;

                int overlapTop    = (mBounds.y + mBounds.height) - tBounds.y;
                int overlapBottom = (tBounds.y + tBounds.height) - mBounds.y;
                int overlapLeft   = (mBounds.x + mBounds.width)  - tBounds.x;
                int overlapRight  = (tBounds.x + tBounds.width)  - mBounds.x;

                boolean fromTop = overlapTop <= overlapBottom
                        && overlapTop <= overlapLeft
                        && overlapTop <= overlapRight;

                if (fromTop && velY >= 0) {
                    y = tBounds.y - HEIGHT + 10;
                    velY = 0f;
                    onGround = true;
                }
            }
        }

        currentAnim.update();

        checkPlayerCollision(finn);
        checkPlayerCollision(jake);
    }

    // Сохраняем старый метод для обратной совместимости
    public void update(Player finn, Player jake, List<map.PlatformTile> platforms) {
        update(finn, jake, platforms, null);
    }

    private void checkPlayerCollision(Player p) {
        if (!p.isAlive() || attackCooldown > 0) return;
        if (getBounds().intersects(p.getBounds())) {
            p.takeDamage(1);
            attackCooldown = 60;
            if (this.x < p.getX()) this.x -= 50;
            else this.x += 50;
        }
    }

    private void applySeparation(List<HarapAlbMinion> minions) {
        if (minions == null) return;

        float separationRadius = 45.0f; // Радиус персонального пространства моба
        float pushForce = 0.6f;          // Сила мягкого отталкивания

        for (HarapAlbMinion other : minions) {
            if (other == this || !other.isActive()) continue;

            float dx = this.x - other.getX();
            // Считаем дистанцию только по оси X (для 2D-платформера)
            float distAbs = Math.abs(dx);

            if (distAbs < separationRadius && distAbs > 0) {
                float overlap = separationRadius - distAbs;
                if (dx > 0) {
                    this.x += overlap * pushForce;
                } else {
                    this.x -= overlap * pushForce;
                }
            }
        }
    }

    public void draw(Graphics g) {
        if (!active) return;

        BufferedImage frame = currentAnim.getCurrentFrame();
        if (frame != null) {
            g.drawImage(frame, (int)x, (int)y, WIDTH, HEIGHT, null);
        } else {
            g.setColor(Color.DARK_GRAY);
            g.fillRect((int)x, (int)y, WIDTH, HEIGHT);
        }

        drawHealth(g);
    }

    private void drawHealth(Graphics g) {
        int iconSize = 14;
        int spacing  = 16;
        int startX   = (int)x + (WIDTH / 2) - (hp * spacing / 2);
        int iconY    = (int)y - 18;

        for (int i = 0; i < hp; i++) {
            if (heartIcon != null) {
                g.drawImage(heartIcon, startX + (i * spacing), iconY, iconSize, iconSize, null);
            } else {
                g.setColor(Color.RED);
                g.fillOval(startX + (i * spacing), iconY, iconSize, iconSize);
            }
        }
    }

    public void takeDamage(int amount) {
        this.hp -= amount;
        if (this.hp <= 0) {
            this.hp     = 0;
            this.active = false;
            dropCoin();
        }
    }

    public void takeDamageFrom(int amount, HitBy hitter) {
        lastHitBy = hitter;
        takeDamage(amount);
    }

    public HitBy getLastHitBy() { return lastHitBy; }

    private void dropCoin() {
        if (coinDropped || coinPool == null) return;
        coinDropped = true;
        coinPool.add(new Coin(x + WIDTH / 2f - Coin.SIZE / 2f, y));
    }

    public float   getX()        { return x; }
    public float   getY()        { return y; }
    public boolean isActive()    { return active; }
    public boolean isAlive()     { return active; }

    // ── Metode adăugate pentru sistemul de save/load ──
    public int  getHealth()       { return hp; }
    public void setHealth(int hp) { this.hp = Math.max(0, hp); if (this.hp == 0) { this.active = false; dropCoin(); } }
    public void kill()            { setHealth(0); }

    public Rectangle getBounds() {
        return new Rectangle((int)x + 10, (int)y + 10, WIDTH - 20, HEIGHT - 10);
    }
}
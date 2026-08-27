package enemy;

import game.Finn;
import game.Jake;
import graphics.Assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Lich {

    // pozitie fixa (dreapta hartii) - ajusteaza dupa CSV
    private float x, y;
    private static final int WIDTH  = 200;
    private static final int HEIGHT = 200;

    private int hitsFromJake = 0;
    private int hitsFromFinn = 0;
    private static final int MAX_JAKE_HITS = 10;
    private static final int MAX_FINN_HITS = 5;

    private boolean alive = true;

    // proiectile
    private final List<LichProjectile> projectiles = new ArrayList<>();
    private final Random rng = new Random();

    // cooldown intre salve: 90 ticks = 1.5s la 60fps
    private static final int SHOOT_COOLDOWN = 45;
    // cate proiectile pe salva
    private static final int PROJECTILES_PER_VOLLEY = 0;

    private int shootTimer = 0;

    // delay de 2 secunde de la spawn inainte sa inceapa sa arunce
    private static final int SPAWN_DELAY_TICKS = 120; // 2s la 60fps
    private int spawnTicks = 0;
    private boolean canShoot = false;

    // animatie
    private int animFrame = 0;
    private int animTimer = 0;
    private static final int ANIM_SPEED = 12;

    // hover effect
    private float hoverOffset = 0;
    private float hoverAngle  = 0;

    // viteza de miscare
    private static final float MOVE_SPEED = 1.5f;

    public Lich(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void update(Finn finn, Jake jake, List<Rectangle> platforms) {
        if (!alive) return;

        // hover animatie
        hoverAngle += 0.05f;
        hoverOffset = (float)(Math.sin(hoverAngle) * 8);

        // urmareste cel mai apropiat jucator
        float targetX = getClosestPlayerX(finn, jake);
        if (targetX > x + WIDTH / 2f)      x += MOVE_SPEED;
        else if (targetX < x + WIDTH / 2f) x -= MOVE_SPEED;

        float targetY = getClosestPlayerY(finn, jake);
        if (targetY > y + HEIGHT / 2f)      y += MOVE_SPEED;
        else if (targetY < y + HEIGHT / 2f) y -= MOVE_SPEED;


        // animatie sprite
        animTimer++;
        if (animTimer >= ANIM_SPEED) {
            animTimer = 0;
            // CORECTAT: Schimbat din lichIddle in lichA conform Assets.java
            if (Assets.lichA != null && Assets.lichA.length > 0)
                animFrame = (animFrame + 1) % Assets.lichA.length;
        }

        // spawn delay
        if (!canShoot) {
            spawnTicks++;
            if (spawnTicks >= SPAWN_DELAY_TICKS) canShoot = true;
            // actualizeaza proiectile existente chiar si in delay
            updateProjectiles(finn, jake, platforms);
            return;
        }

        // shoot logic
        shootTimer++;
        if (shootTimer >= SHOOT_COOLDOWN) {
            shootTimer = 0;
            fireVolley(finn, jake);
        }

        updateProjectiles(finn, jake, platforms);
    }

    private void fireVolley(Finn finn, Jake jake) {
        // centrul Lich-ului
        float cx = x + WIDTH  / 2f;
        float cy = y + HEIGHT / 2f + hoverOffset;

        for (int i = 0; i < PROJECTILES_PER_VOLLEY; i++) {
            float dirX, dirY;

            // mix: unele proiectile spre playeri, altele random
            if (i < 2 && (finn != null || jake != null)) {
                // tinteste un player la intamplare
                boolean targetFinn = (jake == null) || (finn != null && rng.nextBoolean());
                float targetX = targetFinn ? finn.getX() + 24 : jake.getX() + 24;
                float targetY = targetFinn ? finn.getY() + 24 : jake.getY() + 24;
                dirX = targetX - cx;
                dirY = targetY - cy;
            } else {
                // directie random (evita proiectile care merg direct in sus/jos)
                float angle = (float)(rng.nextFloat() * Math.PI * 2);
                dirX = (float) Math.cos(angle);
                dirY = (float) Math.sin(angle);
            }

            projectiles.add(new LichProjectile(cx - 8, cy - 8, dirX, dirY));
        }
    }

    private void updateProjectiles(Finn finn, Jake jake, List<Rectangle> platforms) {
        Rectangle fb = (finn != null && finn.isAlive()) ? finn.getBounds() : null;
        Rectangle jb = (jake != null && jake.isAlive()) ? jake.getBounds() : null;

        for (LichProjectile p : projectiles) {
            if (!p.isActive()) continue;

            p.update(platforms); // fara bounds de playeri

            if (!p.isActive()) continue;

            if (fb != null && p.hitsPlayer(fb)) {
                finn.takeDamage(p.getDamage());
                p.deactivate();
                continue;
            }

            if (jb != null && p.hitsPlayer(jb)) {
                jake.takeDamage(p.getDamage());
                p.deactivate();
            }
        }

        projectiles.removeIf(p -> !p.isActive());
    }

    public void draw(Graphics g) {
        // deseneaza proiectile
        for (LichProjectile p : projectiles) p.draw(g);

        if (!alive) return;

        int drawY = (int)(y + hoverOffset);

        // CORECTAT: Schimbat din lichIddle in lichA conform Assets.java
        if (Assets.lichA != null && Assets.lichA.length > 0) {
            BufferedImage frame = Assets.lichA[animFrame % Assets.lichA.length];
            if (frame != null) {
                g.drawImage(frame, (int)x, drawY, WIDTH, HEIGHT, null);
            } else {
                drawPlaceholder(g, drawY);
            }
        } else {
            drawPlaceholder(g, drawY);
        }

        drawHealthBar(g, drawY);

        // indicator "spawn delay" - dispare dupa ce incepe sa atace
        if (!canShoot) {
            int ticksLeft = SPAWN_DELAY_TICKS - spawnTicks;
            float pct = 1f - (ticksLeft / (float) SPAWN_DELAY_TICKS);
            g.setColor(new Color(160, 0, 255, 180));
            g.fillRoundRect((int)x, drawY - 20, (int)(WIDTH * pct), 8, 4, 4);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 10));
            g.drawString("AWAKENING...", (int)x, drawY - 24);
        }
    }

    private void drawPlaceholder(Graphics g, int drawY) {
        // corp violet
        g.setColor(new Color(80, 0, 120));
        g.fillRect((int)x, drawY, WIDTH, HEIGHT);
        // cap
        g.setColor(new Color(140, 0, 200));
        g.fillOval((int)x + 15, drawY - 20, 50, 50);
        // ochi
        g.setColor(new Color(255, 50, 50));
        g.fillOval((int)x + 22, drawY - 8, 10, 10);
        g.fillOval((int)x + 48, drawY - 8, 10, 10);
    }

    private void drawHealthBar(Graphics g, int drawY) {
        int barW = WIDTH + 20;
        int barX = (int)x - 10;
        int barY = drawY - 40;

        // progres combinat: (jakePct + finnPct) / 2
        float jakePct  = 1f - (hitsFromJake / (float) MAX_JAKE_HITS);
        float finnPct  = 1f - (hitsFromFinn / (float) MAX_FINN_HITS);
        float pct      = Math.max(0f, (jakePct + finnPct) / 2f);

        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(barX, barY, barW, 12, 6, 6);

        Color barColor = pct > 0.5f ? new Color(160, 0, 255) :
                pct > 0.25f ? new Color(255, 80, 0) : Color.RED;
        g.setColor(barColor);
        g.fillRoundRect(barX, barY, (int)(barW * pct), 12, 6, 6);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 9));
        g.drawString("LICH  Jake:" + hitsFromJake + "/10  Finn:" + hitsFromFinn + "/5",
                barX + 4, barY + 9);
    }

    public void takeHitFromJake() {
        hitsFromJake++;
        if (hitsFromJake >= MAX_JAKE_HITS && hitsFromFinn >= MAX_FINN_HITS) {
            alive = false;
        }
    }

    public void takeHitFromFinn() {
        hitsFromFinn++;
        if (hitsFromJake >= MAX_JAKE_HITS && hitsFromFinn >= MAX_FINN_HITS) {
            alive = false;
        }
    }

    private float getClosestPlayerX(Finn finn, Jake jake) {
        if (finn == null && jake == null) return x;
        if (finn == null || !finn.isAlive()) return jake.getX() + 24;
        if (jake == null || !jake.isAlive()) return finn.getX() + 24;

        float distFinn = Math.abs((finn.getX() + 24) - (x + WIDTH / 2f));
        float distJake = Math.abs((jake.getX() + 24) - (x + WIDTH / 2f));
        return distFinn < distJake ? finn.getX() + 24 : jake.getX() + 24;
    }

    private float getClosestPlayerY(Finn finn, Jake jake) {
        if (finn == null && jake == null) return y;
        if (finn == null || !finn.isAlive()) return jake.getY() + 24;
        if (jake == null || !jake.isAlive()) return finn.getY() + 24;

        float distFinn = Math.abs((finn.getX() + 24) - (x + WIDTH / 2f));
        float distJake = Math.abs((jake.getX() + 24) - (x + WIDTH / 2f));
        return distFinn < distJake ? finn.getY() + 24 : jake.getY() + 24;
    }

    public boolean isAlive()             { return alive; }
    public Rectangle getBounds()         { return new Rectangle((int)x, (int)y, WIDTH, HEIGHT); }
    public List<LichProjectile> getProjectiles() { return projectiles; }
    public float getX()                  { return x; }
    public float getY()                  { return y; }

    // ── Getteri/setteri pentru save/load ──
    public int  getHitsFromJake()              { return hitsFromJake; }
    public int  getHitsFromFinn()              { return hitsFromFinn; }
    public void setHitsFromJake(int hits)      { hitsFromJake = Math.min(hits, MAX_JAKE_HITS); }
    public void setHitsFromFinn(int hits)      { hitsFromFinn = Math.min(hits, MAX_FINN_HITS); }
    public int  getMaxJakeHits()               { return MAX_JAKE_HITS; }
    public int  getMaxFinnHits()               { return MAX_FINN_HITS; }
    public void kill()                         { alive = false; }

    /** Restaureaza starea Lich din save. Daca ambele contoare sunt maxime, Lich moare. */
    public void restoreHits(int jakehits, int finnHits) {
        this.hitsFromJake = Math.min(jakehits, MAX_JAKE_HITS);
        this.hitsFromFinn = Math.min(finnHits, MAX_FINN_HITS);
        if (this.hitsFromJake >= MAX_JAKE_HITS && this.hitsFromFinn >= MAX_FINN_HITS) {
            alive = false;
        }
    }
}
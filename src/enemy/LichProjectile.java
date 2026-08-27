package enemy;

import java.awt.*;
import java.util.List;

public class LichProjectile {

    private float x, y;
    private float velX, velY;
    private boolean active = true;

    private static final int   SIZE       = 16;
    private static final float SPEED      = 5f;
    private static final int   DAMAGE     = 1;
    private static final int   MAX_TICKS  = 300; // 5 secunde la 60fps

    private int liveTicks = 0;

    // animatie simpla (rotatia culorii)
    private int colorTick = 0;
    private static final Color[] COLORS = {
            new Color(160, 0, 255),
            new Color(200, 50, 255),
            new Color(120, 0, 200),
            new Color(255, 100, 255)
    };

    public LichProjectile(float startX, float startY, float dirX, float dirY) {
        this.x = startX;
        this.y = startY;
        // normalizeaza directia
        float len = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        if (len > 0) {
            this.velX = (dirX / len) * SPEED;
            this.velY = (dirY / len) * SPEED;
        } else {
            this.velX = -SPEED;
            this.velY = 0;
        }
    }

    public void update(List<Rectangle> platforms) {
        if (!active) return;

        x += velX;
        y += velY;
        liveTicks++;
        colorTick++;

        // coliziune cu platforme
        Rectangle bounds = getBounds();
        for (Rectangle p : platforms) {
            if (bounds.intersects(p)) {
                active = false;
                return;
            }
        }
        // timeout
        if (liveTicks > MAX_TICKS) active = false;
    }

    public void draw(Graphics g) {
        if (!active) return;
        Color c = COLORS[(colorTick / 4) % COLORS.length];
        // glow exterior
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 80));
        g.fillOval((int)x - 4, (int)y - 4, SIZE + 8, SIZE + 8);
        // core
        g.setColor(c);
        g.fillOval((int)x, (int)y, SIZE, SIZE);
        // highlight
        g.setColor(Color.WHITE);
        g.fillOval((int)x + 4, (int)y + 2, 5, 5);
    }

    public boolean isActive()      { return active; }
    public void    deactivate()    { active = false; }
    public int     getDamage()     { return DAMAGE; }

    public boolean hitsPlayer(Rectangle playerBounds) {
        return active && getBounds().intersects(playerBounds);
    }

    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, SIZE, SIZE);
    }
}
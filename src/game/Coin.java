package game;
// Implementat Tautul Danil
import main.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Coin {

    public static final int SIZE = 64;

    private float x, y;
    private float velY = -4f;
    private static final float GRAVITY = 0.35f;
    private static final float GROUND_Y_OFFSET = 580f;

    private boolean collected = false;
    private boolean onGround  = false;

    private BufferedImage icon;

    private int animTimer = 0;
    private float scale   = 1f;

    public Coin(float x, float y) {
        this.x = x;
        this.y = y;
        this.icon = ResourceLoader.getCrystalsTexture();
    }

    public void update() {
        if (collected) return;

        if (!onGround) {
            velY += GRAVITY;
            y   += velY;
            if (y >= GROUND_Y_OFFSET) {
                y       = GROUND_Y_OFFSET;
                velY    = 0;
                onGround = true;
            }
        }

        animTimer++;
        scale = 1f + 0.08f * (float)Math.sin(animTimer * 0.12f);
    }

    public void draw(Graphics g) {
        if (collected) return;
        if (icon != null) {
            int drawSize = (int)(SIZE * scale);
            int offset   = (drawSize - SIZE) / 2;
            g.drawImage(icon, (int)x - offset, (int)y - offset, drawSize, drawSize, null);
        } else {
            g.setColor(new Color(255, 215, 0));
            g.fillOval((int)x, (int)y, SIZE, SIZE);
            g.setColor(Color.ORANGE);
            g.drawOval((int)x, (int)y, SIZE, SIZE);
        }
    }

    public void collect() {
        this.collected = true;
        main.AudioManager.getInstance().playCoin();
    }

    public boolean isCollected() { return collected; }

    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, SIZE, SIZE);
    }
}
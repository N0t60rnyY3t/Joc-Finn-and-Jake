package game;
// Implementat Tautul Danil
import graphics.Animation;
import graphics.Assets;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Fireball {

    private static final float SPEED  = 7.0f;
    private static final int   DRAW_W = 48;
    private static final int   DRAW_H = 40;

    private float x, y;
    private float velocityX;
    private float velocityY; // folosit de JakeL2 pentru directie libera (sus/jos)
    private boolean active = true;

    private Animation animation;

    // Constructor standard - Jake normal (stanga/dreapta)
    public Fireball(float startX, float startY, boolean facingRight) {
        this.x         = startX;
        this.y         = startY;
        this.velocityX = facingRight ? SPEED : -SPEED;
        this.velocityY = 0f;

        animation = new Animation(70);

        if (!facingRight) {
            BufferedImage[] flipped = new BufferedImage[Assets.fireballFrames.length];
            for (int i = 0; i < flipped.length; i++) {
                flipped[i] = flipHorizontal(Assets.fireballFrames[i]);
            }
            animation.setFrames(flipped);
        } else {
            animation.setFrames(Assets.fireballFrames);
        }
    }

    // Constructor pentru JakeL2 - directie libera (dirX, dirY normalizate)
    public Fireball(float startX, float startY, float dirX, float dirY) {
        this.x         = startX;
        this.y         = startY;
        this.velocityX = dirX * SPEED;
        this.velocityY = dirY * SPEED;

        animation = new Animation(70);

        // Flip daca merge spre stanga
        if (dirX < 0) {
            BufferedImage[] flipped = new BufferedImage[Assets.fireballFrames.length];
            for (int i = 0; i < flipped.length; i++) {
                flipped[i] = flipHorizontal(Assets.fireballFrames[i]);
            }
            animation.setFrames(flipped);
        } else {
            animation.setFrames(Assets.fireballFrames);
        }
    }

    public void update() {
        if (!active) return;
        x += velocityX;
        y += velocityY;
        animation.update();
    }

    public void draw(Graphics g) {
        if (!active) return;
        BufferedImage frame = animation.getCurrentFrame();
        if (frame != null) {
            g.drawImage(frame, (int) x, (int) y, DRAW_W, DRAW_H, null);
        }
    }

    public void deactivate() {
        active = false;
    }

    public boolean isActive() { return active; }

    public void checkBounds(int screenWidth) {
        if (x < -DRAW_W || x > screenWidth + DRAW_W) deactivate();
        if (y < -DRAW_H || y > 2160 + DRAW_H)        deactivate(); // limita verticala pentru JakeL2
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 4, (int) y + 4, DRAW_W - 8, DRAW_H - 8);
    }

    public float getX() { return x; }
    public float getY() { return y; }

    private BufferedImage flipHorizontal(BufferedImage img) {
        if (img == null) return null;
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage flipped = new BufferedImage(w, h, img.getType());
        java.awt.Graphics2D g2 = flipped.createGraphics();
        g2.drawImage(img, w, 0, -w, h, null);
        g2.dispose();
        return flipped;
    }
}
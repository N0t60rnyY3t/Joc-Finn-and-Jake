package map;

import java.awt.*;
import java.awt.image.BufferedImage;

public class PortalTile {

    private int x, y, width, height;

    private BufferedImage[] frames;
    private int currentFrame = 0;
    private int frameTimer = 0;
    private static final int FRAME_DELAY = 6;

    public PortalTile(int x, int y, int width, int height, BufferedImage[] frames) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.frames = frames; // primite din Assets
    }

    public void update() {
        frameTimer++;
        if (frameTimer >= FRAME_DELAY) {
            frameTimer = 0;
            currentFrame = (currentFrame + 1) % frames.length;
        }
    }

    public void draw(Graphics g) {
        if (frames == null || frames[currentFrame] == null) return;
        g.drawImage(frames[currentFrame], x, y, width, height, null);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
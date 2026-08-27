package map;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RuneTile {

    private int x, y, width, height;
    private char letter;
    private boolean activated = false;
    private BufferedImage[] frames; // 0 = inactiv, 1 = activ

    public RuneTile(int x, int y, int width, int height, char letter, BufferedImage[] frames) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.letter = letter;
        this.frames = frames;
    }

    public void draw(Graphics g) {

        if (frames == null) return;

        int frameIndex = activated ? 1 : 0;

        if (frames[frameIndex] == null)
        {
            return;
        }

        g.drawImage(frames[frameIndex], x, y, width, height, null);


    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public char getLetter() { return letter; }
    public boolean isActivated() { return activated; }
    public void setActivated(boolean activated) { this.activated = activated; }
}
package map;

import java.awt.*;
import java.awt.image.BufferedImage;

public class PlatformTile {

    protected int x, y, width, height;
    protected BufferedImage texture;

    public PlatformTile(int x, int y, int width, int height, BufferedImage texture) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.texture = texture;
    }

    public void draw(Graphics g) {
        if (texture != null) {
            g.drawImage(texture, x, y, width, height, null);
        } else {
            g.setColor(Color.DARK_GRAY);
            g.fillRect(x, y, width, height);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isSolid() {
        return true;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() {
        return height;
    }

    public void updatePosition(int newX) {
        this.x = newX;
    }
}
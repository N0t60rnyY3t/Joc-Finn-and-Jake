package map;

import java.awt.*;
import java.awt.image.BufferedImage;

public abstract class Tile {

    public static final int TILE_SIZE = 64;

    protected float x, y;
    protected BufferedImage image;
    protected boolean solid;
    protected boolean visible;

    public Tile(float x, float y, BufferedImage image, boolean solid) {
        this.x = x;
        this.y = y;
        this.image = image;
        this.solid = solid;
        this.visible = true;
    }

    public void update() {}

    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, (int)x, (int)y, Tile.TILE_SIZE, Tile.TILE_SIZE, null);
        } else {
            g.setColor(getDebugColor());
            g.fillRect((int)x, (int)y, Tile.TILE_SIZE, Tile.TILE_SIZE);
        }
    }

    protected abstract Color getDebugColor();

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, TILE_SIZE, TILE_SIZE);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public boolean isSolid() { return solid; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
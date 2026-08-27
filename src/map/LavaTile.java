package map;

import main.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class LavaTile extends Tile {

    @Override
    public Rectangle getBounds() {
        int height = 2160 - (int)y;
        return new Rectangle((int)x, (int)y, fullWidth, height);
    }

    private BufferedImage lavaTex;
    private int fullWidth;

    public LavaTile(float x, float y, int fullWidth) {
        super(x, y, null, false);
        this.lavaTex = ResourceLoader.getLavaTexture();
        this.fullWidth = fullWidth;
    }

    public LavaTile(float x, float y) {
        this(x, y, 1280);
    }

    @Override
    public void update() {}

    @Override
    public void draw(Graphics g) {
        if (lavaTex != null) {
            int tw = lavaTex.getWidth();
            int th = lavaTex.getHeight();
            int mapBottom = 2160;
            int startY = (int) y;

            for (int dx = 0; dx < fullWidth; dx += tw) {
                for (int dy = startY; dy < mapBottom; dy += th) {
                    int drawW = Math.min(tw, fullWidth - dx);
                    int drawH = Math.min(th, mapBottom - dy);

                    g.drawImage(lavaTex,
                            (int)x + dx, dy, (int)x + dx + drawW, dy + drawH,
                            0, 0, drawW, drawH, null);
                }
            }
        }
    }

    @Override
    protected Color getDebugColor() {
        return new Color(255, 50, 0);
    }
}
package map;

import graphics.Assets;
import java.awt.*;

public class ChestTile extends Tile {
    private boolean isOpen = false;
    private String itemType;

    // Dimensiunea corecta pentru Level1_1 (al tau = 96, al ei = 140 - prea mare)
    private static final int SIZE = 96;

    public ChestTile(float x, float y, String itemType) {
        super(x, y, Assets.chestClosed, true);
        this.itemType = itemType;
    }

    @Override
    protected Color getDebugColor() {
        return Color.YELLOW;
    }

    @Override
    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, (int)x, (int)y - 64, SIZE, SIZE, null);
        }
    }

    @Override
    public Rectangle getBounds() {
        int offsetSus = 45;
        return new Rectangle((int)x, (int)y - 64 + offsetSus, SIZE, SIZE - offsetSus);
    }

    public void open() {
        this.isOpen = true;
        this.image  = Assets.chestOpen;
    }

    public boolean isOpen()      { return isOpen;   }
    public String  getItemType() { return itemType; }
}
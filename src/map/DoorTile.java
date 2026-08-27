package map;

import java.awt.*;
import java.awt.image.BufferedImage;

public class DoorTile extends Tile {

    @Override
    public java.awt.Rectangle getBounds() {
        return new java.awt.Rectangle((int) x, (int) y - 96, 96, 128);
    }

    public enum DoorState {
        CLOSED,
        OPEN
    }

    private DoorState doorState = DoorState.CLOSED;


    private boolean isExit;

    private BufferedImage openImage;


    public DoorTile(float x, float y, BufferedImage texture, boolean isExit) {
        super(x, y, texture, false);
        this.isExit = isExit;
        this.openImage = texture;
        this.doorState = DoorState.OPEN;
    }

    public void open() {
        doorState = DoorState.OPEN;
        this.solid = false;
        if (openImage != null) this.image = openImage;
        main.AudioManager.getInstance().playDoor();
    }


    @Override
    public void draw(Graphics g) {
        if (image != null) {
            g.drawImage(image, (int)x, (int)y - 96, 96, 128, null);
        }
    }

    @Override
    protected Color getDebugColor() {
        if (doorState == DoorState.OPEN) return new Color(100, 180, 100);
        return new Color(120, 70, 30);
    }

    public boolean isOpen() { return doorState == DoorState.OPEN; }
}
package map;

import main.ResourceLoader;

import java.awt.*;
import java.awt.image.BufferedImage;

public class ButtonTile extends Tile {

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, TILE_SIZE, TILE_SIZE);
    }

    public enum ButtonState {
        INACTIVE,
        PARTIAL,
        ACTIVE
    }

    private ButtonState state = ButtonState.INACTIVE;
    private int playersOnButton = 0;
    private int targetId;
    private Runnable onActivate;

    private BufferedImage buttonImage;

    public ButtonTile(float x, float y, int targetId) {
        super(x, y, null, false);
        this.targetId = targetId;
        this.buttonImage = ResourceLoader.getPlatformTexture();
    }

    public void setOnActivate(Runnable onActivate) {
        this.onActivate = onActivate;
    }

    public void checkPlayers(Rectangle finn, Rectangle jake) {
        playersOnButton = 0;
        Rectangle bounds = getBounds();

        if (finn != null && bounds.intersects(finn)) playersOnButton++;
        if (jake != null && bounds.intersects(jake)) playersOnButton++;

        ButtonState previousState = state;

        if (playersOnButton == 2) {
            state = ButtonState.ACTIVE;
            if (previousState != ButtonState.ACTIVE && onActivate != null) {
                onActivate.run();
            }
        } else if (playersOnButton == 1) {
            state = ButtonState.PARTIAL;
        } else {
            state = ButtonState.INACTIVE;
        }
    }

    @Override
    public void draw(Graphics g) {
        if (buttonImage != null) {
            g.drawImage(buttonImage, (int) x, (int) y, TILE_SIZE, TILE_SIZE, null);
            if (state == ButtonState.ACTIVE) {
                g.setColor(new Color(255, 255, 255, 100));
                g.fillOval((int)x + 10, (int)y + 10, TILE_SIZE - 20, TILE_SIZE - 20);
            }
        }
    }

    @Override
    protected Color getDebugColor() {
        return switch (state) {
            case INACTIVE -> new Color(80, 80, 160);
            case PARTIAL  -> new Color(120, 120, 220);
            case ACTIVE   -> new Color(200, 200, 255);
        };
    }
}
package map;

import java.awt.image.BufferedImage;

public class MovingPlatform extends PlatformTile {

    private int startX, endX;
    private float currentX;
    private float speed = 1.5f;
    private boolean movingRight = true;
    private float deltaX;

    public MovingPlatform(int x, int y, int width, int height, BufferedImage texture, int rangeX) {
        super(x, y, width, height, texture);
        this.startX = x;
        this.endX = x + rangeX;
        this.currentX = x;
    }

    public void update() {
        float lastX = currentX;

        if (movingRight) {
            currentX += speed;
            if (currentX >= endX) {
                currentX = endX;
                movingRight = false;
            }
        } else {
            currentX -= speed;
            if (currentX <= startX) {
                currentX = startX;
                movingRight = true;
            }
        }

        deltaX = currentX - lastX;
        this.updatePosition((int)currentX);
    }

    public float getDeltaX() {
        return deltaX;
    }
}
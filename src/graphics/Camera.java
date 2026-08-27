package graphics;

import main.Game;

public class Camera {
    private float x;
    private float y;
    private int mapWidth;
    private int mapHeight;

    public Camera() {
        this.mapWidth  = 1280;
        this.mapHeight = 2160;
    }

    public void setMapSize(int mapWidth, int mapHeight) {
        this.mapWidth  = mapWidth;
        this.mapHeight = mapHeight;
    }

    public void update(float finnX, float finnY, float jakeX, float jakeY) {
        float centerX = (finnX + jakeX) / 2f;
        float centerY = Math.min(finnY, jakeY);

        x = centerX - Game.WIDTH / 2f;
        y = centerY - Game.HEIGHT / 2f;

        if (x < 0) x = 0;
        if (x + Game.WIDTH > mapWidth)  x = mapWidth  - Game.WIDTH;
        if (y < 0) y = 0;
        if (y + Game.HEIGHT > mapHeight) y = mapHeight - Game.HEIGHT;
    }

    public boolean isVisible(float objX, float objY, float objW, float objH) {
        return objX + objW > x && objX < x + Game.WIDTH &&
                objY + objH > y && objY < y + Game.HEIGHT;
    }

    public float getX() { return x; }
    public float getY() { return y; }
}
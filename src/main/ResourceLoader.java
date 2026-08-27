package main;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class ResourceLoader {

    public static BufferedImage loadImage(String path) {
        try {
            InputStream is = ResourceLoader.class.getResourceAsStream("/" + path);
            if (is == null) {
                System.err.println("[ResourceLoader] Lipseste: " + path);
                return null;
            }
            return ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    // Texturi platforme / tiles
    public static BufferedImage getPlatformTexture()     { return loadImage("textures/stone_texture.png"); }
    public static BufferedImage getExitDoorTexture()     { return loadImage("textures/door_nextLvl.png"); }
    public static BufferedImage getLavaTexture()         { return loadImage("textures/lavaTile.jpg"); }
    public static BufferedImage getTrapdoorTexture()     { return loadImage("textures/green_platform.png"); }
    public static BufferedImage getLavaPlatformTexture() { return loadImage("textures/floor_withLavaReflection.png"); }
    public static BufferedImage getHeartTexture()        { return loadImage("textures/tex_heart.png"); }
    public static BufferedImage getCrystalsTexture()     { return loadImage("textures/loot_crystals.png"); }

    // Texturi Level2_1 (adaugate pentru Alexandra)
    public static BufferedImage getStoneWall()           { return loadImage("textures/stone_wall.png"); }
    public static BufferedImage getWoodPlank()           { return loadImage("textures/wood_plank.png"); }
    public static BufferedImage getLuminaWall()          { return loadImage("textures/Lumina_Wall.png"); }
    public static BufferedImage getLightStoneWall()      { return loadImage("textures/light_stone_wall.png"); }

    // Backgrounds
    public static BufferedImage loadFullBackground()     { return loadImage("backgrounds/bg_prostie.png"); }
    public static BufferedImage loadLevel2Background()   { return loadImage("backgrounds/bg_lvl2.png"); }
    public static BufferedImage loadLevel1_3Background() { return loadImage("backgrounds/bg_lvl1_3.png"); }


    // Elemente joc
    public static BufferedImage getFireballTexture()     { return loadImage("elemente/fireball_icon.png"); }
    public static BufferedImage getSwordTexture()        { return loadImage("elemente/sabie.png"); }
}
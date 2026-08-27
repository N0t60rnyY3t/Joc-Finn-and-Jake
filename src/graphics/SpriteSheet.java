package graphics;
import java.awt.image.BufferedImage;


public class SpriteSheet {
    private BufferedImage sheet;

    public SpriteSheet(BufferedImage sheet) {
        this.sheet = sheet;
    }

    // x si y dau poziția in sheet si w h dau dimensiunea unui sprite
    public BufferedImage crop(int x, int y, int w, int h) {
        return sheet.getSubimage(x, y, w, h);
    }
}
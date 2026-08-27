package game;
// Modificat Tautul Danil
import main.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel {
    private Game game;

    // Double buffering manual pentru rendering smooth fara flickering
    private BufferedImage buffer;
    private Graphics2D bufferGraphics;

    public GamePanel(Game game) {
        this.game = game;
        setPreferredSize(new Dimension(1280, 720));
        setFocusable(true);

        buffer = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
        bufferGraphics = buffer.createGraphics();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (game.getCurrentState() == null) return;

        // Curata buffer-ul
        bufferGraphics.setColor(Color.BLACK);
        bufferGraphics.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        // Deseneaza starea curenta in buffer
        game.getCurrentState().draw(bufferGraphics);

        // Scaling letterbox: mentine aspect ratio 16:9 indiferent de dimensiunea ferestrei
        int pw = getWidth();
        int ph = getHeight();

        int drawW, drawH, drawX, drawY;
        if ((float) pw / ph > (float) Game.WIDTH / Game.HEIGHT) {
            drawH = ph;
            drawW = drawH * Game.WIDTH / Game.HEIGHT;
        } else {
            drawW = pw;
            drawH = drawW * Game.HEIGHT / Game.WIDTH;
        }
        drawX = (pw - drawW) / 2;
        drawY = (ph - drawH) / 2;

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, pw, ph);
        g.drawImage(buffer, drawX, drawY, drawW, drawH, null);
    }

    public void resetBuffer() {
        if (bufferGraphics != null) bufferGraphics.dispose();
        buffer = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
        bufferGraphics = buffer.createGraphics();
    }
}
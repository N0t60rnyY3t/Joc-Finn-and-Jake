package map;

import java.awt.*;

/**
 * LightGiftPopup - un popout bleumarin care apare cand Jake deschide chest-ul.
 * Se inchide cand jucatorul apasa ENTER sau SPACE.
 */
public class LightGiftPopup {

    private boolean visible = false;
    private float alpha = 0f;  // fade-in
    private static final float FADE_SPEED = 0.05f;

    // Dimensiuni popup
    private static final int BOX_W = 600;
    private static final int BOX_H = 180;

    private String message;
    private String title;

    public LightGiftPopup(String title, String message) {
        this.title   = title;
        this.message = message;
    }

    public void show() {
        visible = true;
        alpha   = 0f;
    }

    public void hide() {
        visible = false;
        alpha   = 0f;
    }

    public boolean isVisible() { return visible; }

    public void update() {
        if (!visible) return;
        if (alpha < 1f) alpha = Math.min(1f, alpha + FADE_SPEED);
    }

    /** Apelat din handleInput - inchide popupul la ENTER sau SPACE */
    public boolean handleKey(int keyCode) {
        if (!visible) return false;
        if (keyCode == java.awt.event.KeyEvent.VK_ENTER ||
                keyCode == java.awt.event.KeyEvent.VK_SPACE) {
            hide();
            return true;
        }
        return false;
    }

    public void draw(Graphics g, int screenW, int screenH) {
        if (!visible) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Composite original = g2d.getComposite();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        int boxX = screenW / 2 - BOX_W / 2;
        int boxY = screenH / 2 - BOX_H / 2;

        // Fundal bleumarin semitransparent peste tot ecranul
        g2d.setColor(new Color(10, 20, 60, 180));
        g2d.fillRect(0, 0, screenW, screenH);

        // Cutia principala - bleumarin inchis
        g2d.setColor(new Color(15, 30, 90, 240));
        g2d.fillRoundRect(boxX, boxY, BOX_W, BOX_H, 20, 20);

        // Border auriu
        g2d.setColor(new Color(180, 150, 50));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(boxX, boxY, BOX_W, BOX_H, 20, 20);

        // Linie decorativa sub titlu
        g2d.setColor(new Color(180, 150, 50, 150));
        g2d.drawLine(boxX + 20, boxY + 50, boxX + BOX_W - 20, boxY + 50);

        // Titlu
        g2d.setFont(new Font("Serif", Font.BOLD, 20));
        g2d.setColor(new Color(220, 190, 80));
        FontMetrics fmTitle = g2d.getFontMetrics();
        int titleX = boxX + BOX_W / 2 - fmTitle.stringWidth(title) / 2;
        g2d.drawString(title, titleX, boxY + 35);

        // Mesaj (wrap automat dupa ~50 caractere)
        g2d.setFont(new Font("Serif", Font.PLAIN, 16));
        g2d.setColor(new Color(200, 220, 255));
        drawWrappedText(g2d, message, boxX + 30, boxY + 75, BOX_W - 60, 22);

        // Hint inchidere
        g2d.setFont(new Font("Arial", Font.ITALIC, 12));
        g2d.setColor(new Color(150, 170, 220, 200));
        String hint = "Apasa SPACE sau ENTER pentru a continua";
        FontMetrics fmHint = g2d.getFontMetrics();
        g2d.drawString(hint, boxX + BOX_W / 2 - fmHint.stringWidth(hint) / 2, boxY + BOX_H - 15);

        g2d.setComposite(original);
    }

    /** Imparte textul lung in linii care incap in maxWidth */
    private void drawWrappedText(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth) {
                g.drawString(line.toString(), x, y);
                y += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g.drawString(line.toString(), x, y);
        }
    }
}
package game;
// Implementat Tautul Danil
import java.awt.*;
import java.awt.event.MouseEvent;

public class DialogWindow {

    private static final int WIDTH   = 600;
    private static final int HEIGHT  = 140;
    private static final int PADDING = 20;
    private static final int SCREEN_W = 1280;
    private static final int SCREEN_H = 720;

    private static final int X = (SCREEN_W - WIDTH)  / 2;
    private static final int Y = SCREEN_H - HEIGHT - 30;

    private static final int AUTO_CLOSE_TICKS = 5 * 60;

    private boolean visible = false;
    private String  hintText = "";
    private int     ticksRemaining = 0;

    private float alpha = 0f;
    private static final float FADE_SPEED = 0.08f;

    public void show(String hint) {
        this.hintText       = hint != null ? hint : "";
        this.visible        = true;
        this.ticksRemaining = AUTO_CLOSE_TICKS;
        this.alpha          = 0f;
    }

    public void hide() {
        visible = false;
        alpha   = 0f;
    }

    public boolean isVisible() {
        return visible;
    }

    public void update() {
        if (!visible) return;

        if (alpha < 1f) {
            alpha = Math.min(1f, alpha + FADE_SPEED);
        }

        ticksRemaining--;
        if (ticksRemaining <= 0) {
            hide();
        }
    }

    public void handleMouseClick(int mx, int my) {
        if (!visible) return;
        Rectangle bounds = new Rectangle(X, Y, WIDTH, HEIGHT);
        if (bounds.contains(mx, my)) {
            hide();
        }
    }

    public void draw(Graphics g) {
        if (!visible) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int alphaInt = (int)(alpha * 210);
        g2.setColor(new Color(10, 10, 30, alphaInt));
        g2.fillRoundRect(X, Y, WIDTH, HEIGHT, 16, 16);

        g2.setColor(new Color(100, 180, 255, (int)(alpha * 200)));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(X, Y, WIDTH, HEIGHT, 16, 16);

        g2.setColor(new Color(100, 200, 255, (int)(alpha * 255)));
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("💡 Indiciu:", X + PADDING, Y + PADDING + 18);

        g2.setColor(new Color(220, 230, 255, (int)(alpha * 255)));
        g2.setFont(new Font("Arial", Font.PLAIN, 15));
        drawWrappedText(g2, hintText, X + PADDING, Y + PADDING + 45, WIDTH - PADDING * 2, 20);

        if (ticksRemaining > 0) {
            int secondsLeft = (ticksRemaining + 59) / 60;
            String closeHint = "Click pentru a închide  ·  " + secondsLeft + "s";
            g2.setColor(new Color(160, 160, 180, (int)(alpha * 180)));
            g2.setFont(new Font("Arial", Font.ITALIC, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(closeHint,
                    X + WIDTH - fm.stringWidth(closeHint) - PADDING,
                    Y + HEIGHT - 10);
        }

        g2.dispose();
    }

    private void drawWrappedText(Graphics2D g2, String text,
                                 int x, int y, int maxWidth, int lineHeight) {
        if (text == null || text.isEmpty()) return;

        FontMetrics fm = g2.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int curY = y;

        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > maxWidth) {
                g2.drawString(line.toString(), x, curY);
                line = new StringBuilder(word);
                curY += lineHeight;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, curY);
        }
    }
}
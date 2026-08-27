package states;

import main.Game;
import database.SaveManager;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * LeaderboardState — afiseaza topul celor mai bune scoruri salvate in baza de date.
 * Foloseste saveManager.getTopScores(...) mostenit din State.
 */
public class LeaderboardState extends State {

    private static final int TABLE_X = 240;
    private static final int TABLE_Y = 140;
    private static final int TABLE_W = Game.WIDTH - 480;
    private static final int ROW_H   = 44;

    private final State previousState;
    private final List<String[]> topScores;

    private final Rectangle backBtn = new Rectangle(Game.WIDTH / 2 - 90, Game.HEIGHT - 70, 180, 40);

    public LeaderboardState(Game game, State previousState) {
        super(game);
        this.previousState = previousState;
        this.topScores = saveManager.getTopScores(10);
    }

    @Override
    public void update() { }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gp = new GradientPaint(
                0, 0, new Color(5, 3, 18),
                0, Game.HEIGHT, new Color(15, 8, 40)
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        g2.setFont(new Font("Arial", Font.BOLD, 38));
        g2.setColor(new Color(220, 180, 255));
        String title = "TOP SCORURI";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, Game.WIDTH / 2 - tw / 2, 80);

        // Header tabel
        int hx = TABLE_X, hy = TABLE_Y, hw = TABLE_W;
        g2.setColor(new Color(60, 30, 120, 200));
        g2.fillRoundRect(hx, hy, hw, 40, 10, 10);
        g2.setColor(new Color(140, 80, 255));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(hx, hy, hw, 40, 10, 10);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(new Color(220, 200, 255));
        g2.drawString("#",           hx + 20,        hy + 26);
        g2.drawString("JUCATOR",     hx + 60,        hy + 26);
        g2.drawString("SCOR",        hx + hw - 280,  hy + 26);
        g2.drawString("NIVEL",       hx + hw - 190,  hy + 26);
        g2.drawString("DATA",        hx + hw - 90,   hy + 26);

        if (topScores.isEmpty()) {
            g2.setFont(new Font("Monospaced", Font.PLAIN, 16));
            g2.setColor(new Color(160, 130, 210));
            String empty = "Niciun scor salvat inca.";
            int ew = g2.getFontMetrics().stringWidth(empty);
            g2.drawString(empty, Game.WIDTH / 2 - ew / 2, hy + 100);
        } else {
            for (int i = 0; i < topScores.size(); i++) {
                drawRow(g2, i, topScores.get(i));
            }
        }

        // Buton "Inapoi"
        g2.setColor(new Color(60, 30, 120, 220));
        g2.fillRoundRect(backBtn.x, backBtn.y, backBtn.width, backBtn.height, 10, 10);
        g2.setColor(new Color(140, 80, 255));
        g2.drawRoundRect(backBtn.x, backBtn.y, backBtn.width, backBtn.height, 10, 10);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        String back = "Inapoi";
        int bw = g2.getFontMetrics().stringWidth(back);
        g2.drawString(back, backBtn.x + backBtn.width / 2 - bw / 2, backBtn.y + 26);
    }

    private void drawRow(Graphics2D g2, int i, String[] row) {
        int rx = TABLE_X;
        int ry = TABLE_Y + 46 + i * ROW_H;
        int rw = TABLE_W;

        Color rowBg = (i % 2 == 0) ? new Color(25, 15, 55, 180) : new Color(35, 20, 70, 180);
        g2.setColor(rowBg);
        g2.fillRoundRect(rx, ry, rw, ROW_H - 4, 8, 8);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(i == 0 ? new Color(255, 215, 0) : new Color(220, 200, 240));
        g2.drawString(String.valueOf(i + 1), rx + 20, ry + 28);
        g2.drawString(row[0], rx + 60, ry + 28);           // player_name
        g2.setColor(new Color(180, 255, 180));
        g2.drawString(row[1], rx + rw - 280, ry + 28);     // score
        g2.setColor(new Color(200, 180, 240));
        g2.drawString(row[2], rx + rw - 190, ry + 28);     // level
        g2.setColor(new Color(150, 130, 190));
        String date = row[3] != null && row[3].length() >= 10 ? row[3].substring(0, 10) : row[3];
        g2.drawString(date, rx + rw - 90, ry + 28);        // date
    }

    @Override
    public void handleInput(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED) return;
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_ENTER) {
            goBack();
        }
    }

    @Override
    public void handleMouseClick(int mx, int my) {
        if (backBtn.contains(mx, my)) {
            goBack();
        }
    }

    private void goBack() {
        game.setCurrentState(previousState != null ? previousState : new MenuState(game));
    }
}
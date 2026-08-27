package states;

import main.Game;
import main.KillTracker;

import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * ScoreboardState — ecran final cu statistici dupa uciderea Lich.
 *
 * Flux:
 *  1. Fade-in lent (1 secunda) din negru
 *  2. Afiseaza tabelul cu kills Finn vs Jake per nivel
 *  3. MVP highlight
 *  4. Buton/tasta pentru a reveni la meniu
 */
public class ScoreBoardState extends State {

    private static final int FADE_DURATION = 90;  // ~1.5s la 60fps
    private static final int APPEAR_DELAY  = 40;  // delay dupa fade pana apar randurile

    private int   fadeTick   = 0;
    private int   rowReveal  = 0; // cate randuri au aparut (animatie)
    private int   rowTimer   = 0;
    private boolean done     = false;

    // Coords tabel
    private static final int TABLE_X = 240;
    private static final int TABLE_Y = 160;
    private static final int TABLE_W = Game.WIDTH - 480;
    private static final int ROW_H   = 52;

    // Date scoreboard
    private final int[] finnRows;
    private final int[] jakeRows;
    private final String[] levelLabels = {
            "Nivelul 1-1", "Nivelul 1-2", "Nivelul 1-3", "Nivelul 2"
    };
    private final int totalFinn, totalJake;
    private final String mvp;
    private final int finnCoinsTotal, jakeCoinsTotal;
    private final int totalScore;

    public ScoreBoardState(Game game) {
        super(game);
        KillTracker kt = KillTracker.getInstance();

        finnRows = new int[]{
                kt.getFinnKillsL1_1(),
                kt.getFinnKillsL1_2(),
                kt.getFinnKillsL1_3(),
                kt.getFinnKillsL2()
        };
        jakeRows = new int[]{
                kt.getJakeKillsL1_1(),
                kt.getJakeKillsL1_2(),
                kt.getJakeKillsL1_3(),
                kt.getJakeKillsL2()
        };
        totalFinn = kt.getFinnKills();
        totalJake = kt.getJakeKills();
        mvp       = kt.getMVP();
        finnCoinsTotal = kt.getFinnCoins();
        jakeCoinsTotal = kt.getJakeCoins();

        totalScore = (totalFinn + totalJake) * 10 + (finnCoinsTotal + jakeCoinsTotal);
        saveManager.addScore("Finn & Jake", totalScore, "Final - Lich invins");


    }

    // Update
    @Override
    public void update() {
        if (fadeTick < FADE_DURATION) {
            fadeTick++;
            return;
        }

        // Dupa fade, reveal randuri unul cate unul
        if (rowReveal <= levelLabels.length) {
            rowTimer++;
            if (rowTimer >= 18) {
                rowTimer = 0;
                rowReveal++;
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fundal gradient inchis
        GradientPaint gp = new GradientPaint(
                0, 0, new Color(5, 3, 18),
                0, Game.HEIGHT, new Color(15, 8, 40)
        );
        g2.setPaint(gp);
        g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        // Stele decorative
        drawStars(g2);

        float fadeAlpha = Math.min(1f, (float) fadeTick / FADE_DURATION);

        // Titlu principal
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeAlpha));
        g2.setFont(new Font("Arial", Font.BOLD, 42));
        g2.setColor(new Color(220, 180, 255));
        String title = "AVENTURA S-A INCHEIAT!";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, Game.WIDTH / 2 - tw / 2, 90);

        g2.setFont(new Font("Arial", Font.PLAIN, 18));
        g2.setColor(new Color(160, 130, 210));
        String sub = "Lich a fost invins. Lumea e salvata!";
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, Game.WIDTH / 2 - sw / 2, 122);

        if (fadeTick < FADE_DURATION) {
            // Fade overlay
            float blackAlpha = 1f - fadeAlpha;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, blackAlpha));
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            return;
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // ── Header tabel ──
        drawTableHeader(g2);

        // ── Randuri nivel ──
        for (int i = 0; i < Math.min(rowReveal, levelLabels.length); i++) {
            float rowAlpha = (rowReveal == i + 1) ? Math.min(1f, rowTimer / 10f) : 1f;
            drawRow(g2, i, rowAlpha);
        }

        // ── Total + MVP (apar dupa toate randurile) ──
        if (rowReveal > levelLabels.length) {
            drawTotalsAndMVP(g2);
            drawExitHint(g2);
        }
    }

    private void drawTableHeader(Graphics2D g2) {
        int hx = TABLE_X;
        int hy = TABLE_Y;
        int hw = TABLE_W;

        // Fundal header
        g2.setColor(new Color(60, 30, 120, 200));
        g2.fillRoundRect(hx, hy, hw, 44, 10, 10);
        g2.setColor(new Color(140, 80, 255));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(hx, hy, hw, 44, 10, 10);

        g2.setFont(new Font("Monospaced", Font.BOLD, 15));
        g2.setColor(new Color(220, 200, 255));
        g2.drawString("NIVEL",           hx + 24,          hy + 28);
        g2.setColor(new Color(120, 220, 255));
        g2.drawString("FINN",            hx + hw/2 - 80,   hy + 28);
        g2.setColor(new Color(255, 200, 100));
        g2.drawString("JAKE",            hx + hw/2 + 40,   hy + 28);
        g2.setColor(new Color(180, 255, 180));
        g2.drawString("TOTAL",           hx + hw - 90,     hy + 28);
    }

    private void drawRow(Graphics2D g2, int i, float alpha) {
        int rx = TABLE_X;
        int ry = TABLE_Y + 50 + i * ROW_H;
        int rw = TABLE_W;

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Alternare culori randuri
        Color rowBg = (i % 2 == 0)
                ? new Color(25, 15, 55, 180)
                : new Color(35, 20, 70, 180);
        g2.setColor(rowBg);
        g2.fillRoundRect(rx, ry, rw, ROW_H - 4, 8, 8);
        g2.setColor(new Color(70, 45, 130, 120));
        g2.setStroke(new BasicStroke(1));
        g2.drawRoundRect(rx, ry, rw, ROW_H - 4, 8, 8);

        // Nivel label
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(new Color(200, 180, 240));
        g2.drawString(levelLabels[i], rx + 24, ry + 32);

        // Finn kills
        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        g2.setColor(new Color(120, 220, 255));
        String fk = String.valueOf(finnRows[i]);
        int fkw = g2.getFontMetrics().stringWidth(fk);
        g2.drawString(fk, rx + rw/2 - 80 - fkw/2 + 20, ry + 34);

        // Jake kills
        g2.setColor(new Color(255, 200, 100));
        String jk = String.valueOf(jakeRows[i]);
        int jkw = g2.getFontMetrics().stringWidth(jk);
        g2.drawString(jk, rx + rw/2 + 40 - jkw/2 + 20, ry + 34);

        // Total row
        g2.setColor(new Color(180, 255, 180));
        String tot = String.valueOf(finnRows[i] + jakeRows[i]);
        int totw = g2.getFontMetrics().stringWidth(tot);
        g2.drawString(tot, rx + rw - 90 - totw/2 + 20, ry + 34);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }

    private void drawTotalsAndMVP(Graphics2D g2) {
        int ty = TABLE_Y + 50 + levelLabels.length * ROW_H + 10;
        int tx = TABLE_X;
        int tw = TABLE_W;

        // Linie separator
        g2.setColor(new Color(120, 80, 200, 180));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(tx + 10, ty, tx + tw - 10, ty);

        // Rand total
        g2.setColor(new Color(40, 20, 90, 220));
        g2.fillRoundRect(tx, ty + 6, tw, 50, 10, 10);
        g2.setColor(new Color(160, 100, 255));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(tx, ty + 6, tw, 50, 10, 10);

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        g2.setColor(new Color(230, 210, 255));
        g2.drawString("TOTAL", tx + 24, ty + 38);

        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        g2.setColor(new Color(120, 220, 255));
        String ft = String.valueOf(totalFinn);
        int ftw = g2.getFontMetrics().stringWidth(ft);
        g2.drawString(ft, tx + tw/2 - 80 - ftw/2 + 20, ty + 40);

        g2.setColor(new Color(255, 200, 100));
        String jt = String.valueOf(totalJake);
        int jtw = g2.getFontMetrics().stringWidth(jt);
        g2.drawString(jt, tx + tw/2 + 40 - jtw/2 + 20, ty + 40);

        g2.setColor(new Color(180, 255, 180));
        String tt = String.valueOf(totalFinn + totalJake);
        int ttw = g2.getFontMetrics().stringWidth(tt);
        g2.drawString(tt, tx + tw - 90 - ttw/2 + 20, ty + 40);

        // Coins totale
        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(new Color(255, 215, 0));
        g2.drawString("Coins colectate:", tx + 24, ty + 68);
        g2.setFont(new Font("Monospaced", Font.BOLD, 20));
        g2.setColor(new Color(255, 215, 0));
        String fc = String.valueOf(finnCoinsTotal);
        int fcw = g2.getFontMetrics().stringWidth(fc);
        g2.drawString(fc, tx + tw/2 - 80 - fcw/2 + 20, ty + 68);
        String jc = String.valueOf(jakeCoinsTotal);
        int jcw = g2.getFontMetrics().stringWidth(jc);
        g2.drawString(jc, tx + tw/2 + 40 - jcw/2 + 20, ty + 68);

        // MVP box
        int mvpY = ty + 90;
        g2.setColor(new Color(80, 40, 20, 200));
        g2.fillRoundRect(tx + tw/2 - 150, mvpY, 300, 52, 14, 14);
        g2.setColor(new Color(255, 200, 50));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(tx + tw/2 - 150, mvpY, 300, 52, 14, 14);

        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.setColor(new Color(255, 220, 100));
        String mvpLabel = "★  MVP: " + mvp + "  ★";
        int mlw = g2.getFontMetrics().stringWidth(mvpLabel);
        g2.drawString(mvpLabel, tx + tw/2 - mlw/2, mvpY + 33);
    }

    private void drawExitHint(Graphics2D g2) {
        g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g2.setColor(new Color(140, 120, 180));
        String hint = "Apasa ENTER sau SPACE pentru a reveni la meniu";
        int hw = g2.getFontMetrics().stringWidth(hint);
        g2.drawString(hint, Game.WIDTH / 2 - hw / 2, Game.HEIGHT - 28);
    }

    private void drawStars(Graphics2D g2) {
        // Stele statice decorative bazate pe pozitii fixe
        int[][] stars = {
                {80,40},{200,90},{350,30},{500,70},{700,20},{900,55},{1100,35},{1200,80},
                {150,680},{400,690},{600,700},{850,685},{1050,695},{1180,670},
                {50,300},{1230,400},{30,500},{1250,200}
        };
        g2.setColor(new Color(200, 180, 255, 120));
        for (int[] s : stars) {
            int size = (s[0] + s[1]) % 3 == 0 ? 3 : 2;
            g2.fillOval(s[0], s[1], size, size);
        }
    }

    @Override
    public void handleInput(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED) return;
        if (rowReveal <= levelLabels.length) return; // asteapta sa se termine animatia

        int k = e.getKeyCode();
        if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_ESCAPE) {
            KillTracker.reset(); // reseteaza contoarele pentru urmatoarea sesiune
            game.setCurrentState(new MenuState(game));
        }
    }

    @Override
    public void handleMouseClick(int mx, int my) {
        if (rowReveal <= levelLabels.length) return;
        KillTracker.reset();
        game.setCurrentState(new MenuState(game));
    }
}
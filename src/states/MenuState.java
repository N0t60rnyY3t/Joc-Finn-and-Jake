package states;

import graphics.Assets;
import main.AudioManager;
import main.Game;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class MenuState extends State {
    private Rectangle[] btnBounds;
    private BufferedImage background;
    private Font titleFont;
    private Font subtitleFont;
    private final Rectangle leaderboardBtn = new Rectangle(Game.WIDTH - 200, 20, 170, 40); // NOU


    public MenuState(Game game) {
        super(game);

        try {
            titleFont = Font.createFont(Font.TRUETYPE_FONT,
                            getClass().getResourceAsStream("/fonts/AdventureTimeLogo.ttf"))
                    .deriveFont(60f);
        } catch (Exception e) {
            titleFont = new Font("Arial", Font.BOLD, 60);
        }

        subtitleFont = new Font("Arial", Font.BOLD, 20);
        background = Assets.menuBackground;

        AudioManager.getInstance().playMusic("menu");

        btnBounds = new Rectangle[]{
                new Rectangle(580, 250, 130, 40),  // Play
                new Rectangle(560, 330, 180, 40),  // Levels
                new Rectangle(540, 410, 200, 40),  // Settings
                new Rectangle(580, 490, 120, 40),  // Load
                new Rectangle(580, 580, 120, 40),  // Exit
        };
    }

    @Override
    public void update() {
    }

    @Override
    public void draw(Graphics g) {
        g.drawImage(Assets.menuBackground, 0, 0, 1280, 720, null);

        g.setFont(titleFont);
        FontMetrics fm = g.getFontMetrics(titleFont);
        String text = "Finn and Jake";
        int x = (Game.WIDTH - fm.stringWidth(text)) / 2;
        g.setColor(Color.BLACK);
        g.drawString(text, x, 150);

        g.setFont(subtitleFont);
        FontMetrics fm2 = g.getFontMetrics(subtitleFont);
        String text2 = "A crazy adventure to begin...";
        int x2 = (Game.WIDTH - fm2.stringWidth(text2)) / 2;
        g.setColor(Color.BLACK);
        g.drawString(text2, x2, 200);

        g.drawImage(Assets.btnPlay, 495, 140, 300, 300, null);
        g.drawImage(Assets.btnLevels, 495, 200, 300, 300, null);
        g.drawImage(Assets.btnSettings, 490, 300, 300, 300, null);
        g.drawImage(Assets.btnLoad, 490, 360, 300, 300, null);
        g.drawImage(Assets.btnExit, 490, 470, 300, 300, null);


        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(100, 60, 30, 220));
        g2.fillRoundRect(leaderboardBtn.x, leaderboardBtn.y, leaderboardBtn.width, leaderboardBtn.height, 10, 10);
        g2.setColor(new Color(160, 100, 50));
        g2.drawRoundRect(leaderboardBtn.x, leaderboardBtn.y, leaderboardBtn.width, leaderboardBtn.height, 10, 10);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        String lbText = "Top Scoruri";
        FontMetrics lbfm = g2.getFontMetrics();
        int lbw = lbfm.stringWidth(lbText);
        g2.drawString(lbText, leaderboardBtn.x + leaderboardBtn.width / 2 - lbw / 2, leaderboardBtn.y + 26);


    }

    @Override
    public void handleMouseMove(int mx, int my) {
        boolean onButton = false;
        for (Rectangle btn : btnBounds) if (btn.contains(mx, my)) onButton = true;
        if (leaderboardBtn.contains(mx, my)) onButton = true;
        game.getCanvas().setCursor(onButton ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
    }

    @Override
    public void handleInput(KeyEvent e) {
    }

    @Override
    public void handleMouseClick(int mx, int my) {
        if (btnBounds[0].contains(mx, my)) {
            game.reset();
            game.setCurrentState(new GameState(game));
        }
        if (btnBounds[1].contains(mx, my)) {
            game.setCurrentState(new LevelSelectState(game));
        }
        if (btnBounds[2].contains(mx, my)) {
            game.setCurrentState(new SettingsState(game, this));
        }
        if (btnBounds[3].contains(mx, my)) {
            // Deschide popup Load — SlotSelectState face redirectionarea la nivelul corect
            game.setCurrentState(new SlotSelectState(game, SlotSelectState.Mode.LOAD, this));
        }
        if (btnBounds[4].contains(mx, my)) System.exit(0);

        if (leaderboardBtn.contains(mx, my)) {
            game.setCurrentState(new LeaderboardState(game, this));
        }
    }
}
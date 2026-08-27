package states;

import main.Game;
import map.Level1_2;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class DeathState extends State {

    private Rectangle btnRetry, btnExit;
    private BufferedImage youDiedImg;

    // retine de pe ce nivel a murit, pentru retry corect
    private final String fromLevel;

    public DeathState(Game game, String fromLevel) {
        super(game);
        this.fromLevel = fromLevel;

        youDiedImg = graphics.ImageLoader.loadImage("/ui/you_died.png");

        main.AudioManager.getInstance().stopMusic();
        main.AudioManager.getInstance().playSFX("death");

        int centerX = Game.WIDTH / 2 - 100;
        btnRetry = new Rectangle(centerX, 450, 200, 50);
        btnExit  = new Rectangle(centerX, 530, 200, 50);
    }

    // constructor implicit - vine din Level1_1
    public DeathState(Game game) {
        this(game, "Level1_1");
    }

    @Override
    public void update() {}

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        if (youDiedImg != null) {
            int imgW = 600, imgH = 300;
            g.drawImage(youDiedImg,
                    (Game.WIDTH - imgW) / 2,
                    (Game.HEIGHT - imgH) / 2 - 80,
                    imgW, imgH, null);
        }

        drawButton(g, btnRetry, "Retry");
        drawButton(g, btnExit,  "Exit");
    }

    private void drawButton(Graphics g, Rectangle btn, String text) {
        g.setColor(new Color(15, 80, 0));
        g.fillRect(btn.x, btn.y, btn.width, btn.height);
        g.setColor(Color.WHITE);
        g.drawRect(btn.x, btn.y, btn.width, btn.height);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text,
                btn.x + (btn.width  - fm.stringWidth(text)) / 2,
                btn.y + (btn.height + fm.getAscent())        / 2 - 3);
    }

    @Override
    public void handleInput(KeyEvent e) {}

    @Override
    public void handleMouseClick(int mx, int my) {
        // Daca apasa EXIT
        if (btnExit.contains(mx, my)) {
            game.setCurrentState(new MenuState(game));
            return;
        }

        // Daca apasa RETRY
        if (btnRetry.contains(mx, my)) {
            // Resetam scorul la retry
            main.KillTracker.reset();

            // REGULA HARDCORE MODE: Daca moare pe Hardcore, jocul se reseteaza complet de la Level 1-1!
            if (main.Game.hardcoreMode) {
                game.reset();
                game.setCurrentState(new GameState(game));
                return;
            }

            // Daca nu e pe Hardcore, incarcam nivelul curent de pe care a murit
            game.reset(); // Reseteaza pozitiile/vietile caracterelor

            if (fromLevel == null) {
                game.setCurrentState(new GameState(game));
                return;
            }

            switch (fromLevel) {
                case "Level1_1":
                default:
                    game.setCurrentState(new GameState(game));
                    break;
                case "Level1_2":
                    game.setCurrentState(new map.Level1_2(game));
                    break;
                case "Level1_3":
                    game.setCurrentState(new map.Level1_3(game));
                    break;
                case "Level2_1":
                    game.setCurrentState(new map.Level2_1(game));
                    break;
                case "Level2_2":
                    game.setCurrentState(new map.Level2_2(game));
                    break;
            }
        }
    }
}
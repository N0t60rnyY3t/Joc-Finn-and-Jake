package states;

import main.Game;
import map.Level1_2;
import java.awt.*;

public class LoadingState extends State {
    private String nextLevelName;
    private int timer = 0;
    private final int LOADING_TIME = 120;

    public LoadingState(Game game, String nextLevelName) {
        super(game);
        this.nextLevelName = nextLevelName;
    }

    @Override
    public void update() {
        timer++;

        if (timer >= LOADING_TIME) {
            if (nextLevelName.equals("Nivelul 2")) {
                game.setCurrentState(new Level1_2(game));
            }
            // === ADĂUGAT PENTRU TRECEREA SPRE LEVEL 1_3 ===
            else if (nextLevelName.equals("Nivelul 3")) {
                game.setCurrentState(new map.Level1_3(game));
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 28));

        String mainText = "LOADING " + nextLevelName.toUpperCase() + "...";
        int textWidth = g.getFontMetrics().stringWidth(mainText);

        g.drawString(mainText, (Game.WIDTH / 2) - (textWidth / 2), Game.HEIGHT / 2);

        int barWidth = 300;
        int barHeight = 20;
        int barX = (Game.WIDTH / 2) - (barWidth / 2);
        int barY = (Game.HEIGHT / 2) + 50;

        g.drawRect(barX, barY, barWidth, barHeight);

        int progress = (int) (( (double) timer / LOADING_TIME) * barWidth);
        g.fillRect(barX + 2, barY + 2, progress - 4, barHeight - 4);

        g.setFont(new Font("Arial", Font.ITALIC, 14));
        g.drawString("Pregatim aventurile lui Finn si Jake...", barX, barY + 50);
    }

    @Override
    public void handleInput(java.awt.event.KeyEvent e) {
    }
}
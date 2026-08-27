package map;

import graphics.Assets;
import main.Game;
import states.GameState;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Level2_2_Loading extends GameState {

    private long startTime;

    public Level2_2_Loading(Game game) {
        super(game);
        startTime = System.currentTimeMillis();

        initLevel(); // <- aici construiești noul nivel
    }

    private void initLevel() {
        // AICI pui tot nivelul nou:
        // tileMap nou
        // player spawn
        // portal nou etc
    }

    @Override
    public void update() {

        long t = System.currentTimeMillis() - startTime;

        // după 2 secunde intră în nivelul real
        if (t > 2000) {
            game.setCurrentState(new Level2_2(game));
        }
    }

    private void updateLevel() {
        // AICI logica reală a nivelului 2_2
    }

    @Override
    public void draw(Graphics g) {

        long t = System.currentTimeMillis() - startTime;

        // FUNDAL
        g.drawImage(
                Assets.bg_loadL2_2,
                0,
                0,
                Game.WIDTH,
                Game.HEIGHT,
                null
        );

        // LOADING SCREEN
        if (t < 2000) {

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));

            g.drawString(
                    "NIVELUL FINAL INCOMING!!!!!",
                    Game.WIDTH / 2 - 250,
                    Game.HEIGHT / 2 - 60
            );

            // background bar
            g.setColor(Color.DARK_GRAY);
            g.fillRoundRect(
                    Game.WIDTH / 2 - 200,
                    Game.HEIGHT / 2,
                    400,
                    30,
                    20,
                    20
            );

            // progres
            float progress = t / 2000f;

            // loading bar
            g.setColor(Color.RED);

            g.fillRoundRect(
                    Game.WIDTH / 2 - 200,
                    Game.HEIGHT / 2,
                    (int)(400 * progress),
                    30,
                    20,
                    20
            );

            return;
        }

    }

    private void drawLevel(Graphics g) {
        // AICI desenezi noul nivel
        // tiles, playeri, etc
    }

    @Override
    public void handleInput(KeyEvent e) {
        // input nou nivel
    }
}
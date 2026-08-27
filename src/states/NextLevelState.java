package states;

import main.Game;

import java.awt.*;
import java.awt.event.KeyEvent;

public class NextLevelState extends State {

    public NextLevelState(Game game) {
        super(game);
    }

    @Override
    public void update() { }

    @Override
    public void draw(Graphics g) {

        // fundal negru
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        // text alb
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("NEXT LEVEL", 500, 350);
    }

    @Override
    public void handleInput(KeyEvent e) { }
}
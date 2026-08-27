package states;

import main.Game;

import java.awt.*;
import java.awt.event.KeyEvent;

public class InventoryState extends State {

    private Rectangle backBtn;

    public InventoryState(Game game) {
        super(game);

        backBtn = new Rectangle(40, 40, 150, 50);
    }

    @Override
    public void update() { }

    @Override
    public void draw(Graphics g) {

        // fundal
        g.setColor(new Color(25,25,25));
        g.fillRect(0,0, Game.WIDTH, Game.HEIGHT);

        // titlu
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("INVENTORY", 450, 100);

        // sloturi inventar
        int startX = 300;
        int startY = 180;

        for(int row = 0; row < 3; row++) {

            for(int col = 0; col < 5; col++) {

                g.setColor(Color.GRAY);

                g.fillRect(
                        startX + col * 120,
                        startY + row * 120,
                        90,
                        90
                );
            }
        }

        // back button
        g.setColor(Color.RED);
        g.fillRect(backBtn.x, backBtn.y,
                backBtn.width, backBtn.height);

        g.setColor(Color.WHITE);
        g.drawString("BACK", 65, 75);
    }

    @Override
    public void handleInput(KeyEvent e) { }

    public void handleMouseClick(int mx, int my) {

        if(backBtn.contains(mx, my)) {

            game.setCurrentState(new GameState(game));
        }
    }

    public void handleMouseMove(int mx, int my) {

        if(backBtn.contains(mx, my)) {

            game.getCanvas().setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );
        }
        else {

            game.getCanvas().setCursor(
                    Cursor.getDefaultCursor()
            );
        }
    }
}
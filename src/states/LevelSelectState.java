package states;

import main.Game;
import map.Level1_2;
import map.Level1_3;
import map.Level2_1;
import map.Level2_2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class LevelSelectState extends State {

    private Rectangle[] levelBtns;

    private String[] levelNames = {
            "Level 1-1  |  Camera Alchimiei",
            "Level 1-2  |  The Skeleton's Death",
            "Level 1-3  |  Sala Tristetii",   // <-- nou
            "Level 2-1  |  Dungeon Intunecat",
            "Level 2-2  |  Boss Final Lich"
    };

    public LevelSelectState(Game game) {
        super(game);

        // In Hardcore nu folosim progresul persistent si nu permitem alegerea unui
        // nivel deja deblocat. Rularea poate incepe doar de la Level 1-1.
        if (Game.hardcoreMode) {
            Game.unlockedLevel = 1;
        } else {
            Game.unlockedLevel = new database.SaveManager().loadProgress();
        }

        levelBtns = new Rectangle[] {
                new Rectangle(350, 130, 600, 60),
                new Rectangle(350, 210, 600, 60),
                new Rectangle(350, 290, 600, 60),   // <-- nou
                new Rectangle(350, 370, 600, 60),
                new Rectangle(350, 450, 600, 60)
        };
    }

    @Override
    public void update() { }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 45));
        g.drawString("LEVEL SELECT", 420, 80);

        g.setFont(new Font("Arial", Font.BOLD, 28));

        for (int i = 0; i < levelBtns.length; i++) {
            Rectangle btn = levelBtns[i];

            if (isLevelAvailable(i + 1)) {
                g.setColor(Color.DARK_GRAY);
                g.fillRect(btn.x, btn.y, btn.width, btn.height);
                g.setColor(Color.WHITE);
                g.drawString(levelNames[i], btn.x + 20, btn.y + 40);
            } else {
                g.setColor(Color.GRAY);
                g.fillRect(btn.x, btn.y, btn.width, btn.height);
                g.setColor(Color.RED);
                g.drawString("LOCKED", btn.x + 240, btn.y + 40);
            }
        }
    }

    @Override
    public void handleInput(KeyEvent e) { }

    public void handleMouseClick(int mx, int my) {

        // LEVEL 1-1
        if (levelBtns[0].contains(mx, my) && isLevelAvailable(1)) {
            game.setCurrentState(new GameState(game));
        }

        // LEVEL 1-2
        if (levelBtns[1].contains(mx, my) && isLevelAvailable(2)) {
            game.setCurrentState(new Level1_2(game));
        }

        // LEVEL 1-3
        if (levelBtns[2].contains(mx, my) && isLevelAvailable(3)) {
            game.setCurrentState(new Level1_3(game));
        }

        // LEVEL 2-1
        if (levelBtns[3].contains(mx, my) && isLevelAvailable(4)) {
            game.setCurrentState(new Level2_1(game));
        }

        // LEVEL 2-2
        if (levelBtns[4].contains(mx, my) && isLevelAvailable(5)) {
            game.setCurrentState(new Level2_2(game));
        }
    }

    public void handleMouseMove(int mx, int my) {
        boolean hover = false;

        for (int i = 0; i < levelBtns.length; i++) {
            if (levelBtns[i].contains(mx, my) && isLevelAvailable(i + 1)) {
                hover = true;
                break;
            }
        }

        game.getCanvas().setCursor(hover
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
    }

    private boolean isLevelAvailable(int level) {
        return (!Game.hardcoreMode && level <= Game.unlockedLevel)
                || (Game.hardcoreMode && level == 1);
    }
}

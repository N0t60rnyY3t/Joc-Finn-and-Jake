package states;

import graphics.Assets;
import main.Game;
import map.Level1_2;

import java.awt.*;
import java.awt.event.KeyEvent;

public class PauseState extends State {

    private State previousState;
    private Rectangle btnRetry, btnResume, btnLevels, btnSettings, btnExit;
    private int scrollX, scrollY, scrollW, scrollH;

    public PauseState(Game game, State previousState) {
        super(game);
        this.previousState = previousState;

        // Opreste miscarea jucatorilor la pauza
        game.getFinn().resetFootstep();
        game.getJake().resetFootstep();

        this.scrollW = 450;
        this.scrollH = 600;
        this.scrollX = (Game.WIDTH  - scrollW) / 2;
        this.scrollY = (Game.HEIGHT - scrollH) / 2;

        int centerX = scrollX + scrollW / 2;

        // Coordonate butoane (versiunea ei - mai bine pozitionate)
        btnResume   = new Rectangle(centerX - 140, 180, 280, 50);
        btnRetry    = new Rectangle(centerX - 140, 270, 280, 50);
        btnLevels   = new Rectangle(centerX - 180, 350, 360, 50);
        btnSettings = new Rectangle(centerX - 180, 420, 360, 50);
        btnExit     = new Rectangle(centerX - 180, 500, 360, 50);

        // Când se deschide meniul de pauză, oprim muzica nivelului și punem muzica de meniu
        main.AudioManager.getInstance().stopMusic();
        main.AudioManager.getInstance().playMusic("menu");
    }

    @Override
    public void update() {}

    @Override
    public void draw(Graphics g) {
        // Deseneaza starea anterioara in fundal (blur vizual)
        if (previousState != null) previousState.draw(g);

        g.setColor(new Color(0, 0, 0, 130));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        g.drawImage(Assets.pauseBackground, scrollX,       scrollY,       scrollW,           scrollH,           null);
        g.drawImage(Assets.btnContinue,     btnResume.x,   160,           btnResume.width,   90,                null);
        g.drawImage(Assets.btnRetry,        btnRetry.x,    260,           btnRetry.width,    90,                null);
        g.drawImage(Assets.btnLevels,       btnLevels.x,   260,           btnLevels.width,   240,               null);
        g.drawImage(Assets.btnSettings,     btnSettings.x, 350,           btnSettings.width, 240,               null);
        g.drawImage(Assets.btnExitPixel,    btnExit.x,     420,           btnExit.width,     240,               null);
    }

    @Override
    public void handleInput(KeyEvent e) {
        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            game.getFinn().resetFootstep();
            game.getJake().resetFootstep();

            resumeLevelMusic();

            game.setCurrentState(previousState);
        }
    }

    @Override
    public void handleMouseClick(int mx, int my) {
        if (btnResume.contains(mx, my)) {
            game.getFinn().resetFootstep();
            game.getJake().resetFootstep();

            resumeLevelMusic();

            game.setCurrentState(previousState);
            return;
        }

        if (btnRetry.contains(mx, my)) {
            game.reset();

            try {
                // Obținem clasa nivelului actual
                Class<?> clazz = previousState.getClass();

                // Creăm o nouă instanță folosind constructorul care primește 'Game'
                Object newLevel = clazz.getConstructor(Game.class).newInstance(game);

                // Setăm starea nouă
                game.setCurrentState((State) newLevel);

            } catch (Exception e) {
                System.err.println("Eroare la reîncărcarea nivelului: " + e.getMessage());
                e.printStackTrace();
                // Fallback: dacă ceva nu merge, trimite la meniu să nu crape jocul
                game.setCurrentState(new MenuState(game));
            }
            return;
        }

        if (btnLevels.contains(mx, my)) {
            game.setCurrentState(new LevelSelectState(game));
            return;
        }

        if (btnSettings.contains(mx, my)) {
            game.setCurrentState(new SettingsState(game, this));
            return;
        }

        if (btnExit.contains(mx, my)) {
            System.exit(0);
        }
    }

    // util pentru MouseInput - cursor hand pe butoane
    public boolean isHoveringButton(int mx, int my) {
        return btnResume.contains(mx, my)   ||
                btnRetry.contains(mx, my)    ||
                btnLevels.contains(mx, my)   ||
                btnSettings.contains(mx, my) ||
                btnExit.contains(mx, my);
    }

    /**
     * Metodă ajutătoare care oprește muzica de meniu și repornește
     * melodia corespunzătoare fiecărui nivel în care ne întoarcem.
     */
    private void resumeLevelMusic() {
        main.AudioManager.getInstance().stopMusic();

        if (previousState == null) return;

        if      (previousState instanceof map.Level2_2)  main.AudioManager.getInstance().playMusic("boss");
        else if (previousState instanceof map.Level2_1)  main.AudioManager.getInstance().playMusic("dark_room_horror");
        else if (previousState instanceof map.Level1_3)  main.AudioManager.getInstance().playMusic("miniboss");
        else if (previousState instanceof map.Level1_2)  main.AudioManager.getInstance().playMusic("dark_forest");
        else if (previousState instanceof GameState)     main.AudioManager.getInstance().playMusic("level1");
    }
}
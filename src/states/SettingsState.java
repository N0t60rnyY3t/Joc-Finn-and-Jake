package states;

import graphics.Assets;
import main.AudioManager;
import main.Game;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class SettingsState extends State {

    private Rectangle sliderBar;
    private Rectangle sliderKnob;

    private Rectangle musicBtn;
    private Rectangle hardcoreBtn;

    private Rectangle okBtn;
    private Rectangle cancelBtn;
    private State previousState;

    private int     tempVolume;
    private boolean tempMusic;
    private boolean tempHardcore;

    // Varianila noua pentru drag slider
    private boolean isDraggingSlider = false;

    private BufferedImage background;

    // constructor cu previousState - folosit din PauseState si MenuState
    public SettingsState(Game game, State previousState) {
        super(game);

        background       = Assets.settingsBackground;
        this.previousState = previousState;

        tempVolume   = Game.volume;
        tempMusic    = Game.musicOn;
        tempHardcore = Game.hardcoreMode;

        sliderBar  = new Rectangle(400, 230, 400, 10);
        sliderKnob = new Rectangle(400 + tempVolume * 4 - 10, 220, 20, 30);

        musicBtn    = new Rectangle(450, 280, 250, 50);
        hardcoreBtn = new Rectangle(450, 380, 250, 50);

        okBtn     = new Rectangle(420, 490, 150, 60);
        cancelBtn = new Rectangle(650, 490, 150, 60);
    }

    // constructor fara previousState - Cancel revine la MenuState
    public SettingsState(Game game) {
        this(game, new MenuState(game));
    }

    @Override
    public void update() { }

    @Override
    public void draw(Graphics g) {
        g.drawImage(Assets.settingsBackground, 0, 0, 1280, 720, null);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        g.drawString("SETTINGS", 450, 150);

        // Slider volum
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Volume: " + tempVolume, 450, 200);

        g.setColor(Color.GRAY);
        g.fillRect(sliderBar.x, sliderBar.y, sliderBar.width, sliderBar.height);
        g.setColor(Color.WHITE);
        g.fillRect(sliderKnob.x, sliderKnob.y, sliderKnob.width, sliderKnob.height);

        // Buton Music ON/OFF
        g.setColor(Color.DARK_GRAY);
        g.fillRect(musicBtn.x, musicBtn.y, musicBtn.width, musicBtn.height);
        g.setColor(Color.WHITE);
        g.drawString("Music: " + (tempMusic ? "ON" : "OFF"), 490, 315);

        // Buton Hardcore ON/OFF
        g.setColor(Color.DARK_GRAY);
        g.fillRect(hardcoreBtn.x, hardcoreBtn.y, hardcoreBtn.width, hardcoreBtn.height);
        g.setColor(Color.WHITE);
        g.drawString("Hardcore: " + (tempHardcore ? "ON" : "OFF"), 470, 415);

        // Buton OK
        g.setColor(new Color(0x7f5539));
        g.fillRect(okBtn.x, okBtn.y, okBtn.width, okBtn.height);
        g.setColor(Color.BLACK);
        g.drawString("OK", 470, 530);

        // Buton Cancel
        g.setColor(new Color(0x774936));
        g.fillRect(cancelBtn.x, cancelBtn.y, cancelBtn.width, cancelBtn.height);
        g.setColor(Color.BLACK);
        g.drawString("Cancel", 675, 530);
    }

    @Override
    public void handleInput(KeyEvent e) { }

    @Override
    public void handleMouseClick(int mx, int my) {

        if (musicBtn.contains(mx, my)) {
            tempMusic = !tempMusic;
            // Modifică starea temp în timp real pentru feedback audio rapid
            AudioManager.getInstance().setMuted(!tempMusic);
        }

        if (hardcoreBtn.contains(mx, my)) {
            tempHardcore = !tempHardcore;
        }

        if (okBtn.contains(mx, my)) {
            // Aplica setarile global
            Game.volume      = tempVolume;
            Game.musicOn     = tempMusic;
            Game.hardcoreMode = tempHardcore;

            // Aplica volumul final confirmat
            float vol = tempVolume / 100f;
            AudioManager.getInstance().setMusicVolume(vol);
            AudioManager.getInstance().setSFXVolume(vol);
            AudioManager.getInstance().setMuted(!tempMusic);

            game.setCurrentState(previousState);
        }

        if (cancelBtn.contains(mx, my)) {
            // Dacă dăm cancel, resetăm AudioManager la valorile globale inițiale din clasa Game
            AudioManager.getInstance().setMusicVolume(Game.volume / 100f);
            AudioManager.getInstance().setSFXVolume(Game.volume / 100f);
            AudioManager.getInstance().setMuted(!Game.musicOn);

            game.setCurrentState(previousState);
        }

        // Click direct pe bară (mută slider-ul instantaneu la acea poziție)
        if (sliderBar.contains(mx, my) && !sliderKnob.contains(mx, my)) {
            updateVolumeFromMouse(mx);
        }
    }

    // ── METODE NOI PENTRU LOGICA DE DRAG (TRAGERE CU MOUSE-UL) ──

    public void handleMousePressed(int mx, int my) {
        // Dacă utilizatorul apasă click pe butonul alb sau pe bară, activăm dragging-ul
        if (sliderKnob.contains(mx, my) || sliderBar.contains(mx, my)) {
            isDraggingSlider = true;
            updateVolumeFromMouse(mx);
        }
    }

    public void handleMouseReleased(int mx, int my) {
        // Oprim dragging-ul când se eliberează click-ul
        isDraggingSlider = false;
    }

    public void handleMouseDrag(int mx, int my) {
        // Dacă suntem în mod drag, actualizăm continuu poziția barei și volumul audio
        if (isDraggingSlider) {
            updateVolumeFromMouse(mx);
        }
    }

    private void updateVolumeFromMouse(int mx) {
        // Calculăm valoarea tempVolume (0 - 100) pe baza poziției mouse-ului față de sliderBar
        tempVolume = (mx - sliderBar.x) / 4;

        // Limitare în caz că mouse-ul iese în afara barei în timp ce tragem
        if (tempVolume < 0)   tempVolume = 0;
        if (tempVolume > 100) tempVolume = 100;

        // Repoziționăm butonul alb (knob)
        sliderKnob.x = sliderBar.x + tempVolume * 4 - 10;

        // ── LIVE PREVIEW AUDIO ──
        // Modificăm volumul în timp real în timp ce tragem de bară ca utilizatorul să audă diferența!
        if (tempMusic) {
            float liveVol = tempVolume / 100f;
            AudioManager.getInstance().setMusicVolume(liveVol);
            AudioManager.getInstance().setSFXVolume(liveVol);
        }
    }

    @Override
    public void handleMouseMove(int mx, int my) {
        boolean hover = musicBtn.contains(mx, my)    ||
                hardcoreBtn.contains(mx, my) ||
                okBtn.contains(mx, my)       ||
                cancelBtn.contains(mx, my)   ||
                sliderKnob.contains(mx, my)  ||
                sliderBar.contains(mx, my);

        game.getCanvas().setCursor(hover
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
    }
}
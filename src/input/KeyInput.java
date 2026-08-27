package input;

import main.Game;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class KeyInput extends KeyAdapter {
    private Game game;
    private boolean[] keys = new boolean[256]; // Array pentru a reține starea tastelor

    public KeyInput(Game game) {
        this.game = game;
    }

    public boolean isKeyPressed(int keyCode) {
        if (keyCode < 0 || keyCode >= keys.length) return false;
        return keys[keyCode];
    }

    @Override
    public void keyPressed(KeyEvent e) {
        System.out.println("[KeyInput] keyPressed: " + e.getKeyCode()
                + " | state: " + game.getCurrentState().getClass().getSimpleName());
        if (e.getKeyCode() < keys.length) keys[e.getKeyCode()] = true;
        if (e.getKeyCode() == KeyEvent.VK_F11) {
            game.getGameWindow().toggleFullscreen();
            return;
        }
        if (game.getCurrentState() != null) game.getCurrentState().handleInput(e);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() < keys.length) keys[e.getKeyCode()] = false;
        if (game.getCurrentState() != null) game.getCurrentState().handleInput(e);
    }


}
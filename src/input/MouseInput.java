package input;

import main.Game;
import states.State;
import states.SettingsState; // Import pentru a putea verifica instanța

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MouseInput extends MouseAdapter {
    private Game game;
    private int mouseX, mouseY;

    public MouseInput(Game game) {
        this.game = game;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        State currentState = game.getCurrentState();
        if (currentState != null) {
            int[] mapped = mapToGame(e.getX(), e.getY());

            // ── NOU: Trimitem evenimentul de presare către SettingsState pentru slider ──
            if (currentState instanceof SettingsState) {
                ((SettingsState) currentState).handleMousePressed(mapped[0], mapped[1]);
            }

            // Păstrăm și logica de click normal existentă
            currentState.handleMouseClick(mapped[0], mapped[1]);
        }
    }

    // ── NOU: Ascultăm când utilizatorul eliberează click-ul (oprim dragging-ul) ──
    @Override
    public void mouseReleased(MouseEvent e) {
        State currentState = game.getCurrentState();
        if (currentState instanceof SettingsState) {
            int[] mapped = mapToGame(e.getX(), e.getY());
            ((SettingsState) currentState).handleMouseReleased(mapped[0], mapped[1]);
        }
    }

    // ── NOU: Ascultăm când utilizatorul ține apăsat și mișcă mouse-ul (ajustează volumul) ──
    @Override
    public void mouseDragged(MouseEvent e) {
        int[] mapped = mapToGame(e.getX(), e.getY());
        mouseX = mapped[0];
        mouseY = mapped[1];

        State currentState = game.getCurrentState();
        if (currentState instanceof SettingsState) {
            ((SettingsState) currentState).handleMouseDrag(mouseX, mouseY);
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        int[] mapped = mapToGame(e.getX(), e.getY());
        mouseX = mapped[0];
        mouseY = mapped[1];
        State currentState = game.getCurrentState();

        // Trimitem mouseMoved catre orice state care il implementeaza
        if (currentState instanceof states.MenuState) {
            ((states.MenuState) currentState).handleMouseMove(mouseX, mouseY);
        } else if (currentState instanceof states.SettingsState) {
            ((states.SettingsState) currentState).handleMouseMove(mouseX, mouseY);
        } else if (currentState instanceof states.SlotSelectState) {
            ((states.SlotSelectState) currentState).handleMouseMove(mouseX, mouseY);
        } else if (currentState instanceof states.PauseState) {
            ((states.PauseState) currentState).handleMouseMove(mouseX, mouseY);
        }
    }

    private int[] mapToGame(int screenX, int screenY) {
        int pw = game.getCanvas().getWidth();
        int ph = game.getCanvas().getHeight();

        int drawW, drawH, drawX, drawY;
        if ((float) pw / ph > (float) Game.WIDTH / Game.HEIGHT) {
            drawH = ph;
            drawW = drawH * Game.WIDTH / Game.HEIGHT;
        } else {
            drawW = pw;
            drawH = drawW * Game.HEIGHT / Game.WIDTH;
        }
        drawX = (pw - drawW) / 2;
        drawY = (ph - drawH) / 2;

        int gameX = (int) ((screenX - drawX) * Game.WIDTH  / (float) drawW);
        int gameY = (int) ((screenY - drawY) * Game.HEIGHT / (float) drawH);

        // Limităm coordonatele în interiorul rezoluției logice a jocului pentru siguranță
        if (gameX < 0) gameX = 0;
        if (gameX > Game.WIDTH) gameX = Game.WIDTH;
        if (gameY < 0) gameY = 0;
        if (gameY > Game.HEIGHT) gameY = Game.HEIGHT;

        return new int[]{ gameX, gameY };
    }

}
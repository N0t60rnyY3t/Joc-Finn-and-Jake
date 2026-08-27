package states;

import database.SaveManager;
import database.SaveData;
import main.Game;
import java.awt.*;
import java.awt.event.KeyEvent;

public abstract class State {
    protected Game game;
    // Cream un singur SaveManager pe care toate stările îl pot folosi
    protected static final SaveManager saveManager = new SaveManager();

    public State(Game game) {
        this.game = game;
    }

    // Metodă nouă pentru a gestiona salvările automat (F5 QuickSave, F6 Load Menu)
    public void handleSaveLoadKeys(KeyEvent e) {
        if (e.getID() == KeyEvent.KEY_PRESSED) {
            if (e.getKeyCode() == KeyEvent.VK_F5) {
                // Ищем свободный слот (1, 2 или 3)
                int freeSlot = saveManager.getNextFreeSlot();

                if (freeSlot != -1) {
                    // 1. Есть свободный слот — сохраняем прямо в него
                    saveCurrentGame(freeSlot);
                } else {
                    // 2. Все слоты заняты — открываем UI-меню с предупреждением
                    SlotSelectState slotState = new SlotSelectState(game, SlotSelectState.Mode.SAVE, this);
                    slotState.setStatus("Toate sloturile sunt pline! Selectează slotul pentru suprascriere.");
                    game.setCurrentState(slotState);
                }
            } else if (e.getKeyCode() == KeyEvent.VK_F6) {
                // F6 открывает меню выбора слота для загрузки
                SlotSelectState slotState = new SlotSelectState(game, SlotSelectState.Mode.LOAD, this);
                game.setCurrentState(slotState);
            }
        }
    }

    // modificat in sapt 13: Metodele au acum corp gol implicit, nu mai sunt abstracte ──
    // Astfel, meniurile nu mai sunt obligate să le implementeze și scapi de erori!
    public void saveCurrentGame(int slot) {
        // Implementare implicită goală pentru ecrane/meniuri
    }

    public void loadCurrentGame(int slot) {
        // Implementare implicită goală pentru ecrane/meniuri
    }

    public abstract void update();
    public abstract void draw(Graphics g);
    public abstract void handleInput(KeyEvent e);

    public void handleMouseClick(int x, int y) {}

    public void handleMouseMove(int x, int y) {}
}
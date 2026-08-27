package states;

import database.SaveData;
import database.SaveManager;
import main.Game;

import java.awt.*;
import java.awt.Cursor;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * SlotSelectState — popup pixel-art cu 3 sloturi de save/load.
 *
 * Mod SAVE:
 *   - Afișează cele 3 sloturi (ocupate sau goale)
 *   - Dacă slotul e ocupat → cere confirmare "Suprascrii? [Y/N]"
 *   - Dacă e gol → salvează imediat
 *
 * Mod LOAD:
 *   - Afișează cele 3 sloturi
 *   - Dacă slotul e gol → mesaj "Slot gol"
 *   - Dacă e ocupat → încarcă și face redirect la nivelul corect
 *     (prin CrossLevelLoadingState dacă e alt nivel)
 */
public class SlotSelectState extends State {

    public enum Mode { SAVE, LOAD }

    private static final int SLOTS      = 3;
    private static final int POPUP_W    = 520;
    private static final int POPUP_H    = 420;
    private static final int SLOT_H     = 80;
    private static final int SLOT_GAP   = 14;

    private final Mode   mode;
    private final State  returnState;   // starea din care s-a deschis popup-ul

    private final SaveManager    saveManager = new SaveManager();
    private final List<SaveData> slotData;   // date curente din DB (null = slot gol)

    private int  selectedSlot   = -1;   // 0-based, -1 = nimic selectat
    private int  hoveredSlot    = -1;   // slot peste care e mouse-ul
    private boolean confirmMode = false; // asteapta Y/N pentru suprascriere

    // Coordonate popup
    private final int popupX, popupY;

    // Rectangles pentru cele 3 sloturi
    private final Rectangle[] slotRects = new Rectangle[SLOTS];

    // Mesaj temporar (slot gol, eroare etc.)
    private String  statusMsg   = "";
    private int     statusTimer = 0;

    public SlotSelectState(Game game, Mode mode, State returnState) {
        super(game);
        this.mode        = mode;
        this.returnState = returnState;

        this.popupX = (Game.WIDTH  - POPUP_W) / 2;
        this.popupY = (Game.HEIGHT - POPUP_H) / 2;

        // Construim slotRects
        int slotX = popupX + 30;
        int slotY = popupY + 100;
        for (int i = 0; i < SLOTS; i++) {
            slotRects[i] = new Rectangle(slotX, slotY + i * (SLOT_H + SLOT_GAP), POPUP_W - 60, SLOT_H);
        }

        // Citim toate save-urile o singura data
        List<SaveData> all = saveManager.loadAllSaves();
        slotData = new java.util.ArrayList<>();
        for (int i = 0; i < SLOTS; i++) slotData.add(null);
        for (SaveData sd : all) {
            int idx = sd.getSlot() - 1;
            if (idx >= 0 && idx < SLOTS) slotData.set(idx, sd);
        }
    }

    @Override
    public void update() {
        if (statusTimer > 0) statusTimer--;
    }

    @Override
    public void draw(Graphics g) {
        // Desenam starea din spate
        if (returnState != null) returnState.draw(g);

        // Overlay semi-transparent
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // ── Fundal popup ──
        // Umbra
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(popupX + 6, popupY + 6, POPUP_W, POPUP_H, 18, 18);
        // Corp principal
        g2.setColor(new Color(18, 12, 40));
        g2.fillRoundRect(popupX, popupY, POPUP_W, POPUP_H, 18, 18);
        // Border pixel-art (gradient dublu)
        g2.setStroke(new BasicStroke(3));
        g2.setColor(new Color(120, 80, 220));
        g2.drawRoundRect(popupX, popupY, POPUP_W, POPUP_H, 18, 18);
        g2.setStroke(new BasicStroke(1));
        g2.setColor(new Color(80, 40, 140));
        g2.drawRoundRect(popupX + 4, popupY + 4, POPUP_W - 8, POPUP_H - 8, 14, 14);

        // ── Titlu ──
        String title = (mode == Mode.SAVE) ? "SALVEAZA JOC" : "INCARCA JOC";
        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        g2.setColor(new Color(200, 160, 255));
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, popupX + POPUP_W / 2 - tw / 2, popupY + 44);

        // Linie subtitlu
        g2.setColor(new Color(80, 50, 140));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(popupX + 20, popupY + 56, popupX + POPUP_W - 20, popupY + 56);

        // Hint navigare
        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(new Color(140, 120, 180));
        String nav = "↑↓ Navigare   ENTER Confirma   ESC Inchide";
        int nw = g2.getFontMetrics().stringWidth(nav);
        g2.drawString(nav, popupX + POPUP_W / 2 - nw / 2, popupY + 76);

        // ── Sloturi ──
        for (int i = 0; i < SLOTS; i++) {
            drawSlot(g2, i);
        }

        // ── Confirmare suprascriere ──
        if (confirmMode && selectedSlot >= 0) {
            drawConfirmOverlay(g2);
        }

        // ── Mesaj de status ──
        if (statusTimer > 0 && !statusMsg.isEmpty()) {
            g2.setFont(new Font("Monospaced", Font.BOLD, 13));
            g2.setColor(new Color(255, 220, 80));
            int sw = g2.getFontMetrics().stringWidth(statusMsg);
            int sy = popupY + POPUP_H - 22;
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRoundRect(popupX + POPUP_W / 2 - sw / 2 - 10, sy - 14, sw + 20, 20, 6, 6);
            g2.setColor(new Color(255, 220, 80));
            g2.drawString(statusMsg, popupX + POPUP_W / 2 - sw / 2, sy);
        }
    }

    private void drawSlot(Graphics2D g2, int i) {
        Rectangle r   = slotRects[i];
        SaveData  sd  = slotData.get(i);
        boolean   sel = (selectedSlot == i);
        boolean   empty = (sd == null);

        boolean hov = (hoveredSlot == i);

        // Fundal slot
        if (sel) {
            g2.setColor(new Color(80, 50, 160, 200));
        } else if (hov) {
            g2.setColor(new Color(50, 35, 110, 200));
        } else {
            g2.setColor(new Color(30, 20, 60, 200));
        }
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);

        // Border slot
        g2.setStroke(new BasicStroke(sel ? 2.5f : hov ? 2f : 1.5f));
        g2.setColor(sel ? new Color(160, 100, 255) : hov ? new Color(120, 80, 200) : new Color(70, 50, 120));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);

        // Număr slot
        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        g2.setColor(sel ? new Color(220, 190, 255) : new Color(140, 110, 200));
        g2.drawString("SLOT " + (i + 1), r.x + 14, r.y + 26);

        if (empty) {
            // Slot gol
            g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
            g2.setColor(new Color(100, 80, 140));
            g2.drawString("--- Gol ---", r.x + 14, r.y + 52);
        } else {
            // Nivel + data
            g2.setFont(new Font("Monospaced", Font.BOLD, 13));
            g2.setColor(new Color(200, 180, 255));
            String levelStr = formatLevel(sd.getLevel());
            g2.drawString(levelStr, r.x + 14, r.y + 48);

            // Data
            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g2.setColor(new Color(130, 110, 170));
            String date = sd.getSaveDate() != null ? sd.getSaveDate() : "";
            g2.drawString(date, r.x + 14, r.y + 65);

            // HP Finn si Jake
            g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
            g2.setColor(new Color(255, 120, 120));
            String hpStr = "HP Finn: " + sd.getHealth() + "  HP Jake: " + sd.getJakeHealth();
            int hw = g2.getFontMetrics().stringWidth(hpStr);
            g2.drawString(hpStr, r.x + r.width - hw - 14, r.y + 48);

            // Indicatoare de stare (wave, rune)
            if (sd.getWaveIndex() > 0) {
                g2.setColor(new Color(255, 200, 80));
                g2.drawString("Wave " + sd.getWaveIndex(), r.x + r.width - hw - 14, r.y + 65);
            }
        }

        // Sageata selectie
        if (sel && !confirmMode) {
            g2.setColor(new Color(200, 160, 255));
            g2.setFont(new Font("Monospaced", Font.BOLD, 18));
            g2.drawString("▶", r.x - 22, r.y + SLOT_H / 2 + 6);
        }
    }

    private void drawConfirmOverlay(Graphics2D g2) {
        int cw = 340, ch = 110;
        int cx = popupX + POPUP_W / 2 - cw / 2;
        int cy = popupY + POPUP_H / 2 - ch / 2;

        g2.setColor(new Color(8, 4, 24, 240));
        g2.fillRoundRect(cx, cy, cw, ch, 14, 14);
        g2.setColor(new Color(200, 80, 80));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(cx, cy, cw, ch, 14, 14);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(new Color(255, 200, 200));
        String q = "Suprascriem Slot " + (selectedSlot + 1) + "?";
        int qw = g2.getFontMetrics().stringWidth(q);
        g2.drawString(q, cx + cw / 2 - qw / 2, cy + 38);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g2.setColor(new Color(180, 255, 160));
        g2.drawString("[Y] Da, suprascrie", cx + 30, cy + 68);
        g2.setColor(new Color(255, 160, 160));
        g2.drawString("[N] Nu, anuleaza", cx + 30, cy + 88);
    }

    private String formatLevel(String id) {
        return switch (id) {
            case "Level1_1" -> "Nivelul 1-1: Padurea";
            case "Level1_2" -> "Nivelul 1-2: Arena";
            case "Level1_3" -> "Nivelul 1-3: Harap-Alb";
            case "Level2_1" -> "Nivelul 2-1: Intuneric";
            case "Level2_2" -> "Nivelul 2-2: Lich";
            default         -> id;
        };
    }

    @Override
    public void handleInput(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED) return;
        int key = e.getKeyCode();

        // Modul confirmare suprascriere
        if (confirmMode) {
            if (key == KeyEvent.VK_Y) {
                executeSave(selectedSlot);
            } else if (key == KeyEvent.VK_N || key == KeyEvent.VK_ESCAPE) {
                confirmMode = false;
                setStatus("Anulat.");
            }
            return;
        }

        // Navigare sloturi
        if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
            selectedSlot = (selectedSlot <= 0) ? SLOTS - 1 : selectedSlot - 1;
            return;
        }
        if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
            selectedSlot = (selectedSlot >= SLOTS - 1) ? 0 : selectedSlot + 1;
            return;
        }

        // Selectare cu ENTER
        if (key == KeyEvent.VK_ENTER) {
            if (selectedSlot < 0) {
                setStatus("Selecteaza un slot cu ↑↓ !");
                return;
            }
            if (mode == Mode.SAVE) {
                onSaveSlotSelected(selectedSlot);
            } else {
                onLoadSlotSelected(selectedSlot);
            }
            return;
        }

        // ── Selectare directa cu 1/2/3 ──
        if (key == KeyEvent.VK_1) { selectedSlot = 0; if (mode == Mode.SAVE) onSaveSlotSelected(0); else onLoadSlotSelected(0); return; }
        if (key == KeyEvent.VK_2) { selectedSlot = 1; if (mode == Mode.SAVE) onSaveSlotSelected(1); else onLoadSlotSelected(1); return; }
        if (key == KeyEvent.VK_3) { selectedSlot = 2; if (mode == Mode.SAVE) onSaveSlotSelected(2); else onLoadSlotSelected(2); return; }

        // ── Inchide popup ──
        if (key == KeyEvent.VK_ESCAPE) {
            game.setCurrentState(returnState);
        }
    }

    @Override
    public void handleMouseClick(int mx, int my) {
        if (confirmMode) return;
        for (int i = 0; i < SLOTS; i++) {
            if (slotRects[i].contains(mx, my)) {
                selectedSlot = i;
                if (mode == Mode.SAVE) onSaveSlotSelected(i);
                else                   onLoadSlotSelected(i);
                return;
            }
        }
        // Click in afara popup-ului = inchide
        if (mx < popupX || mx > popupX + POPUP_W || my < popupY || my > popupY + POPUP_H) {
            if (!confirmMode) game.setCurrentState(returnState);
        }
    }

    // LOGICA SAVE
    private void onSaveSlotSelected(int idx) {
        if (slotData.get(idx) != null) {
            // Slot ocupat → confirmare
            confirmMode = true;
        } else {
            // Slot gol → salveaza direct
            executeSave(idx);
        }
    }

    private void executeSave(int idx) {
        confirmMode = false;
        int slot = idx + 1; // 1-based
        returnState.saveCurrentGame(slot);
        // Reincarca datele din DB ca sa afisam datele noi
        SaveData fresh = saveManager.loadGame(slot);
        slotData.set(idx, fresh);
        setStatus("Salvat in Slot " + slot + "!");
        // Inchidem popup-ul dupa 1.5 secunde (90 ticks la 60fps)
        // Folosim un timer simplu prin statusTimer — la expirare revenim
        statusTimer = 90;
        // Revenim automat dupa afisarea mesajului
        new Thread(() -> {
            try { Thread.sleep(1200); } catch (InterruptedException ignored) {}
            javax.swing.SwingUtilities.invokeLater(() -> {
                if (game.getCurrentState() == this) {
                    game.setCurrentState(returnState);
                }
            });
        }).start();
    }

    // Logica Load
    private void onLoadSlotSelected(int idx) {
        SaveData sd = slotData.get(idx);
        if (sd == null) {
            setStatus("Slot " + (idx + 1) + " este gol!");
            return;
        }

        int slot    = idx + 1;
        String savedLevel   = sd.getLevel();
        String currentLevel = getCurrentLevelId();

        if (currentLevel.equals("menu") || !savedLevel.equals(currentLevel)) {
            // Din meniu SAU alt nivel → CrossLevelLoadingState redirectioneaza corect
            game.setCurrentState(new CrossLevelLoadingState(game, sd));
        } else {
            // Acelasi nivel → load direct in starea curenta
            returnState.loadCurrentGame(slot);
            game.setCurrentState(returnState);
        }
    }

    private String getCurrentLevelId() {
        if (returnState instanceof states.MenuState)   return "menu";
        if (returnState instanceof states.GameState)   return "Level1_1";
        if (returnState instanceof map.Level1_2)       return "Level1_2";
        if (returnState instanceof map.Level1_3)       return "Level1_3";
        if (returnState instanceof map.Level2_1)       return "Level2_1";
        if (returnState instanceof map.Level2_2)       return "Level2_2";
        return "unknown";
    }

    public void setStatus(String msg) {
        this.statusMsg   = msg;
        this.statusTimer = 180; // Можно поставить 180 (3 секунды), чтобы игрок успел прочитать предупреждение
    }

    @Override
    public void handleMouseMove(int mx, int my) {
        hoveredSlot = -1;
        boolean onSlot = false;
        for (int i = 0; i < SLOTS; i++) {
            if (slotRects[i].contains(mx, my)) {
                hoveredSlot = i;
                onSlot = true;
                break;
            }
        }
        game.getCanvas().setCursor(
                onSlot ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor()
        );
    }
}
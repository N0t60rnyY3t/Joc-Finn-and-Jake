package states;

import database.SaveData;
import main.Game;
import map.*;

import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * CrossLevelLoadingState — loading screen afișat când se încarcă
 * un save de pe un alt nivel decât cel curent.
 *
 * Extinde State (nu GameState) — corect pentru un ecran de tranziție.
 * Nu are nevoie de update/draw ale unui nivel, doar animează bara de progres.
 *
 * Flux:
 *  1. Se afișează loading screen 1.5 secunde cu bară animată
 *  2. Se construiește noul nivel din SaveData.getLevel()
 *  3. Se restaurează starea completă (Finn, Jake, inamici, rune, wave)
 *  4. Switch la noul nivel
 */
public class CrossLevelLoadingState extends State {

    private static final long LOADING_MS = 1500;

    private final SaveData saveData;
    private final long     startTime;
    private final String   levelLabel;

    private float   progress = 0f;
    private boolean done     = false;

    public CrossLevelLoadingState(Game game, SaveData saveData) {
        super(game);
        this.saveData   = saveData;
        this.startTime  = System.currentTimeMillis();
        this.levelLabel = buildLabel(saveData.getLevel());
        System.out.println("[CrossLevelLoadingState] Incarcare spre: " + saveData.getLevel());
    }

    private String buildLabel(String id) {
        return switch (id) {
            case "Level1_1" -> "Nivelul 1-1: Camera Alchimiei";
            case "Level1_2" -> "Nivelul 1-2: The Skeleton's Death";
            case "Level1_3" -> "Nivelul 1-3: Sala Tristetii";
            case "Level2_1" -> "Nivelul 2-1: Dungeon Intunecat";
            case "Level2_2" -> "Nivelul 2-2: Boss Final Lich";
            default         -> id;
        };
    }

    // UPDATE
    @Override
    public void update() {
        if (done) return;
        long elapsed = System.currentTimeMillis() - startTime;
        progress = Math.min(1f, (float) elapsed / LOADING_MS);
        if (elapsed >= LOADING_MS) {
            done = true;
            switchToLevel();
        }
    }

    // Switch + Restaurare
    private void switchToLevel() {
        String id = saveData.getLevel();

        switch (id) {

            case "Level1_1" -> {
                // GameState = Level1_1. Il cream nou si restauram jucatorii din game
                states.GameState gs = new states.GameState(game);
                // GameState isi creeaza propriii finnLogic/jakeLogic si ii seteaza in game
                // Dupa constructie apelam loadGame cu datele deja disponibile
                gs.restoreFromSave(saveData);
                game.setCurrentState(gs);
            }

            case "Level1_2" -> {
                map.Level1_2 lvl = new map.Level1_2(game);
                // Restaurare jucatori (game.getFinn/Jake sunt Finn/Jake din Level1_2)
                game.getFinn().setX((float) saveData.getPlayerX());
                game.getFinn().setY((float) saveData.getPlayerY());
                game.getFinn().setHealth(saveData.getHealth());
                game.getJake().setX(saveData.getJakeX() > 0
                        ? (float) saveData.getJakeX()
                        : (float) saveData.getPlayerX() + 60);
                game.getJake().setY(saveData.getJakeY() > 0
                        ? (float) saveData.getJakeY()
                        : (float) saveData.getPlayerY());
                game.getJake().setHealth(saveData.getJakeHealth() > 0
                        ? saveData.getJakeHealth()
                        : game.getJake().getHealth());
                // Restaurare wave
                int wave = saveData.getWaveIndex();
                if (wave > 0) lvl.restoreWave(wave);
                // Restaurare HP minioni
                lvl.restoreEnemyHps(SaveData.fromJsonIntArray(saveData.getEnemyHealthJson()));
                // Restaurare coins
                lvl.restoreCoins(saveData.getScore());
                game.setCurrentState(lvl);
            }

            case "Level1_3" -> {
                map.Level1_3 lvl = new map.Level1_3(game);
                game.getFinn().setX((float) saveData.getPlayerX());
                game.getFinn().setY((float) saveData.getPlayerY());
                game.getFinn().setHealth(saveData.getHealth());
                game.getJake().setX(saveData.getJakeX() > 0
                        ? (float) saveData.getJakeX()
                        : (float) saveData.getPlayerX() + 50);
                game.getJake().setY(saveData.getJakeY() > 0
                        ? (float) saveData.getJakeY()
                        : (float) saveData.getPlayerY());
                game.getJake().setHealth(saveData.getJakeHealth() > 0
                        ? saveData.getJakeHealth()
                        : game.getJake().getHealth());
                // Restaurare boss HP
                int[] bossHp = SaveData.fromJsonIntArray(saveData.getEnemyHealthJson());
                if (bossHp.length > 0) lvl.restoreBossHp(bossHp[0]);
                game.setCurrentState(lvl);
            }

            case "Level2_1" -> {
                // Level2_1 are propriii FinnL2/JakeL2, nu foloseste game.getFinn/Jake
                map.Level2_1 lvl = new map.Level2_1(game);
                lvl.restoreFromSave(saveData);
                game.setCurrentState(lvl);
            }

            case "Level2_2" -> {
                map.Level2_2 lvl = new map.Level2_2(game);
                lvl.restoreFromSave(saveData);
                game.setCurrentState(lvl);
            }

            default -> {
                System.err.println("[CrossLevelLoadingState] Nivel necunoscut: " + id);
                game.setCurrentState(new LevelSelectState(game));
            }
        }
    }

    // DRAW — loading screen
   @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fundal
        g2.setColor(new Color(8, 5, 20));
        g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        // Titlu nivel
        g2.setFont(new Font("Arial", Font.BOLD, 28));
        g2.setColor(new Color(200, 180, 255));
        String title = levelLabel;
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, Game.WIDTH / 2 - tw / 2, Game.HEIGHT / 2 - 60);

        // Subtitlu
        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        g2.setColor(new Color(160, 140, 210));
        String sub = "Se incarca save-ul...";
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, Game.WIDTH / 2 - sw / 2, Game.HEIGHT / 2 - 25);

        // Bara progres — fundal
        int barW = 400, barH = 18;
        int barX = Game.WIDTH / 2 - barW / 2;
        int barY = Game.HEIGHT / 2 + 10;
        g2.setColor(new Color(30, 20, 60));
        g2.fillRoundRect(barX, barY, barW, barH, barH, barH);

        // Bara progres — fill
        int fillW = (int)(barW * progress);
        if (fillW > 0) {
            g2.setColor(new Color(140, 90, 255));
            g2.fillRoundRect(barX, barY, fillW, barH, barH, barH);
            // Highlight
            g2.setColor(new Color(200, 160, 255, 120));
            g2.fillRoundRect(barX, barY, fillW, barH / 2, barH / 2, barH / 2);
        }

        // Contur
        g2.setColor(new Color(100, 70, 180));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(barX, barY, barW, barH, barH, barH);

        // Procent
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.setColor(new Color(220, 210, 255));
        String pct = (int)(progress * 100) + "%";
        int pw = g2.getFontMetrics().stringWidth(pct);
        g2.drawString(pct, Game.WIDTH / 2 - pw / 2, barY + barH + 22);

        // Info save
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.setColor(new Color(120, 110, 160));
        String info = String.format("Finn: (%.0f, %.0f)  HP Finn: %d   HP Jake: %d",
                saveData.getPlayerX(), saveData.getPlayerY(),
                saveData.getHealth(), saveData.getJakeHealth());
        int iw = g2.getFontMetrics().stringWidth(info);
        g2.drawString(info, Game.WIDTH / 2 - iw / 2, Game.HEIGHT / 2 + 70);
    }

    @Override
    public void handleInput(KeyEvent e) {
        // Input blocat pe durata loading screen-ului
    }
}
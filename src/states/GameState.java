package states;

import database.SaveData;
import database.SaveManager;
import main.Game;
import main.ResourceLoader;
import main.AudioManager;
import map.Level1_1;
import map.ChestTile;
import player.CollisionDetector;
import player.Player;
import game.Finn;
import game.Jake;
import game.HarapAlbMinion;
import exception.DeathException;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class GameState extends State {

    private Level1_1 level;
    private Finn finnLogic;
    private Jake jakeLogic;

    private BufferedImage fullBg;
    private static final float MAX_SEPARATION = Game.WIDTH - Player.WIDTH - 20;

    private long startTime;
    private String timeStr = "00:00";

    private BufferedImage fireballIcon, swordIcon;
    private String jakeMessage = "";
    private String finnMessage = "";
    private int messageTimerJake = 0;
    private int messageTimerFinn = 0;

    private Rectangle inventoryBtn;

    private boolean finnInDoor = false;
    private boolean jakeInDoor = false;
    private String  doorMessage = "";

    private final SaveManager saveManager = new SaveManager();
    private String            saveMessage = "";
    private int               saveMessageTimer = 0;

    private ArrayList<HarapAlbMinion> minions = new ArrayList<>();

    public GameState(Game game) {
        super(game);
        this.level = new Level1_1(game);
        game.getCamera().setMapSize(1280, 2160);

        this.finnLogic = new Finn(100, 2000);
        this.jakeLogic = new Jake(160, 2000);

        // Level 1-1 trebuie sa respecte aceeasi regula ca toate celelalte niveluri.
        if (Game.hardcoreMode) {
            this.finnLogic.setHealth(1);
            this.jakeLogic.setHealth(1);
        }

        game.setFinn(this.finnLogic);
        game.setJake(this.jakeLogic);

        fullBg = ResourceLoader.loadFullBackground();
        startTime = System.currentTimeMillis();

        AudioManager.getInstance().playMusic("level1");

        fireballIcon = ResourceLoader.getFireballTexture();
        swordIcon = ResourceLoader.getSwordTexture();
        inventoryBtn = new Rectangle(1155, 30, 90, 35);
    }

    public void resetPlayers() {
        if (finnLogic != null) {
            finnLogic.setX(100); finnLogic.setY(2000);
            finnLogic.setAlive(true);
        }
        if (jakeLogic != null) {
            jakeLogic.setX(160); jakeLogic.setY(2000);
            jakeLogic.setAlive(true);
        }
    }

    private int getScore() {
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        return Math.max(0, 10000 - (int) elapsed * 10);
    }

    public void saveGame(int slot) {
        SaveData data = new SaveData(
                slot, "Level1_1",
                finnLogic.getX(), finnLogic.getY(), finnLogic.getHealth(),
                jakeLogic.getX(), jakeLogic.getY(), jakeLogic.getHealth(),
                getScore(), 0, "[]", "[]"
        );
        boolean ok = saveManager.saveGame(data);
        saveMessage = ok ? "Joc salvat (slot " + slot + ")" : "Eroare la salvare!";
        saveMessageTimer = 180;
    }

    public void loadGame(int slot) {
        SaveData data = saveManager.loadGame(slot);
        if (data == null) {
            saveMessage = "Nu exista save in slotul " + slot + "!";
            saveMessageTimer = 180;
            return;
        }

        // Daca save-ul e de pe alt nivel -> loading screen cu redirectionare
        if (!"Level1_1".equals(data.getLevel())) {
            System.out.println("[GameState/Level1_1] Save pe alt nivel (" + data.getLevel() + ") -> redirectionare...");
            game.setCurrentState(new states.CrossLevelLoadingState(game, data));
            return;
        }

        // Restaurare Finn
        finnLogic.setX((float) data.getPlayerX());
        finnLogic.setY((float) data.getPlayerY());
        finnLogic.setHealth(data.getHealth());

        // Restaurare Jake
        jakeLogic.setX(data.getJakeX() > 0 ? (float) data.getJakeX() : (float) data.getPlayerX() + 60);
        jakeLogic.setY(data.getJakeY() > 0 ? (float) data.getJakeY() : (float) data.getPlayerY());
        jakeLogic.setHealth(data.getJakeHealth() > 0 ? data.getJakeHealth() : jakeLogic.getHealth());

        // Actualizeaza camera imediat
        game.getCamera().update(finnLogic.getX(), finnLogic.getY(), jakeLogic.getX(), jakeLogic.getY());

        saveMessage = "Joc incarcat (slot " + slot + ")";
        saveMessageTimer = 180;
    }

    private void enforceCameraBounds() {
        float dx = jakeLogic.getX() - finnLogic.getX();
        if (dx > MAX_SEPARATION) {
            jakeLogic.setX(finnLogic.getX() + MAX_SEPARATION);
            if (jakeLogic.getVelX() > 0) jakeLogic.setVelX(0);
        } else if (dx < -MAX_SEPARATION) {
            finnLogic.setX(jakeLogic.getX() + MAX_SEPARATION);
            if (finnLogic.getVelX() > 0) finnLogic.setVelX(0);
        }
    }

    @Override
    public void update() {
        level.update(finnLogic.getBounds(), jakeLogic.getBounds());
        finnLogic.update(level.getPlatformTiles(), level.getDoorTiles(), level.getLavaTiles(), level.getChests());
        jakeLogic.update(level.getPlatformTiles(), level.getDoorTiles(), level.getLavaTiles(), level.getChests());

        try {
            CollisionDetector.resolve(finnLogic, level.getPlatformTiles(), level.getDoorTiles(), level.getLavaTiles(), level.getChests());
            CollisionDetector.resolve(jakeLogic, level.getPlatformTiles(), level.getDoorTiles(), level.getLavaTiles(), level.getChests());
        } catch (DeathException e) {
            System.out.println("[GameState] " + e.getMessage());
            game.setCurrentState(new DeathState(game));
            AudioManager.getInstance().playSFX("death");
            AudioManager.getInstance().stopMusic();
            return; // oprim update-ul, jocul a trecut deja in alta stare
        }
        if (finnLogic.hasItem() && finnLogic.wantsAttack()) finnLogic.performSwordAttack(minions);
        if (jakeLogic.hasItem() && jakeLogic.wantsShoot()) jakeLogic.shootFireball(minions);
        jakeLogic.updateFireballs(minions);

        // Kill tracking — citim lastHitBy inainte sa stergem minionii morti
        for (HarapAlbMinion m : minions) {
            if (!m.isAlive()) {
                if (m.getLastHitBy() == HarapAlbMinion.HitBy.FINN)
                    main.KillTracker.getInstance().addFinnKill("Level1_1");
                else if (m.getLastHitBy() == HarapAlbMinion.HitBy.JAKE)
                    main.KillTracker.getInstance().addJakeKill("Level1_1");
            }
        }
        minions.removeIf(m -> !m.isAlive());
        for (HarapAlbMinion m : minions) m.update(finnLogic, jakeLogic, level.getPlatformTiles());

        // Logica Cufere
        for (ChestTile chest : level.getChests()) {
            if (!chest.isOpen()) {
                if (jakeLogic.getBounds().intersects(chest.getBounds()) && "fireball".equals(chest.getItemType())) {
                    chest.open();
                    jakeLogic.setHasItem(true);
                    jakeMessage      = "Bila de foc?! Ce sa fac cu ea... Wow, nu ma arde!";
                    messageTimerJake = 300;
                }
                if (finnLogic.getBounds().intersects(chest.getBounds()) && "sword".equals(chest.getItemType())) {
                    chest.open();
                    finnLogic.setHasItem(true);
                    finnMessage      = "Uuu, sabia aceasta arata super bine!";
                    messageTimerFinn = 300;
                }
            }
        }

        enforceCameraBounds();
        game.getCamera().update(finnLogic.getX(), finnLogic.getY(), jakeLogic.getX(), jakeLogic.getY());

        if (!finnLogic.isAlive() || !jakeLogic.isAlive()) {
            game.setCurrentState(new DeathState(game));
            AudioManager.getInstance().playSFX("death");
            AudioManager.getInstance().stopMusic();
        }

        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        timeStr = String.format("%02d:%02d", elapsed / 60, elapsed % 60);

        if (messageTimerJake > 0) messageTimerJake--;
        if (messageTimerFinn > 0) messageTimerFinn--;
        if (saveMessageTimer > 0) saveMessageTimer--;

        // Logica usa (1/2 jucatori)
        Rectangle exitBounds = level.getExitDoor().getBounds();
        finnInDoor = finnLogic.getBounds().intersects(exitBounds);
        jakeInDoor = jakeLogic.getBounds().intersects(exitBounds);

        if (finnInDoor && jakeInDoor) {
            boolean finnHasChest = finnLogic.hasItem();
            boolean jakeHasChest = jakeLogic.hasItem();
            if (!finnHasChest && !jakeHasChest) {
                doorMessage = "Finn si Jake nu au luat itemele!";
            } else if (!finnHasChest) {
                doorMessage = "Finn nu a luat sabia!";
            } else if (!jakeHasChest) {
                doorMessage = "Jake nu a luat mingea de foc!";
            } else {
                saveGame(1);
                if (Game.unlockedLevel < 2) {
                    Game.unlockedLevel = 2;
                    saveManager.saveProgress(2);
                }
                game.setCurrentState(new LoadingState(game, "Nivelul 2"));
            }
        } else if (finnInDoor || jakeInDoor) {
            doorMessage = "Jucatori: " + ((finnInDoor ? 1 : 0) + (jakeInDoor ? 1 : 0)) + "/2";
        } else {
            doorMessage = "";
        }
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        float cameraY = game.getCamera().getY();

        if (fullBg != null) {
            int bgH = fullBg.getHeight();
            int mapH = 2160;

            float maxCameraY = mapH - Game.HEIGHT;
            float bgProgress = (maxCameraY > 0) ? cameraY / maxCameraY : 0f;
            if (bgProgress < 0) bgProgress = 0f;
            if (bgProgress > 1) bgProgress = 1f;

            int bgY = (int)(bgProgress * (bgH - Game.HEIGHT));
            if (bgY < 0) bgY = 0;
            if (bgY + Game.HEIGHT > bgH) bgY = bgH - Game.HEIGHT;

            g.drawImage(fullBg, 0, 0, Game.WIDTH, Game.HEIGHT, 0, bgY, fullBg.getWidth(), bgY + Game.HEIGHT, null);
        }

        level.draw(g, game.getCamera());

        Graphics2D g2 = (Graphics2D) g;
        g2.translate(0, (int)-cameraY);
        if (finnLogic != null) finnLogic.draw(g2);
        if (jakeLogic != null) jakeLogic.draw(g2);
        jakeLogic.drawFireballs(g2);
        for (HarapAlbMinion m : minions) m.draw(g2);
        g2.translate(0, (int)cameraY);

        g.setFont(new Font("Monospaced", Font.BOLD, 30));
        g.setColor(Color.WHITE);
        int tw = g.getFontMetrics().stringWidth(timeStr);
        g.drawString(timeStr, (Game.WIDTH / 2) - (tw / 2), 70);

        if (jakeLogic.hasItem()) g.drawImage(fireballIcon, Game.WIDTH - 100, Game.HEIGHT - 100, 64, 64, null);
        if (finnLogic.hasItem()) g.drawImage(swordIcon, 40, Game.HEIGHT - 100, 64, 64, null);

        if (jakeLogic.hasItem() && jakeLogic.isOnCooldown()) {
            int barW = 64; int barH = 6; int barX = Game.WIDTH - 100; int barY = Game.HEIGHT - 108;
            float fill = 1f - (jakeLogic.getCooldownTicks() / 40f);
            g.setColor(new Color(0, 0, 0, 160)); g.fillRect(barX, barY, barW, barH);
            g.setColor(new Color(255, 140, 0)); g.fillRect(barX, barY, (int)(barW * fill), barH);
        }

        g.setFont(new Font("Arial", Font.BOLD, 14));
        if (messageTimerJake > 0) drawTextBubble(g, jakeMessage, jakeLogic.getX(), jakeLogic.getY() - cameraY);
        if (messageTimerFinn > 0) drawTextBubble(g, finnMessage, finnLogic.getX(), finnLogic.getY() - cameraY);
        if (!doorMessage.isEmpty()) drawTextBubble(g, doorMessage, level.getExitDoor().getX(), level.getExitDoor().getY() - cameraY - 20);

        g.setColor(Color.BLACK); g.fillRect(10, 40, 400, 30);
        g.setFont(new Font("Monospaced", Font.BOLD, 16)); g.setColor(Color.WHITE);
        g.drawString("F5 = Save | F9 = Load", 15, 60);

        if (saveMessageTimer > 0) {
            g.setFont(new Font("Arial", Font.BOLD, 18));
            int sw = g.getFontMetrics().stringWidth(saveMessage);
            g.setColor(new Color(0, 0, 0, 160)); g.fillRoundRect((Game.WIDTH / 2) - (sw / 2) - 12, 85, sw + 24, 30, 10, 10);
            g.setColor(Color.YELLOW); g.drawString(saveMessage, (Game.WIDTH / 2) - (sw / 2), 105);
        }

        g.setColor(Color.DARK_GRAY); g.fillRect(inventoryBtn.x, inventoryBtn.y, inventoryBtn.width, inventoryBtn.height);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 20)); g.drawString("Bag", 1175, 52);

// ... în interiorul metodei draw ...
        g.setColor(Color.BLACK); g.fillRect(10, 40, 400, 30);
        g.setFont(new Font("Monospaced", Font.BOLD, 16)); g.setColor(Color.WHITE);
        g.drawString("F5 = Save | F6 = Load", 15, 60); // Am schimbat F9 in F6

// ... și mai jos, la finalul metodei draw ...
        // Kill counter Finn (stanga sus, sub timer)
        main.KillTracker kt = main.KillTracker.getInstance();
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.setColor(new Color(255, 220, 80));
        g.drawString("Finn Kills: " + kt.getFinnKills(), 15, 85);
        g.drawString("Jake Kills: " + kt.getJakeKills(), 15, 101);
    }

    @Override
    public void handleInput(KeyEvent e) {
        // 1. Gestionăm tastele de Save/Load global (prin State)
        handleSaveLoadKeys(e);

        // 2. Logica de sistem (ESCAPE)
        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            game.setCurrentState(new PauseState(game, this));
        }

        // 3. Logica de mișcare
        if (e.getID() == KeyEvent.KEY_PRESSED) {
            finnLogic.handleKeyPress(e.getKeyCode());
            jakeLogic.handleKeyPress(e.getKeyCode());
        } else if (e.getID() == KeyEvent.KEY_RELEASED) {
            finnLogic.handleKeyRelease(e.getKeyCode());
            jakeLogic.handleKeyRelease(e.getKeyCode());
        }
    }

    @Override
    public void saveCurrentGame(int slot) {
        saveGame(slot); // Apelează metoda ta existentă
    }

    @Override
    public void loadCurrentGame(int slot) {
        loadGame(slot); // Apelează metoda ta existentă
    }

    private void drawTextBubble(Graphics g, String text, float x, float y) {
        int padding  = 10;
        int textW    = g.getFontMetrics().stringWidth(text);
        int bubbleW  = textW + padding * 2;
        int bubbleH  = 30;
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect((int)x - bubbleW / 2 + 40, (int)y - 40, bubbleW, bubbleH, 10, 10);
        g.setColor(Color.WHITE);
        g.drawString(text, (int)x - bubbleW / 2 + 40 + padding, (int)y - 20);
    }


    public ArrayList<HarapAlbMinion> getMinions() { return minions; }

    /**
     * Restaurare completa din SaveData — apelata de CrossLevelLoadingState
     * dupa ce GameState a fost construit (finnLogic/jakeLogic exista deja).
     */
    public void restoreFromSave(database.SaveData data) {
        finnLogic.setX((float) data.getPlayerX());
        finnLogic.setY((float) data.getPlayerY());
        finnLogic.setHealth(data.getHealth());

        jakeLogic.setX(data.getJakeX() > 0
                ? (float) data.getJakeX()
                : (float) data.getPlayerX() + 60);
        jakeLogic.setY(data.getJakeY() > 0
                ? (float) data.getJakeY()
                : (float) data.getPlayerY());
        jakeLogic.setHealth(data.getJakeHealth() > 0
                ? data.getJakeHealth()
                : jakeLogic.getHealth());

        // Actualizeaza camera imediat
        game.getCamera().update(finnLogic.getX(), finnLogic.getY(),
                jakeLogic.getX(), jakeLogic.getY());

        System.out.println("[GameState/Level1_1] restoreFromSave: finn=("
                + finnLogic.getX() + "," + finnLogic.getY() + ") hp=" + finnLogic.getHealth());
    }
}

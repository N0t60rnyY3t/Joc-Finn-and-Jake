package map;

import game.Coin;
import game.HarapAlbMinion;
import game.Jake;
import game.Shop;
import main.Game;
import main.ResourceLoader;
import player.CollisionDetector;
import player.Player;
import states.GameState;
import database.SaveData;
import database.SaveManager;
import exception.DeathException;

import main.AudioManager;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class Level1_2 extends GameState {

    private static final int MAIN_Y = 600;
    private static final int LEFT_MID_Y = 420;
    private static final int LEFT_TOP_Y = 290;
    private static final int RIGHT_MID_Y = 420;
    private static final int RIGHT_TOP_Y = 290;

    private BufferedImage background;
    private BufferedImage heartIcon;
    private BufferedImage coinIcon;

    private ArrayList<HarapAlbMinion> minions = new ArrayList<>();
    private ArrayList<Coin> coins = new ArrayList<>();

    private int waveCount = 0;
    private boolean waveActive = false;
    private static final int MAX_WAVES = 4;

    private ArrayList<PlatformTile> platforms = new ArrayList<>();
    private ArrayList<DoorTile> doors = new ArrayList<>();
    private ArrayList<LavaTile> lava = new ArrayList<>();
    private ArrayList<ChestTile> chests = new ArrayList<>();

    private int totalCoins = 0;

    private Shop shop;

    private Random rng = new Random();
    private int spawnTimer = 0;
    private int wave4Spawned = 0;
    private static final int WAVE4_MAX = 32;
    private static final int WAVE4_INTERVAL = 60;

    private final SaveManager saveManager = new SaveManager();
    private String saveMessage = "";
    private int saveMessageTimer = 0;
    private int savedSlot = 1;

    private String waveMessage = "";
    private int waveMessageTimer = 0;

    private PlatformTile platLeftMid;
    private PlatformTile platLeftTop;
    private PlatformTile platRightMid;
    private PlatformTile platRightTop;

    private map.PortalTile wavePortal = null;
    private boolean portalSpawned = false;

    public Level1_2(Game game) {
        super(game);
        initLevel();
    }

    public void saveGame(int slot) {
        int[] enemyHps = new int[minions.size()];
        for (int i = 0; i < minions.size(); i++) {
            enemyHps[i] = minions.get(i).getHealth();
        }
        SaveData data = new SaveData(
                slot, "Level1_2",
                game.getFinn().getX(), game.getFinn().getY(), game.getFinn().getHealth(),
                game.getJake().getX(), game.getJake().getY(), game.getJake().getHealth(),
                totalCoins,
                waveCount,
                SaveData.toJsonIntArray(enemyHps),
                "[]"
        );
        boolean ok = saveManager.saveGame(data);
        this.savedSlot = slot;
        saveMessage = ok ? "Joc salvat (slot " + slot + ")" : "Eroare la salvare!";
        saveMessageTimer = 120;
        System.out.println("[Level1_2] saveGame slot=" + slot + " wave=" + waveCount + " ok=" + ok);
    }

    public void loadGame(int slot) {
        SaveData data = saveManager.loadGame(slot);
        if (data == null) {
            saveMessage = "Nu exista save in slotul " + slot + "!";
            saveMessageTimer = 120;
            return;
        }
        if (!"Level1_2".equals(data.getLevel())) {
            System.out.println("[Level1_2] Save pe alt nivel (" + data.getLevel() + ") -> redirectionare...");
            game.setCurrentState(new states.CrossLevelLoadingState(game, data));
            return;
        }
        game.getFinn().setX((float) data.getPlayerX());
        game.getFinn().setY((float) data.getPlayerY());
        game.getFinn().setHealth(data.getHealth());
        game.getJake().setX(data.getJakeX() > 0 ? (float) data.getJakeX() : (float) data.getPlayerX() + 60);
        game.getJake().setY(data.getJakeY() > 0 ? (float) data.getJakeY() : (float) data.getPlayerY());
        game.getJake().setHealth(data.getJakeHealth() > 0 ? data.getJakeHealth() : game.getJake().getHealth());
        totalCoins = data.getScore();
        shop.setCoinsValue(totalCoins);
        int savedWave = data.getWaveIndex();
        if (savedWave > 0 && savedWave != waveCount) {
            waveCount = savedWave;
            waveActive = true;
        }
        int[] enemyHps = SaveData.fromJsonIntArray(data.getEnemyHealthJson());
        for (int i = 0; i < Math.min(enemyHps.length, minions.size()); i++) {
            if (enemyHps[i] <= 0) minions.get(i).kill();
            else minions.get(i).setHealth(enemyHps[i]);
        }
        saveMessage = "Joc incarcat (slot " + slot + ")";
        saveMessageTimer = 120;
        System.out.println("[Level1_2] loadGame slot=" + slot + " wave=" + waveCount);
    }

    private void initLevel() {
        background = ResourceLoader.loadLevel2Background();
        heartIcon = ResourceLoader.getHeartTexture();
        coinIcon = ResourceLoader.getCrystalsTexture();

        game.getFinn().setX(580);
        game.getFinn().setY(520);
        game.getJake().setX(650);
        game.getJake().setY(520);

        if (main.Game.hardcoreMode) {
            game.getFinn().setHealth(1);
            game.getJake().setHealth(1);
            System.out.println("[Level1_2] Hardcore Mode activat! Jucatorii au o singura viata.");
        } else {
            game.getFinn().setHealth(5);
            game.getJake().setHealth(5);
            System.out.println("[Level1_2] Normal Mode activat! Jucatorii au 5 inimi.");
        }

        BufferedImage stone = ResourceLoader.getPlatformTexture();
        platforms.add(new PlatformTile(0, MAIN_Y, 1280, 120, stone));

        PlatformTile safePlatform = new PlatformTile(540, 450, 200, 20, stone);
        platforms.add(safePlatform);

        platLeftMid = new PlatformTile(80, LEFT_MID_Y, 200, 20, stone);
        platLeftTop = new PlatformTile(80, LEFT_TOP_Y, 150, 20, stone);
        platRightMid = new PlatformTile(1000, RIGHT_MID_Y, 200, 20, stone);
        platRightTop = new PlatformTile(1050, RIGHT_TOP_Y, 150, 20, stone);

        platforms.add(platLeftMid);
        platforms.add(platLeftTop);
        platforms.add(platRightMid);
        platforms.add(platRightTop);

        shop = new Shop(game.getFinn(), game.getJake());

        AudioManager.getInstance().playMusic("dark_forest");

        nextWave();
    }

    private void nextWave() {
        if (waveCount >= MAX_WAVES) return;
        waveCount++;
        waveActive = true;
        wave4Spawned = 0;
        spawnTimer = 0;

        waveMessage = "WAVE " + waveCount + "!";
        waveMessageTimer = 120;
        AudioManager.getInstance().playWave(waveCount);

        switch (waveCount) {
            case 1: spawnWave1(); break;
            case 2: spawnWave2(); break;
            case 3: spawnWave3(); break;
            case 4: break;
        }
    }

    private void spawnWave1() {
        spawnAt(80f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(160f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1100f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1180f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
    }

    private void spawnWave2() {
        spawnAt(80f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(160f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1100f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1180f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(130f, (float) (LEFT_MID_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1050f, (float) (RIGHT_MID_Y - HarapAlbMinion.HEIGHT));
    }

    private void spawnWave3() {
        spawnAt(50f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(110f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(160f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(210f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));

        spawnAt(1050f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1100f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1150f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1200f, (float) (MAIN_Y - HarapAlbMinion.HEIGHT));

        spawnAt(100f, (float) (LEFT_MID_Y - HarapAlbMinion.HEIGHT));
        spawnAt(160f, (float) (LEFT_MID_Y - HarapAlbMinion.HEIGHT));

        spawnAt(100f, (float) (LEFT_TOP_Y - HarapAlbMinion.HEIGHT));
        spawnAt(140f, (float) (LEFT_TOP_Y - HarapAlbMinion.HEIGHT));

        spawnAt(1020f, (float) (RIGHT_MID_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1080f, (float) (RIGHT_MID_Y - HarapAlbMinion.HEIGHT));

        spawnAt(1060f, (float) (RIGHT_TOP_Y - HarapAlbMinion.HEIGHT));
        spawnAt(1110f, (float) (RIGHT_TOP_Y - HarapAlbMinion.HEIGHT));
    }

    private void spawnWave4Random() {
        if (wave4Spawned >= WAVE4_MAX) return;
        spawnTimer++;
        if (spawnTimer < WAVE4_INTERVAL) return;
        spawnTimer = 0;

        float[][] positions = {
                {50f + rng.nextInt(200), (float) (MAIN_Y - HarapAlbMinion.HEIGHT)},
                {900f + rng.nextInt(280), (float) (MAIN_Y - HarapAlbMinion.HEIGHT)},
                {90f + rng.nextInt(100), (float) (LEFT_MID_Y - HarapAlbMinion.HEIGHT)},
                {90f + rng.nextInt(70), (float) (LEFT_TOP_Y - HarapAlbMinion.HEIGHT)},
                {1010f + rng.nextInt(100), (float) (RIGHT_MID_Y - HarapAlbMinion.HEIGHT)},
                {1060f + rng.nextInt(80), (float) (RIGHT_TOP_Y - HarapAlbMinion.HEIGHT)},
        };

        float[] pos = positions[rng.nextInt(positions.length)];
        spawnAt(pos[0], pos[1]);
        wave4Spawned++;
    }

    private void spawnAt(float x, float y) {
        HarapAlbMinion m = new HarapAlbMinion(x, y, coins);
        minions.add(m);
    }

    @Override
    public void update() {
        if (shop.isOpen()) return;

        try {
            CollisionDetector.resolve(game.getFinn(), platforms, doors, lava, chests);
            CollisionDetector.resolve(game.getJake(), platforms, doors, lava, chests);
        } catch (DeathException e) {
            System.out.println("[Level1_2] " + e.getMessage());
            game.setCurrentState(new states.DeathState(game, "Level1_2"));
            return;
        }
        game.getFinn().update(platforms, doors, lava, chests);
        game.getJake().update(platforms, doors, lava, chests);

        if (waveActive && waveCount == 4) {
            spawnWave4Random();
        }

        for (int i = 0; i < minions.size(); i++) {
            HarapAlbMinion m = minions.get(i);
            m.update(game.getFinn(), game.getJake(), platforms, minions); // <-- Теперь раздвигаются!
            if (!m.isActive()) {
                if (m.getLastHitBy() == HarapAlbMinion.HitBy.FINN)
                    main.KillTracker.getInstance().addFinnKill("Level1_2");
                minions.remove(i--);
            }
        }

        int aliveSnap = (int) minions.stream().filter(m -> m.isAlive()).count();
        if (game.getJake() instanceof Jake) {
            ((Jake) game.getJake()).updateFireballs(minions);
        }
        int aliveAfterJake = (int) minions.stream().filter(m -> m.isAlive()).count();
        for (int _ki = 0; _ki < aliveSnap - aliveAfterJake; _ki++)
            main.KillTracker.getInstance().addJakeKill("Level1_2");

        boolean wave4Done = (waveCount == 4)
                && (wave4Spawned >= WAVE4_MAX)
                && minions.isEmpty();
        boolean otherWaveDone = (waveCount < 4) && minions.isEmpty();

        if (waveActive && (wave4Done || otherWaveDone)) {
            waveActive = false;
            if (waveCount < MAX_WAVES) {
                nextWave();
            } else {
                waveMessage = "VICTORIE!";
                waveMessageTimer = 300;
            }
        }

        if (waveCount == 4 && wave4Spawned >= WAVE4_MAX && minions.isEmpty()) {
            if (!portalSpawned) {
                int portalY = (int) game.getFinn().getY() - 40;
                wavePortal = new PortalTile(1100, portalY, 96, 120, graphics.Assets.portalFrames);
                portalSpawned = true;
                System.out.println("[Level1_2] Wave 4 terminat! Portal generat la x=1100.");
            }
        }

        if (portalSpawned && wavePortal != null) {
            wavePortal.update();

            if (game.getFinn().getBounds().intersects(wavePortal.getBounds()) ||
                    game.getJake().getBounds().intersects(wavePortal.getBounds())) {
                System.out.println("[Level1_2] Intrare în portal! Încărcare Loading Screen...");

                if (main.Game.unlockedLevel < 3) {
                    main.Game.unlockedLevel = 3;
                    saveManager.saveProgress(3);
                }

                game.setCurrentState(new states.LoadingState(game, "Nivelul 3"));
            }
        }

        Iterator<Coin> it = coins.iterator();
        while (it.hasNext()) {
            Coin c = it.next();
            c.update();
            if (!c.isCollected()) {
                if (c.getBounds().intersects(game.getFinn().getBounds())) {
                    c.collect();
                    shop.setCoinsValue(shop.getCoins() + 1);
                    main.KillTracker.getInstance().addFinnCoin();
                } else if (c.getBounds().intersects(game.getJake().getBounds())) {
                    c.collect();
                    shop.setCoinsValue(shop.getCoins() + 1);
                    main.KillTracker.getInstance().addJakeCoin();
                }
            }
            if (c.isCollected()) it.remove();
        }

        totalCoins = shop.getCoins();

        if (waveMessageTimer > 0) waveMessageTimer--;
        if (saveMessageTimer > 0) saveMessageTimer--;

        if (!game.getFinn().isAlive() || !game.getJake().isAlive()) {
            game.setCurrentState(new states.DeathState(game, "Level1_2"));
        }
    }

    @Override
    public void draw(Graphics g) {
        if (background != null) {
            g.drawImage(background, 0, 0, Game.WIDTH, Game.HEIGHT, null);
        } else {
            g.setColor(new Color(15, 10, 35));
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        }

        for (PlatformTile p : platforms) p.draw(g);

        for (Coin c : coins) c.draw(g);

        if (portalSpawned && wavePortal != null) {
            wavePortal.draw(g);
        }

        game.getFinn().draw(g);
        game.getJake().draw(g);

        for (HarapAlbMinion m : minions) m.draw(g);

        if (game.getJake() instanceof Jake) {
            ((Jake) game.getJake()).drawFireballs(g);
        }

        drawCombatUI(g);

        if (waveMessageTimer > 0) drawWaveMessage(g);

        shop.draw(g);

        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(new Color(255, 255, 255, 140));
        g.drawString("F5 = Salveaza  |  F6 = Incarca", Game.WIDTH / 2 - 90, Game.HEIGHT - 45);

        if (saveMessageTimer > 0) {
            g.setFont(new Font("Arial", Font.BOLD, 18));

            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(saveMessage);
            int paddingX = 14;
            int paddingY = 10;

            int rectW = textWidth + (paddingX * 2);
            int rectH = fm.getHeight() + paddingY;
            int rectX = Game.WIDTH - rectW - 20;
            int rectY = Game.HEIGHT - rectH - 35;

            g.setColor(new Color(5, 5, 10, 230));
            g.fillRoundRect(rectX, rectY, rectW, rectH, 10, 10);

            g.setColor(new Color(255, 235, 0));
            g.drawString(saveMessage, rectX + paddingX, rectY + fm.getAscent() + (paddingY / 2));
        }
    }

    private void drawCombatUI(Graphics g) {
        drawPlayerPanel(g, game.getFinn(), 10, 10, false);
        drawPlayerPanel(g, game.getJake(), Game.WIDTH - 210, 10, true);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        String waveStr = waveCount <= MAX_WAVES
                ? "WAVE " + waveCount + " / " + MAX_WAVES
                : "CLEARED!";
        int ww = g.getFontMetrics().stringWidth(waveStr);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(Game.WIDTH / 2 - ww / 2 - 10, 8, ww + 20, 28, 8, 8);
        g.setColor(Color.YELLOW);
        g.drawString(waveStr, Game.WIDTH / 2 - ww / 2, 30);

        drawCoinsUI(g);
        drawHints(g);
    }

    private void drawPlayerPanel(Graphics g, Player p, int px, int py, boolean rightAligned) {
        int panelW = 200;
        int panelH = 74;

        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(px, py, panelW, panelH, 14, 14);
        g.setColor(new Color(80, 60, 160, 80));
        g.fillRoundRect(px, py, panelW, 28, 14, 14);

        ((Graphics2D) g).setStroke(new BasicStroke(2));
        g.setColor(new Color(140, 100, 220, 180));
        g.drawRoundRect(px, py, panelW, panelH, 14, 14);

        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.setColor(new Color(220, 200, 255));
        g.drawString(p.getName(), px + 10, py + 16);

        int hp = p.getHealth();
        int iconSize = 22;
        int spacing = 26;
        int startX = px + 10;
        int iconY = py + 24;

        for (int i = 0; i < 5; i++) {
            if (i < hp) {
                if (heartIcon != null) {
                    g.drawImage(heartIcon, startX + i * spacing, iconY, iconSize, iconSize, null);
                } else {
                    g.setColor(Color.RED);
                    g.fillOval(startX + i * spacing, iconY, iconSize, iconSize);
                }
            } else {
                g.setColor(new Color(80, 80, 80, 180));
                g.fillOval(startX + i * spacing, iconY, iconSize, iconSize);
                g.setColor(new Color(120, 120, 120));
                g.drawOval(startX + i * spacing, iconY, iconSize, iconSize);
            }
        }

        main.KillTracker kt = main.KillTracker.getInstance();
        boolean isFinn = p.getName().equals("Finn");
        int kills = isFinn ? kt.getFinnKills() : kt.getJakeKills();
        int coinsP = isFinn ? kt.getFinnCoins() : kt.getJakeCoins();
        g.setFont(new Font("Arial", Font.BOLD, 11));
        g.setColor(new Color(255, 220, 80));
        g.drawString("Kills: " + kills + "  Coins: " + coinsP, px + 10, py + 62);
    }

    private void drawCoinsUI(Graphics g) {
        String coinStr = "x " + totalCoins;
        g.setFont(new Font("Arial", Font.BOLD, 18));
        int cw = g.getFontMetrics().stringWidth(coinStr);
        int totalW = (coinIcon != null ? 26 : 0) + cw + 8;

        int cx = Game.WIDTH / 2 - totalW / 2;
        int cy = Game.HEIGHT - 50;

        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(cx - 8, cy - 20, totalW + 16, 30, 10, 10);

        if (coinIcon != null) {
            g.drawImage(coinIcon, cx, cy - 18, 22, 22, null);
            cx += 26;
        }
        g.setColor(new Color(255, 215, 0));
        g.drawString(coinStr, cx, cy);
    }

    private void drawHints(Graphics g) {
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(new Color(200, 200, 200, 160));

        String hintLeft = "[F] Atac Finn";
        String hintRight = "[G] Fireball Jake";
        String hintShop = "[B] Shop";

        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(8, Game.HEIGHT - 28, 140, 20, 6, 6);
        g.fillRoundRect(Game.WIDTH - 168, Game.HEIGHT - 28, 160, 20, 6, 6);
        g.fillRoundRect(Game.WIDTH / 2 - 40, Game.HEIGHT - 28, 80, 20, 6, 6);

        g.setColor(new Color(200, 200, 200));
        g.drawString(hintLeft, 14, Game.HEIGHT - 13);
        g.drawString(hintRight, Game.WIDTH - 162, Game.HEIGHT - 13);
        g.drawString(hintShop, Game.WIDTH / 2 - 34, Game.HEIGHT - 13);
    }

    private void drawWaveMessage(Graphics g) {
        float alpha = Math.min(1f, waveMessageTimer / 40f);
        int a = (int) (alpha * 255);

        g.setFont(new Font("Arial", Font.BOLD, 52));
        int mw = g.getFontMetrics().stringWidth(waveMessage);
        int mx = Game.WIDTH / 2 - mw / 2;
        int my = Game.HEIGHT / 2 - 20;

        g.setColor(new Color(0, 0, 0, (int) (a * 0.7f)));
        g.drawString(waveMessage, mx + 3, my + 3);

        Color textColor = waveMessage.startsWith("VICTORIE")
                ? new Color(100, 255, 100, a)
                : new Color(255, 220, 50, a);
        g.setColor(textColor);
        g.drawString(waveMessage, mx, my);
    }

    public void restoreWave(int wave) {
        if (wave < 1 || wave > MAX_WAVES) return;
        minions.clear();
        waveCount = wave;
        waveActive = true;
        switch (wave) {
            case 1 -> spawnWave1();
            case 2 -> spawnWave2();
            case 3 -> spawnWave3();
        }
        System.out.println("[Level1_2] Wave restaurata: " + wave);
    }

    public void restoreEnemyHps(int[] hps) {
        if (hps == null || hps.length == 0) return;
        for (int i = 0; i < Math.min(hps.length, minions.size()); i++) {
            if (hps[i] <= 0) minions.get(i).kill();
            else minions.get(i).setHealth(hps[i]);
        }
    }

    public void restoreCoins(int coins) {
        this.totalCoins = coins;
        shop.setCoinsValue(coins);
    }

    @Override
    public void handleInput(KeyEvent e) {
        if (e.getID() == KeyEvent.KEY_PRESSED) {

            handleSaveLoadKeys(e);

            if (e.getKeyCode() == KeyEvent.VK_B) {
                shop.toggle();
                return;
            }

            if (shop.isOpen()) {
                shop.handleKey(e.getKeyCode());
                return;
            }

            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                game.setCurrentState(new states.PauseState(game, this));
                return;
            }

            if (e.getKeyCode() == KeyEvent.VK_F) {
                game.getFinn().performSwordAttack(minions);
            }

            if (e.getKeyCode() == KeyEvent.VK_G) {
                game.getJake().shootFireball(minions);
            }

            game.getFinn().handleKeyPress(e.getKeyCode());
            game.getJake().handleKeyPress(e.getKeyCode());

        } else if (e.getID() == KeyEvent.KEY_RELEASED) {
            game.getFinn().handleKeyRelease(e.getKeyCode());
            game.getJake().handleKeyRelease(e.getKeyCode());
        }
    }
}
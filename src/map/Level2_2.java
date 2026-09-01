package map;

import enemy.Lich;
import game.Finn;
import game.Jake;
import graphics.Assets;
import main.Game;
import player.CollisionDetector;
import states.DeathState;
import states.State;
import database.SaveData;
import exception.LevelLoadException;
import exception.DeathException;


import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class Level2_2 extends State {

    // Tiled flip masks
    private static final long TILED_FLIP_H  = 0x80000000L;
    private static final long TILED_FLIP_V  = 0x40000000L;
    private static final long TILED_FLIP_D  = 0x20000000L;
    private static final long TILED_ID_MASK = 0x1FFFFFFFL;

    private static final java.util.Set<Integer> SOLID_BASE_IDS =
            new java.util.HashSet<>(java.util.Arrays.asList(1,2,3,4));

    private static final int TILE_W = Game.WIDTH  / 32;
    private static final int TILE_H = Game.HEIGHT / 20;

    // Harta
    private long[][] tileMap;
    private int mapRows, mapCols;
    private List<Rectangle> platformTiles = new ArrayList<>();

    // Entitati
    private Finn finn;
    private Jake jake;
    private Lich lich;

    // Spawn defaults
    private static final float DEF_FINN_X = 3 * TILE_W;
    private static final float DEF_FINN_Y = 16 * TILE_H - 100;
    private static final float DEF_JAKE_X = 4 * TILE_W;
    private static final float DEF_JAKE_Y = 16 * TILE_H - 100;
    private static final float DEF_LICH_X = 26 * TILE_W;
    private static final float DEF_LICH_Y =  5 * TILE_H;

    // Rune
    private List<RuneTile> runes = new ArrayList<>();       // rune Finn
    private List<RuneTile> runesJake = new ArrayList<>();   // rune Jake
    private boolean bothRunesActivated = false;
    private boolean bothJakeRunesActivated = false;

    private enum LichPhase { WAITING_RUNES, APPEARING, IDLE_WAIT, FIGHTING }
    private LichPhase lichPhase = LichPhase.WAITING_RUNES;

    // Animatie aparitie Lich
    private int lichAppearFrame = 0;
    private int lichAppearAnimTimer = 0;
    private static final int LICH_APPEAR_ANIM_SPEED = 8; // ticks per frame (~7fps la 60fps)

    // Timere (in milisecunde)
    private long lichAppearStartTime  = 0;
    private static final long APPEAR_DURATION_MS = 1500;
    private long lichIdleStartTime    = 0;
    private static final long IDLE_WAIT_MS = 2000;

    // Stare
    private boolean levelComplete   = false;
    private int     victoryTimer    = 0;
    private static final int VICTORY_DISPLAY = 180;
    private long    startTime;
    private String  timeStr = "00:00";

    // flag pentru atacul lui finn
    private boolean finnHitLichThisAttack = false;

    // Platform tile cache
    private List<PlatformTile> platformTileCache = null;

    // configurare locala pentru notificare de save
    private boolean showSaveMessage = false;
    private int saveMessageTimer = 0;
    private int savedSlot = 1;

    public Level2_2(Game game) {
        super(game);

        long[][] loadedMap;
        try {
            loadedMap = loadCSV("/map/mapa_level2_2.csv"); // MODIFICAT
        } catch (LevelLoadException e) {
            System.err.println("[Level2_2] " + e.getMessage());
            e.printStackTrace();
            loadedMap = new long[0][0];
        }
        tileMap = loadedMap;
        mapRows = tileMap.length;
        mapCols = (mapRows > 0) ? tileMap[0].length : 0;
        parseMap();
        startTime = System.currentTimeMillis();
        main.AudioManager.getInstance().stopMusic();
        main.AudioManager.getInstance().playMusic("boss");
    }

    // Parse map
    private void parseMap() {
        platformTiles.clear();

        for (int row = 0; row < mapRows; row++) {
            for (int col = 0; col < mapCols; col++) {
                long raw  = tileMap[row][col];
                int  base = (int)(raw & TILED_ID_MASK);
                int  wx   = col * TILE_W;
                int  wy   = row * TILE_H;

                if (SOLID_BASE_IDS.contains(base)) {
                    platformTiles.add(new Rectangle(wx, wy, TILE_W, TILE_H));
                }
            }
        }

        // Инициализация Finn и Jake 2-го уровня (Включаем Top-Down режим!)
        finn = new Finn(DEF_FINN_X, DEF_FINN_Y);
        finn.setLevel(2);
        finn.setTopDownMode(true);

        jake = new Jake(DEF_JAKE_X, DEF_JAKE_Y);
        jake.setLevel(2);
        jake.setTopDownMode(true);

        // Hardcore mode
        if (main.Game.hardcoreMode) {
            finn.setHealth(1);
            jake.setHealth(1);
        } else {
            finn.setHealth(5);
            jake.setHealth(5);
        }

        // Lich se creeaza la pozitia sa
        lich = new Lich(DEF_LICH_X, DEF_LICH_Y);

        // Rune Finn (activate cu E)
        runes.add(new RuneTile(6  * TILE_W, 14 * TILE_H, 50, 50, 'A', Assets.runeZ));
        runes.add(new RuneTile(22 * TILE_W, 14 * TILE_H, 50, 50, 'B', Assets.runeE));

        // Rune Jake (activate cu N)
        runesJake.add(new RuneTile(6  * TILE_W, 12 * TILE_H, 50, 50, 'C', Assets.runeZ));
        runesJake.add(new RuneTile(22 * TILE_W, 12 * TILE_H, 50, 50, 'D', Assets.runeE));
    }

    // UPDATE
    @Override
    public void update() {
        if (showSaveMessage) {
            saveMessageTimer--;
            if (saveMessageTimer <= 0) {
                showSaveMessage = false;
            }
        }

        // După moartea Lich-ului păstrăm ecranul de victorie pentru câteva frame-uri,
        // apoi trecem la scoreboard. Nu putem ieși imediat din update(), deoarece
        // victoryTimer trebuie să ajungă la VICTORY_DISPLAY.
        if (levelComplete) {
            victoryTimer++;
            if (victoryTimer >= VICTORY_DISPLAY) {
                game.setCurrentState(new states.ScoreBoardState(game));
            }
            return;
        }

        // Update playeri intotdeauna
        finn.update(toPlatformTileList(), emptyDoors(), emptyLava(), emptyChests());
        jake.update(toPlatformTileList(), emptyDoors(), emptyLava(), emptyChests());

        try {
            CollisionDetector.resolve(finn, toPlatformTileList(), emptyDoors(), emptyLava(), emptyChests());
            CollisionDetector.resolve(jake, toPlatformTileList(), emptyDoors(), emptyLava(), emptyChests());
        } catch (DeathException e) {
            System.out.println("[Level2_2] " + e.getMessage());
            main.AudioManager.getInstance().stopMusic();
            game.setCurrentState(new DeathState(game, "Level2_2"));
            return;
        }
        // Update proiectile Jake
        jake.updateFireballs(null);

        // Update timer afisat
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        timeStr = String.format("%02d:%02d", elapsed / 60, elapsed % 60);

        // Logica faze Lich
        switch (lichPhase) {
            case WAITING_RUNES:
                updateRunePhase();
                break;

            case APPEARING:
                if (System.currentTimeMillis() - lichAppearStartTime >= APPEAR_DURATION_MS) {
                    lichPhase = LichPhase.IDLE_WAIT;
                    lichIdleStartTime = System.currentTimeMillis();
                }
                break;

            case IDLE_WAIT:
                if (System.currentTimeMillis() - lichIdleStartTime >= IDLE_WAIT_MS) {
                    lichPhase = LichPhase.FIGHTING;
                }
                break;

            case FIGHTING:
                updateFightPhase();
                break;
        }

        // Verifica moarte jucatori
        if (!finn.isAlive() || !jake.isAlive()) {
            main.AudioManager.getInstance().stopMusic();
            game.setCurrentState(new DeathState(game, "Level2_2"));
        }
    }

    private void updateRunePhase() {
        int activatedFinn = 0;
        for (RuneTile rune : runes) {
            if (rune.isActivated()) activatedFinn++;
        }
        if (activatedFinn >= 2) bothRunesActivated = true;

        int activatedJake = 0;
        for (RuneTile rune : runesJake) {
            if (rune.isActivated()) activatedJake++;
        }
        if (activatedJake >= 2) bothJakeRunesActivated = true;

        if (bothRunesActivated && bothJakeRunesActivated) {
            lichPhase = LichPhase.APPEARING;
            lichAppearStartTime = System.currentTimeMillis();
        }
    }

    private void activateRuneJake() {
        Rectangle jakeBounds = jake.getBounds();
        for (RuneTile rune : runesJake) {
            if (!rune.isActivated() && jakeBounds.intersects(rune.getBounds())) {
                rune.setActivated(true);
                return;
            }
        }
    }

    private void updateFightPhase() {
        lich.update(finn, jake, platformTiles);

        if (!lich.isAlive()) {
            if (!levelComplete) {
                levelComplete = true;
                main.AudioManager.getInstance().stopMusic();
                main.AudioManager.getInstance().playSFX("victory");

                if (lich.getHitsFromFinn() >= lich.getHitsFromJake()) {
                    main.KillTracker.getInstance().addFinnKill("Level2_2");
                } else {
                    main.KillTracker.getInstance().addJakeKill("Level2_2");
                }
            }
            victoryTimer++;
            if (victoryTimer >= VICTORY_DISPLAY) {
                game.setCurrentState(new states.ScoreBoardState(game));
            }
            return;
        }

        // Fireball Jake loveste Lich
        for (game.Fireball fb : jake.getFireballs()) {
            if (fb.isActive() && fb.getBounds().intersects(lich.getBounds())) {
                lich.takeHitFromJake();
                fb.deactivate();
            }
        }

        // Sabia Finn loveste Lich
        Rectangle swordRange = finn.isFacingRight()
                ? new Rectangle((int)finn.getX() + Finn.WIDTH - 10, (int)finn.getY() + 10, 60, Finn.HEIGHT - 20)
                : new Rectangle((int)finn.getX() - 60, (int)finn.getY() + 10, 60, Finn.HEIGHT - 20);

        if (finn.isAttackingNow()) {
            if (!finnHitLichThisAttack && swordRange.intersects(lich.getBounds())) {
                lich.takeHitFromFinn();
                finnHitLichThisAttack = true;
            }
        } else {
            finnHitLichThisAttack = false;
        }
    }

    // DRAW
    @Override
    public void draw(Graphics g) {
        if (Assets.bg_loadL2_2 != null)
            g.drawImage(Assets.bg_loadL2_2, 0, 0, Game.WIDTH, Game.HEIGHT, null);
        else {
            g.setColor(new Color(10, 0, 30));
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        }

        drawTiles(g);

        if (!bothRunesActivated) {
            for (RuneTile rune : runes) rune.draw(g);
        }
        if (!bothJakeRunesActivated) {
            for (RuneTile rune : runesJake) rune.draw(g);
        }

        switch (lichPhase) {
            case APPEARING:
                drawLichAppearing(g);
                break;
            case IDLE_WAIT:
                drawLichIdle(g);
                break;
            case FIGHTING:
                lich.draw(g);
                break;
            default:
                break;
        }

        jake.drawFireballs(g);
        finn.draw(g);
        jake.draw(g);

        drawHUD(g);

        if (showSaveMessage) {
            g.setFont(new Font("Arial", Font.BOLD, 18));
            String text = "Joc salvat (slot " + savedSlot + ")";

            FontMetrics fm = g.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int paddingX = 14;
            int paddingY = 10;

            int rectW = textWidth + (paddingX * 2);
            int rectH = fm.getHeight() + paddingY;
            int rectX = Game.WIDTH - rectW - 20;
            int rectY = Game.HEIGHT - rectH - 35;

            g.setColor(new Color(5, 5, 10, 230));
            g.fillRoundRect(rectX, rectY, rectW, rectH, 10, 10);

            g.setColor(new Color(255, 235, 0));
            g.drawString(text, rectX + paddingX, rectY + fm.getAscent() + (paddingY / 2));
        }

        if (levelComplete) drawVictory(g);
    }

    private void drawLichAppearing(Graphics g) {
        if (Assets.lichA == null || Assets.lichA.length == 0) return;

        lichAppearAnimTimer++;
        if (lichAppearAnimTimer >= LICH_APPEAR_ANIM_SPEED) {
            lichAppearAnimTimer = 0;
            if (lichAppearFrame < Assets.lichA.length - 1) {
                lichAppearFrame++;
            }
        }

        BufferedImage frame = Assets.lichA[lichAppearFrame];
        if (frame == null) return;

        g.drawImage(frame, (int) DEF_LICH_X, 4*TILE_H, 250, 250, null);
    }

    private void drawLichIdle(Graphics g) {
        lich.draw(g);
    }

    private void drawTiles(Graphics g) {
        for (int row = 0; row < mapRows; row++) {
            for (int col = 0; col < mapCols; col++) {
                long raw  = tileMap[row][col];
                int  base = (int)(raw & TILED_ID_MASK);
                boolean flipH = (raw & TILED_FLIP_H) != 0;
                boolean flipV = (raw & TILED_FLIP_V) != 0;
                boolean flipD = (raw & TILED_FLIP_D) != 0;

                BufferedImage img = getTileImage(base);
                if (img == null) continue;

                drawTileTransformed(g, img,
                        col * TILE_W, row * TILE_H,
                        flipH, flipV, flipD);
            }
        }
    }

    private BufferedImage getTileImage(int baseId) {
        switch (baseId) {
            case 1:  return Assets.tileUp;
            case 2:  return Assets.tilePA;
            case 3:  return Assets.tileMJ;
            case 4:  return Assets.tileM;
            case 5:  return Assets.tilePA;
            case 6:  return Assets.tile3;
            case 7:  return Assets.tile4;
            case 8:  return Assets.tile1_3;
            default: return null;
        }
    }

    private void drawTileTransformed(Graphics g, BufferedImage img,
                                     int wx, int wy,
                                     boolean flipH, boolean flipV, boolean flipD) {
        Graphics2D g2  = (Graphics2D) g;
        java.awt.geom.AffineTransform old = g2.getTransform();
        java.awt.geom.AffineTransform at  = new java.awt.geom.AffineTransform(old);

        if (flipD) {
            at.translate(wx + TILE_W, wy);
            at.rotate(Math.PI / 2);
            if (flipH) { at.translate(TILE_H, 0); at.scale(-1, 1); }
            if (flipV) { at.translate(0, TILE_W); at.scale(1, -1); }
            g2.setTransform(at);
            g2.drawImage(img, 0, 0, TILE_H, TILE_W, null);
        } else {
            at.translate(wx, wy);
            if (flipH) { at.translate(TILE_W, 0); at.scale(-1, 1); }
            if (flipV) { at.translate(0, TILE_H); at.scale(1, -1); }
            g2.setTransform(at);
            g2.drawImage(img, 0, 0, TILE_W, TILE_H, null);
        }

        g2.setTransform(old);
    }

    private void drawHUD(Graphics g) {
        int maxHpAfisat = main.Game.hardcoreMode ? 1 : 5;

        drawHpBar(g, 20, 60, finn.getHealth(), maxHpAfisat, new Color(0, 200, 255), "Finn");
        drawHpBar(g, 20, 82, jake.getHealth(), maxHpAfisat, new Color(255, 160, 0), "Jake");

        main.KillTracker kt = main.KillTracker.getInstance();
        g.setFont(new Font("Arial", Font.BOLD, 11));
        g.setColor(new Color(255, 220, 80));
        g.drawString("Finn: " + kt.getFinnKills() + " kills", 20, 106);
        g.drawString("Jake: " + kt.getJakeKills() + " kills", 20, 120);

        if (lichPhase == LichPhase.WAITING_RUNES) {
            int activatedFinn = 0, activatedJake = 0;
            for (RuneTile r : runes)     if (r.isActivated()) activatedFinn++;
            for (RuneTile r : runesJake) if (r.isActivated()) activatedJake++;

            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.setColor(new Color(200, 150, 255));
            String runeStatus = "Rune Finn: " + activatedFinn + "/2   Rune Jake: " + activatedJake + "/2";
            int rsw = g.getFontMetrics().stringWidth(runeStatus);
            g.drawString(runeStatus, Game.WIDTH / 2 - rsw / 2, Game.HEIGHT - 30);

            g.setFont(new Font("Arial", Font.PLAIN, 11));
            g.setColor(new Color(255, 255, 255, 140));
            g.drawString("Finn: E(runa)  |  Jake: N(runa)", 10, Game.HEIGHT - 10);
        }

        if (lichPhase == LichPhase.IDLE_WAIT) {
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(new Color(220, 100, 255));
            String warn = "Lich se trezeste...";
            int ww = g.getFontMetrics().stringWidth(warn);
            g.drawString(warn, Game.WIDTH / 2 - ww / 2, Game.HEIGHT - 30);
        }

        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.setColor(new Color(255, 255, 255, 140));
        g.drawString("Finn: WASD + F(atac)  |  Jake: SAGETI + M(foc)", 10, Game.HEIGHT - 10);
    }

    private void drawHpBar(Graphics g, int bx, int by,
                           int hp, int max, Color color, String label) {
        int barW = 140, barH = 14;
        float pct = Math.max(0f, hp / (float) max);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(bx, by, barW, barH, 6, 6);
        g.setColor(color);
        g.fillRoundRect(bx, by, (int)(barW * pct), barH, 6, 6);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.drawString(label + " " + hp + "/" + max, bx + barW + 6, by + 11);
    }

    private void drawVictory(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        g2.setColor(new Color(200, 150, 255));
        g2.setFont(new Font("Arial", Font.BOLD, 54));
        String msg = "LICH INVINS!";
        int w = g2.getFontMetrics().stringWidth(msg);
        g2.drawString(msg, Game.WIDTH / 2 - w / 2, Game.HEIGHT / 2 - 120);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        String sub = "Aventura s-a incheiat. Felicitari!";
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, Game.WIDTH / 2 - sw / 2, Game.HEIGHT / 2 - 75);

        main.KillTracker kt = main.KillTracker.getInstance();
        int finnK = kt.getFinnKills();
        int jakeK = kt.getJakeKills();
        int total = finnK + jakeK;
        int finnC = kt.getFinnCoins();
        int jakeC = kt.getJakeCoins();

        int tW = 420, tH = 200;
        int tX = Game.WIDTH / 2 - tW / 2;
        int tY = Game.HEIGHT / 2 - 50;

        g2.setColor(new Color(10, 5, 30, 200));
        g2.fillRoundRect(tX, tY, tW, tH, 16, 16);
        g2.setColor(new Color(140, 80, 220, 180));
        g2.setStroke(new java.awt.BasicStroke(2));
        g2.drawRoundRect(tX, tY, tW, tH, 16, 16);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(new Color(200, 170, 255));
        g2.drawString("JUCATOR",  tX + 20,        tY + 28);
        g2.setColor(new Color(120, 220, 255));
        g2.drawString("FINN",     tX + tW/2 - 60, tY + 28);
        g2.setColor(new Color(255, 200, 100));
        g2.drawString("JAKE",     tX + tW/2 + 40, tY + 28);

        g2.setColor(new Color(100, 60, 180, 150));
        g2.drawLine(tX + 10, tY + 36, tX + tW - 10, tY + 36);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g2.setColor(new Color(200, 180, 240));
        g2.drawString("Inamici ucisi:", tX + 20, tY + 70);
        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        g2.setColor(new Color(120, 220, 255));
        g2.drawString(String.valueOf(finnK), tX + tW/2 - 55, tY + 72);
        g2.setColor(new Color(255, 200, 100));
        g2.drawString(String.valueOf(jakeK), tX + tW/2 + 45, tY + 72);

        g2.setColor(new Color(80, 50, 140, 100));
        g2.drawLine(tX + 10, tY + 82, tX + tW - 10, tY + 82);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g2.setColor(new Color(200, 180, 240));
        g2.drawString("Coins:", tX + 20, tY + 100);
        g2.setFont(new Font("Monospaced", Font.BOLD, 18));
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(String.valueOf(finnC), tX + tW/2 - 55, tY + 100);
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(String.valueOf(jakeC), tX + tW/2 + 45, tY + 100);

        g2.setColor(new Color(80, 50, 140, 100));
        g2.drawLine(tX + 10, tY + 110, tX + tW - 10, tY + 110);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
        g2.setColor(new Color(180, 255, 180));
        g2.drawString("Total kills: " + total, tX + 20, tY + 130);

        String mvp = finnK > jakeK ? "Finn" : jakeK > finnK ? "Jake" : "Egalitate";
        g2.setColor(new Color(255, 220, 80));
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("MVP: " + mvp, tX + 20, tY + 150);

        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.setColor(new Color(140, 120, 180));
        String hint = "Se redirectioneaza automat...";
        int hw = g2.getFontMetrics().stringWidth(hint);
        g2.drawString(hint, Game.WIDTH / 2 - hw / 2, tY + tH - 14);
    }

    @Override
    public void handleInput(KeyEvent e) {
        handleSaveLoadKeys(e);

        int type = e.getID();

        if (type == KeyEvent.KEY_PRESSED) {

            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                game.setCurrentState(new states.PauseState(game, this));
                return;
            }

            if (e.getKeyCode() == KeyEvent.VK_F) {
                finn.performSwordAttack(new ArrayList<>());
            }

            if (e.getKeyCode() == KeyEvent.VK_E) {
                if (lichPhase == LichPhase.WAITING_RUNES) {
                    activateRune();
                }
            }

            if (e.getKeyCode() == KeyEvent.VK_G) {
                jake.shootFireball(new ArrayList<>());
            }

            if (e.getKeyCode() == KeyEvent.VK_N) {
                if (lichPhase == LichPhase.WAITING_RUNES) {
                    activateRuneJake();
                }
            }

            finn.handleKeyPress(e.getKeyCode());
            jake.handleKeyPress(e.getKeyCode());

        } else if (type == KeyEvent.KEY_RELEASED) {
            finn.handleKeyRelease(e.getKeyCode());
            jake.handleKeyRelease(e.getKeyCode());
        }
    }

    private void activateRune() {
        Rectangle finnBounds = finn.getBounds();
        for (RuneTile rune : runes) {
            if (!rune.isActivated() && finnBounds.intersects(rune.getBounds())) {
                rune.setActivated(true);
                return;
            }
        }
    }

    // HELPERS
    private List<PlatformTile> toPlatformTileList() {
        if (platformTileCache == null) {
            platformTileCache = new ArrayList<>();
            for (Rectangle r : platformTiles) {
                platformTileCache.add(new PlatformTile(r.x, r.y, r.width, r.height, null));
            }
        }
        return platformTileCache;
    }

    private List<DoorTile>   emptyDoors()  { return new ArrayList<>(); }
    private List<LavaTile>   emptyLava()   { return new ArrayList<>(); }
    private List<ChestTile>  emptyChests() { return new ArrayList<>(); }

    // CSV LOADER
    private long[][] loadCSV(String path) throws LevelLoadException{
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(Level2_2.class.getResourceAsStream(path))
            );
            List<long[]> rows = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                long[] row = new long[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    String val = parts[i].trim();
                    if (!val.isEmpty()) row[i] = Long.parseLong(val);
                }
                rows.add(row);
            }
            br.close();
            return rows.toArray(new long[0][]);
        } catch (Exception e) {
            throw new LevelLoadException("Level2_2", e);

        }
    }

    @Override
    public void saveCurrentGame(int slot) {
        int[] lichHits = lich.isAlive()
                ? new int[]{lich.getHitsFromJake(), lich.getHitsFromFinn()}
                : new int[]{lich.getMaxJakeHits(), lich.getMaxFinnHits()};

        boolean[] runeStates = new boolean[runes.size() + runesJake.size()];
        for (int i = 0; i < runes.size(); i++)
            runeStates[i] = runes.get(i).isActivated();
        for (int i = 0; i < runesJake.size(); i++)
            runeStates[runes.size() + i] = runesJake.get(i).isActivated();

        SaveData data = new SaveData(
                slot, "Level2_2",
                finn.getX(), finn.getY(), finn.getHealth(),
                jake.getX(), jake.getY(), jake.getHealth(),
                0, 0,
                SaveData.toJsonIntArray(lichHits),
                SaveData.toJsonBoolArray(runeStates)
        );
        new database.SaveManager().saveGame(data);
        System.out.println("[Level2_2] Salvat slot=" + slot
                + " lichHits=" + SaveData.toJsonIntArray(lichHits)
                + " rune=" + SaveData.toJsonBoolArray(runeStates));
        this.savedSlot        = slot;
        this.showSaveMessage  = true;
        this.saveMessageTimer = 120;
    }

    @Override
    public void loadCurrentGame(int slot) {
        SaveData data = new database.SaveManager().loadGame(slot);
        if (data == null) {
            this.showSaveMessage  = true;
            this.saveMessageTimer = 120;
            this.savedSlot        = -1;
            return;
        }

        if (!"Level2_2".equals(data.getLevel())) {
            System.out.println("[Level2_2] Save pe alt nivel (" + data.getLevel() + ") -> redirectionare...");
            game.setCurrentState(new states.CrossLevelLoadingState(game, data));
            return;
        }

        restoreFromSave(data);

        this.showSaveMessage  = true;
        this.saveMessageTimer = 120;
        this.savedSlot        = slot;
    }

    public List<Rectangle>  getPlatformTiles() { return platformTiles; }
    public Finn             getFinn()          { return finn; }
    public Jake             getJake()          { return jake; }
    public Lich             getLich()          { return lich; }

    /**
     * Restaurare completa din SaveData.
     */
    public void restoreFromSave(database.SaveData data) {
        // Finn
        finn.setX((float) data.getPlayerX());
        finn.setY((float) data.getPlayerY());
        finn.setHealth(data.getHealth());
        finn.setTopDownMode(true);

        // Jake
        jake.setX(data.getJakeX() > 0 ? (float) data.getJakeX() : (float) data.getPlayerX() + 40);
        jake.setY(data.getJakeY() > 0 ? (float) data.getJakeY() : (float) data.getPlayerY());
        jake.setHealth(data.getJakeHealth() > 0 ? data.getJakeHealth() : jake.getHealth());
        jake.setTopDownMode(true);

        // Restaurare hits Lich
        int[] lichHits = SaveData.fromJsonIntArray(data.getEnemyHealthJson());
        if (lichHits.length >= 2) {
            lich.restoreHits(lichHits[0], lichHits[1]);
        } else if (lichHits.length == 1 && lichHits[0] <= 0) {
            lich.kill();
        }

        // Restaurare rune Finn
        boolean[] runeStates = SaveData.fromJsonBoolArray(data.getRuneStateJson());
        for (int i = 0; i < Math.min(runeStates.length, runes.size()); i++) {
            runes.get(i).setActivated(runeStates[i]);
        }

        // Restaurare rune Jake
        int offset = runes.size();
        for (int i = 0; i < runesJake.size() && (offset + i) < runeStates.length; i++) {
            runesJake.get(i).setActivated(runeStates[offset + i]);
        }

        // Recalculeaza faza Lich
        int activatedFinn = 0, activatedJake = 0;
        for (RuneTile r : runes)     if (r.isActivated()) activatedFinn++;
        for (RuneTile r : runesJake) if (r.isActivated()) activatedJake++;
        bothRunesActivated     = (activatedFinn >= 2);
        bothJakeRunesActivated = (activatedJake >= 2);
        if (bothRunesActivated && bothJakeRunesActivated
                && lichPhase == LichPhase.WAITING_RUNES) {
            lichPhase = LichPhase.FIGHTING;
        }
        platformTileCache = null;
        System.out.println("[Level2_2] Incarcat slot din SaveData | lichHits=" + data.getEnemyHealthJson()
                + " rune=" + data.getRuneStateJson());
    }
}

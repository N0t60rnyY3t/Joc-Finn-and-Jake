package map;

import game.Finn;
import game.Jake;
import map.PortalTile;
import graphics.Assets;
import main.Game;
import main.ResourceLoader;
import player.CollisionDetector;
import states.DeathState;
import states.GameState;
import database.SaveData;
import exception.LevelLoadException;
import exception.DeathException;


import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class Level2_1 extends GameState {

    private int[][] tileMap;

    private BufferedImage stoneWall;
    private BufferedImage woodPlank;
    private BufferedImage luminaWall;
    private BufferedImage lightStoneWall;

    private ArrayList<PlatformTile> solidTiles;
    private ArrayList<PlatformTile> wallTiles;
    private ArrayList<PlatformTile> floorTiles;

    private static final int TILE_W = Game.WIDTH  / 30;
    private static final int TILE_H = Game.HEIGHT / 20;

    private Finn finn2;
    private Jake jake2;

    // fog of war
    private FogOfWarEffect fog;

    // chest
    private ChestTile lightChest;

    // POPUP
    private LightGiftPopup popup;

    // stare: Jake a primit harul luminii
    private boolean jakeHasLightGift = false;

    // Timer moarte in intuneric (frames de gratie inainte sa moara)
    private static final int DARKNESS_GRACE = 120; // 2 secunde la 60fps
    private int finnDarknessTimer = 0;
    int jakeDarknessTimer = 0;

    private ArrayList<RuneTile> runes;

    private String targetWord = "ZECE";
    private String currentSequence = "";

    private boolean portalActive = false;
    private PortalTile portal;

    //hint
    private int hintIndex = 0; // 0 = înainte de cufăr, 1 = după deschidere
    private boolean hintVisible = false;

    // configurare notificare mesaj de save
    private boolean showSaveMessage = false;
    private int saveMessageTimer = 0;
    private int savedSlot = 1;

    public Level2_1(Game game) {
        super(game);
        try {
            initLevel();
        } catch (LevelLoadException e) {
            System.err.println("[Level2_1] " + e.getMessage());
            e.printStackTrace();
            tileMap = new int[0][0];
        }
        main.AudioManager.getInstance().stopMusic();
        main.AudioManager.getInstance().playMusic("dark_room_horror");
    }

    private void initLevel() throws LevelLoadException{
        tileMap        = loadCSV("/map/level2_1.csv");
        stoneWall      = ResourceLoader.getStoneWall();
        woodPlank      = ResourceLoader.getWoodPlank();
        luminaWall     = ResourceLoader.getLuminaWall();
        lightStoneWall = ResourceLoader.getLightStoneWall();

        wallTiles  = new ArrayList<>();
        floorTiles = new ArrayList<>();

        for (int row = 0; row < tileMap.length; row++) {
            for (int col = 0; col < tileMap[row].length; col++) {
                int tile = tileMap[row][col];
                int x = col * TILE_W;
                int y = row * TILE_H;

                if (tile == 3) {
                    wallTiles.add(new PlatformTile(x, y, TILE_W, TILE_H, stoneWall));
                }
                else if (tile == 4) {
                    wallTiles.add(new PlatformTile(x, y, TILE_W, TILE_H, luminaWall));
                }
                else if (tile == 5) {
                    wallTiles.add(new PlatformTile(x, y, TILE_W, TILE_H, lightStoneWall));
                }
                else if (tile == 1) {
                    floorTiles.add(new PlatformTile(x, y, TILE_W, TILE_H, woodPlank));
                }
            }
        }

        solidTiles = new ArrayList<>();
        solidTiles.addAll(wallTiles);

        // Инициализация Finn и Jake для Level 2 Top-Down
        finn2 = new Finn(3 * TILE_W, 16 * TILE_H - 100);
        finn2.setLevel(2);
        finn2.setTopDownMode(true); // Включаем режим движения во все стороны без гравитации

        jake2 = new Jake(4 * TILE_W, 16 * TILE_H - 100);
        jake2.setLevel(2);
        jake2.setTopDownMode(true); // Включаем режим движения во все стороны без гравитации

        // === HARDCORE MODE ===
        if (main.Game.hardcoreMode) {
            finn2.setHealth(1);
            jake2.setHealth(1);
        } else {
            finn2.setHealth(3);
            jake2.setHealth(3);
        }

        // Fog of War
        fog = new FogOfWarEffect(Game.WIDTH, Game.HEIGHT);

        // Chest cu harul luminii
        lightChest = new ChestTile(3 * TILE_W, 2.5f * TILE_H, "light_gift");

        // Popup
        popup = new LightGiftPopup(
                "Har primit!",
                "Jake a primit harul luminii acum. Poate merge prin intuneric nevatamat."
        );

        // Rune
        runes = new ArrayList<>();
        runes.add(new RuneTile(15 * TILE_W, 3  * TILE_H, 50, 50, 'Z', Assets.runeZ));
        runes.add(new RuneTile(25 * TILE_W, 10 * TILE_H, 50, 50, 'E', Assets.runeE));
        runes.add(new RuneTile(11 * TILE_W, 15 * TILE_H, 50, 50, 'C', Assets.runeC));
        runes.add(new RuneTile(15 * TILE_W, 10 * TILE_H, 50, 50, 'E', Assets.runeE));

        // Portal
        portal = new PortalTile(26 * TILE_W, 2 * TILE_H, TILE_W * 3, TILE_H * 5, Assets.portalFrames);
    }

    @Override
    public void update() {
        if (showSaveMessage) {
            saveMessageTimer--;
            if (saveMessageTimer <= 0) {
                showSaveMessage = false;
            }
        }

        if (popup.isVisible()) {
            popup.update();
            return;
        }

        // 1. Update playeri
        finn2.update(solidTiles, null, null, null);
        jake2.update(solidTiles, null, null, null);

        try {
            CollisionDetector.resolve(finn2, solidTiles, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
            CollisionDetector.resolve(jake2, solidTiles, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

            jake2.updateFireballs(null);
            updateFogLights();
            checkChestInteraction();
            checkDarknessDeaths();
        } catch (DeathException e) {
            System.out.println("[Level2_1] " + e.getMessage());
            main.AudioManager.getInstance().stopMusic();
            game.setCurrentState(new DeathState(game, "Level2_1"));
            return;
        }


        // 5. Verifica moarte normala
        if (!finn2.isAlive() || !jake2.isAlive()) {
            main.AudioManager.getInstance().stopMusic();
            game.setCurrentState(new DeathState(game, "Level2_1"));
        }

        if (portalActive) {
            portal.update();
        }
        if (portalActive && finn2.getBounds().intersects(portal.getBounds())) {
            game.setCurrentState(new Level2_2_Loading(game));
        }
    }

    private void updateFogLights() {
        fog.clearLights();

        for (int row = 0; row < tileMap.length; row++) {
            for (int col = 0; col < tileMap[row].length; col++) {
                if (tileMap[row][col] == 4) {
                    float cx = col * TILE_W + TILE_W / 2f;
                    float cy = row * TILE_H + TILE_H / 2f;
                    fog.addRectLight(cx - TILE_W, cy - TILE_H, TILE_W * 4f, TILE_H * 4f);
                }
            }
        }

        if (jakeHasLightGift) {
            float jakeCX = jake2.getX() + 42f;
            float jakeCY = jake2.getY() + 42f;
            fog.addLight(jakeCX, jakeCY, 150f);
        }

        for (RuneTile rune : runes) {
            if (rune.isActivated()) {
                float runeCX = rune.getBounds().x + rune.getBounds().width / 2f;
                float runeCY = rune.getBounds().y + rune.getBounds().height / 2f;
                fog.addLight(runeCX, runeCY, 100f);
            }
        }
    }

    private void checkChestInteraction() {
        if (lightChest.isOpen()) return;

        Rectangle jakeBounds  = jake2.getBounds();
        Rectangle chestBounds = lightChest.getBounds();

        if (jakeBounds.intersects(chestBounds)) {
            jake2.setVelX(0);
            jake2.setVelY(0);

            lightChest.open();
            jakeHasLightGift = true;
            popup.show();
            hintIndex = 1;
        }
    }

    private void checkDarknessDeaths() throws DeathException{
        float finnCX = finn2.getX() + 42f;
        float finnCY = finn2.getY() + 42f;
        boolean finnInLight = fog.isIlluminated(finnCX, finnCY);

        if (!finnInLight) {
            finnDarknessTimer++;
            if (finnDarknessTimer >= DARKNESS_GRACE) {
                finn2.kill();
                throw new DeathException(finn2.getName() + " a murit in intuneric!", DeathException.Cause.DARKNESS); // MODIFICAT

            }
        } else {
            finnDarknessTimer = 0;
        }

        if (!jakeHasLightGift) {
            float jakeCX = jake2.getX() + 42f;
            float jakeCY = jake2.getY() + 42f;
            boolean jakeInLight = fog.isIlluminated(jakeCX, jakeCY);

            if (!jakeInLight) {
                jakeDarknessTimer++;
                if (jakeDarknessTimer >= DARKNESS_GRACE) {
                    jake2.kill();
                    throw new DeathException(jake2.getName() + " a murit in intuneric!", DeathException.Cause.DARKNESS); // MODIFICAT

                }
            } else {
                jakeDarknessTimer = 0;
            }
        } else {
            jakeDarknessTimer = 0;
        }
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

        for (int row = 0; row < tileMap.length; row++) {
            for (int col = 0; col < tileMap[row].length; col++) {
                int tile = tileMap[row][col];
                int x = col * TILE_W;
                int y = row * TILE_H;

                BufferedImage img = switch (tile) {
                    case 1 -> woodPlank;
                    case 3 -> stoneWall;
                    case 4 -> luminaWall;
                    case 5 -> lightStoneWall;
                    default -> null;
                };

                if (img != null) {
                    g.drawImage(img, x, y, TILE_W, TILE_H, null);
                }
            }
        }

        for (RuneTile rune : runes) {
            rune.draw(g);
        }

        if (portalActive) {
            portal.draw(g);
        }

        lightChest.draw(g);

        jake2.drawFireballs(g);
        finn2.draw(g);
        jake2.draw(g);

        fog.draw(g);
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

        popup.draw(g, Game.WIDTH, Game.HEIGHT);
    }

    private void drawHUD(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString("Finn HP: " + finn2.getHealth(), 10, 20);
        g.drawString("Jake HP: " + jake2.getHealth(), 10, 36);

        if (jakeHasLightGift) {
            g.setColor(new Color(200, 220, 255));
            g.setFont(new Font("Arial", Font.BOLD, 11));
            g.drawString("Jake: Harul Luminii", 10, 52);
        }

        if (finnDarknessTimer > DARKNESS_GRACE / 2) {
            float ratio = (float) finnDarknessTimer / DARKNESS_GRACE;
            g.setColor(new Color(255, 50, 50, (int)(200 * ratio)));
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("Finn este in intuneric!", Game.WIDTH / 2 - 100, 30);
        }
        if (!jakeHasLightGift && jakeDarknessTimer > DARKNESS_GRACE / 2) {
            float ratio = (float) jakeDarknessTimer / DARKNESS_GRACE;
            g.setColor(new Color(255, 50, 50, (int)(200 * ratio)));
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("Jake este in intuneric!", Game.WIDTH / 2 - 100, 50);
        }

        drawHint(g);
    }

    private void drawHint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();

        int x = 10;
        int y = Game.HEIGHT - 80;

        g2d.setColor(new Color(255, 230, 100, 80));
        g2d.fillOval(x, y, 40, 40);

        g2d.setColor(new Color(255, 220, 0, 180));
        g2d.fillOval(x + 10, y + 10, 20, 20);

        if (hintVisible) {
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.setColor(new Color(255, 255, 255, 220));

            String hint;
            if (hintIndex == 0) {
                hint = "Este un cufar in camera, oare ce este in el?";
            } else {
                hint = "Finn poate folosi si tasta E. Oare care este nota pe care speram sa o primim la PAOO?";
            }

            g2d.drawString(hint, x + 50, y + 25);
        }

        g2d.dispose();
    }

    @Override
    public void handleInput(KeyEvent e) {
        handleSaveLoadKeys(e);

        if (popup.isVisible()) {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                popup.handleKey(e.getKeyCode());
            }
            return;
        }

        if (e.getID() == KeyEvent.KEY_PRESSED) {
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                game.setCurrentState(new states.PauseState(game, this));
                return;
            }

            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                finn2.performSwordAttack(new ArrayList<>());
            }
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                jake2.shootFireball(new ArrayList<>());
            }

            if (e.getKeyCode() == KeyEvent.VK_E) {
                activateRune();
            }

            finn2.handleKeyPress(e.getKeyCode());
            jake2.handleKeyPress(e.getKeyCode());

        } else if (e.getID() == KeyEvent.KEY_RELEASED) {
            finn2.handleKeyRelease(e.getKeyCode());
            jake2.handleKeyRelease(e.getKeyCode());
        }
    }

    private void activateRune() {
        Rectangle finnBounds = finn2.getBounds();

        for (RuneTile rune : runes) {
            if (finnBounds.intersects(rune.getBounds()) && !rune.isActivated()) {
                currentSequence += rune.getLetter();
                rune.setActivated(true);

                if (!targetWord.startsWith(currentSequence)) {
                    resetRunes();
                    return;
                }

                if (currentSequence.equals(targetWord)) {
                    portalActive = true;
                }

                return;
            }
        }
    }

    private void resetRunes() {
        currentSequence = "";
        for (RuneTile rune : runes) {
            rune.setActivated(false);
        }
    }

    private int[][] loadCSV(String path) throws LevelLoadException{
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(Level2_1.class.getResourceAsStream(path))
            );
            java.util.List<int[]> rows = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                int[] row = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    String val = parts[i].trim();
                    if (!val.isEmpty()) row[i] = Integer.parseInt(val);
                }
                rows.add(row);
            }
            br.close();
            return rows.toArray(new int[0][]);
        } catch (Exception e) {
            throw new LevelLoadException("Level2_1", e);
        }
    }

    public void handleMouseClick(int mouseX, int mouseY) {
        int x = 10;
        int y = Game.HEIGHT - 80;

        Rectangle hintButton = new Rectangle(x, y, 40, 40);

        if (hintButton.contains(mouseX, mouseY)) {
            hintVisible = !hintVisible;
        }
    }

    @Override
    public void saveCurrentGame(int slot) {
        boolean[] runeStates = new boolean[runes.size()];
        for (int i = 0; i < runes.size(); i++) {
            runeStates[i] = runes.get(i).isActivated();
        }
        SaveData data = new SaveData(
                slot, "Level2_1",
                finn2.getX(), finn2.getY(), finn2.getHealth(),
                jake2.getX(), jake2.getY(), jake2.getHealth(),
                0, 0,
                "[]",
                SaveData.toJsonBoolArray(runeStates)
        );
        new database.SaveManager().saveGame(data);
        System.out.println("[Level2_1] Salvat slot=" + slot + " rune=" + SaveData.toJsonBoolArray(runeStates));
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
        if (!"Level2_1".equals(data.getLevel())) {
            System.out.println("[Level2_1] Save pe alt nivel (" + data.getLevel() + ") -> redirectionare...");
            game.setCurrentState(new states.CrossLevelLoadingState(game, data));
            return;
        }
        finn2.setX((float) data.getPlayerX());
        finn2.setY((float) data.getPlayerY());
        finn2.setHealth(data.getHealth());

        jake2.setX(data.getJakeX() > 0 ? (float) data.getJakeX() : (float) data.getPlayerX() + 40);
        jake2.setY(data.getJakeY() > 0 ? (float) data.getJakeY() : (float) data.getPlayerY());
        jake2.setHealth(data.getJakeHealth() > 0 ? data.getJakeHealth() : jake2.getHealth());

        boolean[] runeStates = SaveData.fromJsonBoolArray(data.getRuneStateJson());
        for (int i = 0; i < Math.min(runeStates.length, runes.size()); i++) {
            runes.get(i).setActivated(runeStates[i]);
        }

        currentSequence = "";
        for (RuneTile rune : runes) {
            if (rune.isActivated()) currentSequence += rune.getLetter();
        }
        if (currentSequence.equals(targetWord)) portalActive = true;
        System.out.println("[Level2_1] Incarcat slot=" + slot + " rune=" + data.getRuneStateJson());
        this.showSaveMessage  = true;
        this.saveMessageTimer = 120;
        this.savedSlot        = slot;
    }

    public void restoreFromSave(database.SaveData data) {
        finn2.setX((float) data.getPlayerX());
        finn2.setY((float) data.getPlayerY());
        finn2.setHealth(data.getHealth());

        jake2.setX(data.getJakeX() > 0 ? (float) data.getJakeX() : (float) data.getPlayerX() + 40);
        jake2.setY(data.getJakeY() > 0 ? (float) data.getJakeY() : (float) data.getPlayerY());
        jake2.setHealth(data.getJakeHealth() > 0 ? data.getJakeHealth() : jake2.getHealth());

        boolean[] runeStates = database.SaveData.fromJsonBoolArray(data.getRuneStateJson());
        for (int i = 0; i < Math.min(runeStates.length, runes.size()); i++) {
            runes.get(i).setActivated(runeStates[i]);
        }

        currentSequence = "";
        for (RuneTile rune : runes) {
            if (rune.isActivated()) currentSequence += rune.getLetter();
        }
        if (currentSequence.equals(targetWord)) portalActive = true;
        System.out.println("[Level2_1] restoreFromSave: rune=" + data.getRuneStateJson());
    }
}
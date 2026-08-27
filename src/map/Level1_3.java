package map;

import enemy.HarapAlb;
import game.Finn;
import game.Jake;
import game.HarapAlbMinion;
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

public class Level1_3 extends GameState {

    private BufferedImage background;
    private BufferedImage stoneTile;
    private int[][] tileMap;
    private ArrayList<PlatformTile> platforms;

    private static final int TILE_W = Game.WIDTH  / 30;
    private static final int TILE_H = Game.HEIGHT / 20;

    private boolean showEnragePopup = false;

    private HarapAlb harapAlb;
    private int harapAlbDmgFinn = 0;
    private int harapAlbDmgJake = 0;

    // faza enrage: scut + minioni
    private boolean shieldActive       = false;
    private float   shieldPercent      = 100f;
    private static final float SHIELD_DMG_FINN = 5f;
    private static final float SHIELD_DMG_JAKE = 5f;
    private boolean enragePhaseStarted = false;
    private int     harapAlbHpOnEnrage = 0;

    // Animatie scut
    private int   shieldCurrentFrame  = 0;   // 0=intreg, 1=crapat, 2=foarte crapat
    private int   shieldCrackTimer    = 0;   // timer pentru efectul de crack
    private static final int CRACK_FLASH_DURATION = 20; // ~0.33s la 60fps
    private float shieldOffsetX       = 0f;  // shake X
    private float shieldOffsetY       = 0f;  // shake Y
    private boolean shieldJustCracked = false; // a crapat acum

    // Minioni care apar in faza enrage
    private ArrayList<game.HarapAlbMinion> enrageMinions = new ArrayList<>();
    private int minionRespawnTimer = 0;
    private static final int MINION_RESPAWN_TICKS = 180; // ~3 secunde
    private boolean firstMinionSpawn = true;

    // configurare mesaj de save
    private boolean showSaveMessage = false;
    private int saveMessageTimer = 0;
    private int savedSlot = 1;

    public Level1_3(Game game) {
        super(game);
        try {
            initLevel();
        } catch (LevelLoadException e) {
            System.err.println("[Level1_3] " + e.getMessage());
            e.printStackTrace();
            tileMap   = new int[0][0];
            platforms = new ArrayList<>();
        }

        main.AudioManager.getInstance().stopMusic();
        main.AudioManager.getInstance().playMusic("miniboss");
    }

    private void initLevel() throws LevelLoadException{
        background = ResourceLoader.loadLevel1_3Background();
        stoneTile  = ResourceLoader.getPlatformTexture();
        tileMap    = loadCSV("/map/level1_3.csv");

        platforms = new ArrayList<>();
        for (int row = 0; row < tileMap.length; row++) {
            for (int col = 0; col < tileMap[row].length; col++) {
                if (tileMap[row][col] == 1) {
                    platforms.add(new PlatformTile(
                            col * TILE_W,
                            row * TILE_H,
                            TILE_W,
                            TILE_H,
                            stoneTile
                    ));
                }
            }
        }

        game.getFinn().setX(100);
        game.getFinn().setY(400);
        game.getJake().setX(150);
        game.getJake().setY(400);
        if (main.Game.hardcoreMode) {
            game.getFinn().setHealth(1); // Pe Hardcore pornesc cu o singură bulină de viață!
            game.getJake().setHealth(1);
        } else {
            game.getFinn().setHealth(3); // Normal mode
            game.getJake().setHealth(3);
        }

        float hx = Game.WIDTH - HarapAlb.WIDTH - 10f;
        float hy = Game.HEIGHT - HarapAlb.HEIGHT - 10f;
        harapAlb = new HarapAlb(1100, 490);    }

    private int[][] loadCSV(String path) throws LevelLoadException{
        try {
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(Level1_3.class.getResourceAsStream(path))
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
            e.printStackTrace();
            return new int[0][0];
        }
    }

    @Override
    public void update() {
        // Actualizare timer pentru notificare salvare
        if (showSaveMessage) {
            saveMessageTimer--;
            if (saveMessageTimer <= 0) {
                showSaveMessage = false;
            }
        }

        // pasezi platformele la update si CollisionDetector
        game.getFinn().update(platforms, null, null, null);
        game.getJake().update(platforms, null, null, null);

        try {
            CollisionDetector.resolve(game.getFinn(), platforms, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
            CollisionDetector.resolve(game.getJake(), platforms, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        } catch (DeathException e) {
            System.out.println("[Level1_3] " + e.getMessage());
            main.AudioManager.getInstance().stopMusic();
            game.setCurrentState(new DeathState(game, "Level1_3"));
            return;
        }
        if (game.getJake() instanceof Jake) {
            ((Jake) game.getJake()).updateFireballs(null);
        }

        // tinteste spre mijlocul dintre cei doi jucatori
        float targetX =
                (game.getFinn().getX() + game.getFinn().getWidth() / 2f +
                        game.getJake().getX() + game.getJake().getWidth() / 2f) / 2f;

        float targetY =
                (game.getFinn().getY() + game.getFinn().getHeight() / 2f +
                        game.getJake().getY() + game.getJake().getHeight() / 2f) / 2f;
        harapAlb.update(targetX, targetY);

        // coliziune proiectile cu jucatori
        for (HarapAlb.Projectile p : harapAlb.getProjectiles()) {
            if (p.getBounds().intersects(game.getFinn().getBounds())) {
                game.getFinn().takeDamage(1);
            }
            if (p.getBounds().intersects(game.getJake().getBounds())) {
                game.getJake().takeDamage(1);
            }
        }

        if (!game.getFinn().isAlive() || !game.getJake().isAlive()) {
            // muzica adaugata (Oprim muzica la moarte)
            main.AudioManager.getInstance().stopMusic();
            game.setCurrentState(new DeathState(game, "Level1_3"));
        }

        // Atacuri asupra HarapAlb — diferentiat dupa faza
        if (game.getJake() instanceof Jake) {
            Jake jake = (Jake) game.getJake();
            for (game.Fireball fb : jake.getFireballs()) {
                if (fb.isActive() && fb.getBounds().intersects(harapAlb.getBounds())) {
                    if (shieldActive) {
                        shieldPercent -= SHIELD_DMG_JAKE;
                        if (shieldPercent < 0) shieldPercent = 0;
                    } else {
                        harapAlb.takeDamage(1);
                        harapAlbDmgJake++;
                    }
                    fb.deactivate();
                }
            }
        }

        if (game.getFinn() instanceof Finn) {
            Finn finn = (Finn) game.getFinn();
            Rectangle swordRange = finn.isFacingRight()
                    ? new Rectangle((int)finn.getX() + Finn.WIDTH - 10, (int)finn.getY() + 10, 60, Finn.HEIGHT - 20)
                    : new Rectangle((int)finn.getX() - 60,              (int)finn.getY() + 10, 60, Finn.HEIGHT - 20);
            if (finn.isAttackingNow() && swordRange.intersects(harapAlb.getBounds())) {
                if (shieldActive) {
                    shieldPercent -= SHIELD_DMG_FINN;
                    if (shieldPercent < 0) shieldPercent = 0;
                } else {
                    harapAlb.takeDamage(2);
                    harapAlbDmgFinn += 2;
                }
            }
        }

        // Detecteaza tranzitii de frame si declanseaza animatia de crack
        if (shieldActive) {
            int newFrame = shieldPercent > 75f ? 0 : shieldPercent > 25f ? 1 : 2;
            if (newFrame != shieldCurrentFrame) {
                shieldCurrentFrame = newFrame;
                shieldCrackTimer   = CRACK_FLASH_DURATION;
                shieldJustCracked  = true;
            }
            // Update timer crack
            if (shieldCrackTimer > 0) {
                shieldCrackTimer--;
                // Shake effect: oscileaza pozitia scutului
                float shakeMag = shieldCrackTimer * 0.4f;
                shieldOffsetX = (float)(Math.sin(shieldCrackTimer * 1.8f) * shakeMag);
                shieldOffsetY = (float)(Math.cos(shieldCrackTimer * 2.1f) * shakeMag * 0.5f);
            } else {
                shieldOffsetX = 0f;
                shieldOffsetY = 0f;
                shieldJustCracked = false;
            }
        }

        // Cand scutul cade la 0% → HarapAlb primeste damage si scutul dispare
        if (shieldActive && shieldPercent <= 0) {
            shieldActive = false;
            shieldCrackTimer = 0;
            harapAlb.takeDamage(5);
            System.out.println("[Level1_3] Scutul HarapAlb distrus!");
        }

        // Update minioni enrage
        if (enragePhaseStarted) {
            // Spawn initial sau respawn dupa ce toti au murit
            boolean allDead = enrageMinions.stream().noneMatch(m -> m.isAlive());
            if (allDead) {
                minionRespawnTimer++;
                if (firstMinionSpawn || minionRespawnTimer >= MINION_RESPAWN_TICKS) {
                    firstMinionSpawn   = false;
                    minionRespawnTimer = 0;
                    spawnEnrageMinions();
                }
            }

            // Update minioni
            for (int i = 0; i < enrageMinions.size(); i++) {
                game.HarapAlbMinion m = enrageMinions.get(i);
                m.update(game.getFinn(), game.getJake(), platforms, enrageMinions); // <-- Теперь раздвигаются!
                if (!m.isActive()) {
                    if (m.getLastHitBy() == HarapAlbMinion.HitBy.FINN)
                        main.KillTracker.getInstance().addFinnKill("Level1_3");
                    else if (m.getLastHitBy() == HarapAlbMinion.HitBy.JAKE)
                        main.KillTracker.getInstance().addJakeKill("Level1_3");
                    enrageMinions.remove(i--);
                }
            }

            // Update fireballs Jake spre minioni (atacul Finn e din handleInput)
            if (game.getJake() instanceof Jake) {
                ((Jake) game.getJake()).updateFireballs(enrageMinions);
            }
        }

        // --- În Level1_3.java, la update() unde moare Harap-Alb ---
        if (!harapAlb.isAlive()) {
            System.out.println("HarapAlb a murit! Nivel terminat cu succes!");
            // Kill creditat celui cu mai mult damage dat
            if (harapAlbDmgFinn >= harapAlbDmgJake) {
                main.KillTracker.getInstance().addFinnKill("Level1_3");
            } else {
                main.KillTracker.getInstance().addJakeKill("Level1_3");
            }

            // ── MUZICA ADĂUGATĂ (Oprim muzica la victorie) ──
            main.AudioManager.getInstance().stopMusic();

            // Deblocăm nivelul 4 (Level 2-1)
            if (main.Game.unlockedLevel < 4) {
                main.Game.unlockedLevel = 4;

                // ACEASTA ESTE LINIA CARE SALVEAZĂ PE HARD DISK ÎN FISIER:
                new database.SaveManager().saveProgress(4);
            }

            game.setCurrentState(new states.LevelSelectState(game));
            return;
        }

        if (harapAlb.isEnraged()) {
            showEnragePopup = true;
            harapAlb.clearEnraged();
            // Porneste faza enrage: scut + minioni
            if (!enragePhaseStarted) {
                enragePhaseStarted = true;
                shieldActive       = true;
                shieldPercent      = 100f;
                harapAlbHpOnEnrage = harapAlb.getHealth();
                // Regenereaza HP la jumatate din max
                harapAlb.setHealth(harapAlb.getMaxHealth() / 2);
                System.out.println("[Level1_3] Faza Enrage activata! Scut + minioni!");
            }
        }

        if (showEnragePopup) return;

    }

    @Override
    public void draw(Graphics g) {
        if (background != null) {
            g.drawImage(background, 0, 0, Game.WIDTH, Game.HEIGHT, null);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        }

        for (int row = 0; row < tileMap.length; row++) {
            for (int col = 0; col < tileMap[row].length; col++) {
                if (tileMap[row][col] == 1) {
                    g.drawImage(stoneTile,
                            col * TILE_W,
                            row * TILE_H,
                            TILE_W,
                            TILE_H,
                            null
                    );
                }
            }
        }

        harapAlb.draw(g);

        if (game.getJake() instanceof Jake) {
            ((Jake) game.getJake()).drawFireballs(g);
        }

        game.getFinn().draw(g);
        game.getJake().draw(g);

        drawHealthUI(g);

        // ── MODIFICAT: AFISARE MESAJ SALVARE CU TEXT MĂRIT ȘI CASĂ NEAGRĂ STILIZATĂ CONFORM IMAGINII ──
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

            // Fundal negru rotunjit semi-transparent
            g.setColor(new Color(5, 5, 10, 230));
            g.fillRoundRect(rectX, rectY, rectW, rectH, 10, 10);

            // Text galben perfect lizibil
            g.setColor(new Color(255, 235, 0));
            g.drawString(text, rectX + paddingX, rectY + fm.getAscent() + (paddingY / 2));
        }

        // ── Deseneaza minioni enrage ──
        for (game.HarapAlbMinion m : enrageMinions) m.draw(g);

        // ── Deseneaza scutul animat deasupra HarapAlb ──
        if (shieldActive && !showEnragePopup) {
            Graphics2D g2 = (Graphics2D) g;

            java.awt.image.BufferedImage scutImg =
                    (graphics.Assets.scutHarapAlb != null)
                            ? graphics.Assets.scutHarapAlb[shieldCurrentFrame] : null;

            int scutSize = 96;
            // Aplica shake offset la crack
            int scutX = (int)(harapAlb.getX() + HarapAlb.WIDTH / 2 - scutSize / 2 + shieldOffsetX);
            int scutY = (int)(harapAlb.getY() - scutSize - 10 + shieldOffsetY);

            if (scutImg != null) {
                // Flash alb la momentul crack-ului
                if (shieldJustCracked && shieldCrackTimer > CRACK_FLASH_DURATION - 6) {
                    // Composite alb pentru primele 6 frame-uri
                    float flashAlpha = (shieldCrackTimer - (CRACK_FLASH_DURATION - 6)) / 6f;
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, flashAlpha)));
                    g2.setColor(Color.WHITE);
                    g2.fillRect(scutX, scutY, scutSize, scutSize);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                }
                g2.drawImage(scutImg, scutX, scutY, scutSize, scutSize, null);
            }

            // Bara progres scut
            int barW = 160, barH = 12;
            int barX = (int) harapAlb.getX() + HarapAlb.WIDTH / 2 - barW / 2;
            int barY = (int)(harapAlb.getY() - scutSize - 34 + shieldOffsetY);
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRoundRect(barX, barY, barW, barH, 6, 6);
            // Culoare bara: albastru → portocaliu → rosu
            Color barColor = shieldPercent > 75f ? new Color(80, 160, 255)
                    : shieldPercent > 25f ? new Color(255, 160, 0)
                    : new Color(255, 60, 60);
            // Pulseaza bara la crack
            if (shieldCrackTimer > 0) {
                float pulse = shieldCrackTimer / (float) CRACK_FLASH_DURATION;
                barColor = new Color(255, 255, 255,
                        (int)(100 + 155 * pulse));
            }
            g2.setColor(barColor);
            g2.fillRoundRect(barX, barY, (int)(barW * shieldPercent / 100f), barH, 6, 6);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 10));
            g2.drawString("SCUT " + (int)shieldPercent + "%", barX + 4, barY + 10);
        }

        if (showEnragePopup) {
            // fundal semi-transparent rosu
            g.setColor(new Color(120, 0, 0, 200));
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);

            // text principal
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.setColor(Color.WHITE);
            String line1 = "YOU ENRAGED HARAP-ALB!!";
            String line2 = "BE PREPARED FOR YOUR DOOM!!!!";
            int w1 = g.getFontMetrics().stringWidth(line1);
            int w2 = g.getFontMetrics().stringWidth(line2);
            g.drawString(line1, (Game.WIDTH - w1) / 2, Game.HEIGHT / 2 - 30);
            g.drawString(line2, (Game.WIDTH - w2) / 2, Game.HEIGHT / 2 + 20);

            // subtext
            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.setColor(new Color(255, 200, 200));
            String sub = "Apasa orice tasta pentru a continua...";
            int ws = g.getFontMetrics().stringWidth(sub);
            g.drawString(sub, (Game.WIDTH - ws) / 2, Game.HEIGHT / 2 + 70);

            return;
        }

    }

    // bulinele alea de viata adaptate dinamic pentru Hardcore Mode
    private void drawHealthUI(Graphics g) {
        int dotSize = 18;
        int spacing = 24;

        // Stabilim cate buline maxime afisam pe ecran in functie de mod
        int maxBulineAfisate = main.Game.hardcoreMode ? 1 : 3;

        // Finn - stanga sus
        for (int i = 0; i < maxBulineAfisate; i++) {
            if (i < game.getFinn().getHealth())
                g.setColor(Color.RED);
            else
                g.setColor(new Color(80, 80, 80));
            g.fillOval(20 + i * spacing, 20, dotSize, dotSize);
            g.setColor(Color.BLACK);
            g.drawOval(20 + i * spacing, 20, dotSize, dotSize);
        }

        // Jake - sub Finn
        for (int i = 0; i < maxBulineAfisate; i++) {
            if (i < game.getJake().getHealth())
                g.setColor(Color.RED);
            else
                g.setColor(new Color(80, 80, 80));
            g.fillOval(20 + i * spacing, 48, dotSize, dotSize);
            g.setColor(Color.BLACK);
            g.drawOval(20 + i * spacing, 48, dotSize, dotSize);
        }

        // Kill counter sub bulinele Finn si Jake
        main.KillTracker kt = main.KillTracker.getInstance();
        g.setFont(new Font("Arial", Font.BOLD, 11));
        g.setColor(new Color(255, 220, 80));
        g.drawString("Finn: " + kt.getFinnKills() + " kills", 20, 76);
        g.drawString("Jake: " + kt.getJakeKills() + " kills", 20, 90);

        // HarapAlb - dreapta sus (Harap-Alb isi pastreaza viata lui de Boss)
        for (int i = 0; i < harapAlb.getMaxHealth(); i++) {
            if (i < harapAlb.getHealth())
                g.setColor(Color.RED);
            else
                g.setColor(new Color(80, 80, 80));
            g.fillOval(Game.WIDTH - 20 - (i + 1) * spacing, 20, dotSize, dotSize);
            g.setColor(Color.BLACK);
            g.drawOval(Game.WIDTH - 20 - (i + 1) * spacing, 20, dotSize, dotSize);
        }
    }

    private void spawnEnrageMinions() {
        enrageMinions.clear();
        float bx = harapAlb.getX();
        float by = harapAlb.getY();
        // 5 minioni in jurul lui HarapAlb
        float[][] offsets = {{-200,0},{-120,0},{-60,-80},{60,-80},{120,0}};
        for (float[] off : offsets) {
            enrageMinions.add(new game.HarapAlbMinion(bx + off[0], by + off[1]));
        }
        System.out.println("[Level1_3] Spawnat " + enrageMinions.size() + " minioni enrage!");
    }

    @Override
    public void handleInput(KeyEvent e) {
        // ── ADAUGAT: Verifică tastele F5/F6 de Save/Load prin State ──
        handleSaveLoadKeys(e);

        if (e.getID() == KeyEvent.KEY_PRESSED) {

            // --- REPARARE BLOCAJ POPUP ---
            // Dacă ecranul cu Harap-Alb Enraged este activ, ORICE tastă îl va închide
            if (showEnragePopup) {
                showEnragePopup = false; // Închide ecranul roșu și continuă lupta!
                return; // Oprim execuția aici ca tasta să nu acționeze personajele
            }

            // Tasta Pauza
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                game.setCurrentState(new states.PauseState(game, this));
                return;
            }

            // Atacuri speciali - Finn si Jake ataca si minionii enrage
            if (e.getKeyCode() == KeyEvent.VK_F) {
                game.getFinn().performSwordAttack(enrageMinions);
            }
            if (e.getKeyCode() == KeyEvent.VK_G) {
                game.getJake().shootFireball(enrageMinions);
            }

            // Miscare
            game.getFinn().handleKeyPress(e.getKeyCode());
            game.getJake().handleKeyPress(e.getKeyCode());

        } else if (e.getID() == KeyEvent.KEY_RELEASED) {
            // Dacă popup-ul e activ, ignorăm evenimentele de release
            if (showEnragePopup) return;

            // Oprire miscare
            game.getFinn().handleKeyRelease(e.getKeyCode());
            game.getJake().handleKeyRelease(e.getKeyCode());
        }
    }


    // ── Salvare completă Level 1-3 (Finn, Jake, Boss HarapAlb) ──
    @Override
    public void saveCurrentGame(int slot) {
        int[] bossHp = harapAlb.isAlive() ? new int[]{harapAlb.getHealth()} : new int[]{0};
        SaveData data = new SaveData(
                slot, "Level1_3",
                game.getFinn().getX(), game.getFinn().getY(), game.getFinn().getHealth(),
                game.getJake().getX(), game.getJake().getY(), game.getJake().getHealth(),
                0, 0,
                SaveData.toJsonIntArray(bossHp),
                "[]"
        );
        new database.SaveManager().saveGame(data);
        System.out.println("[Level1_3] Salvat slot=" + slot + " bossHp=" + harapAlb.getHealth());
        this.savedSlot        = slot;
        this.showSaveMessage  = true;
        this.saveMessageTimer = 120;
    }

    // ── Incarcare completă Level 1-3 + redirect dacă alt nivel ──
    @Override
    public void loadCurrentGame(int slot) {
        SaveData data = new database.SaveManager().loadGame(slot);
        if (data == null) {
            this.showSaveMessage  = true;
            this.saveMessageTimer = 120;
            this.savedSlot        = -1; // indicator "slot gol"
            return;
        }
        if (!"Level1_3".equals(data.getLevel())) {
            System.out.println("[Level1_3] Save pe alt nivel (" + data.getLevel() + ") -> redirectionare...");
            game.setCurrentState(new states.CrossLevelLoadingState(game, data));
            return;
        }
        // Restaurare Finn
        game.getFinn().setX((float) data.getPlayerX());
        game.getFinn().setY((float) data.getPlayerY());
        game.getFinn().setHealth(data.getHealth());
        // Restaurare Jake
        game.getJake().setX(data.getJakeX() > 0 ? (float) data.getJakeX() : (float) data.getPlayerX() + 50);
        game.getJake().setY(data.getJakeY() > 0 ? (float) data.getJakeY() : (float) data.getPlayerY());
        game.getJake().setHealth(data.getJakeHealth() > 0 ? data.getJakeHealth() : game.getJake().getHealth());
        // Restaurare HP boss HarapAlb
        int[] bossHp = SaveData.fromJsonIntArray(data.getEnemyHealthJson());
        if (bossHp.length > 0) {
            if (bossHp[0] <= 0) harapAlb.kill();
            else                 harapAlb.setHealth(bossHp[0]);
        }
        System.out.println("[Level1_3] Incarcat slot=" + slot + " bossHp=" + (bossHp.length > 0 ? bossHp[0] : "N/A"));
        this.showSaveMessage  = true;
        this.saveMessageTimer = 120;
        this.savedSlot        = slot;
    }

    // ── Metoda publica de restaurare HP boss (apelata de CrossLevelLoadingState) ──
    public void restoreBossHp(int hp) {
        if (hp <= 0) harapAlb.kill();
        else         harapAlb.setHealth(hp);
        System.out.println("[Level1_3] Boss HP restaurat: " + hp);
    }
}
package map;

import graphics.Camera;
import main.ResourceLoader;
import main.Game;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class Level1_1 {


    private final List<LavaTile>     lavaTiles     = new ArrayList<>();
    private final List<PlatformTile> platformTiles = new ArrayList<>();
    private final List<ButtonTile>   buttonTiles   = new ArrayList<>();
    private final List<DoorTile>     doorTiles     = new ArrayList<>();
    private final List<ChestTile>    chestTiles    = new ArrayList<>();

    private DoorTile   barricadedDoor;
    private DoorTile   exitDoor;
    private ButtonTile pressureButton;

    private Rectangle jakeChestArea = new Rectangle(1100, 1966, 128, 128);
    private Rectangle finnStandArea = new Rectangle(200,  126,  96,  96);


    public Level1_1(Game game) {
        buildMap();
        connectButtonToAction();

        // ── MANAGEMENT AUDIO NIVEL 1-1 ──
        main.AudioManager.getInstance().stopMusic();
        main.AudioManager.getInstance().playMusic("level1");
    }

    private void buildMap() {
        platformTiles.clear();
        lavaTiles.clear();
        buttonTiles.clear();
        doorTiles.clear();
        chestTiles.clear();

        BufferedImage stone      = ResourceLoader.getPlatformTexture();
        BufferedImage trapdoor   = ResourceLoader.getTrapdoorTexture();
        BufferedImage lavaplatform = ResourceLoader.getLavaPlatformTexture();

        platformTiles.add(new PlatformTile(0,    2060, 200, 32, stone));
        platformTiles.add(new PlatformTile(1000, 2060, 280, 32, stone));
        platformTiles.add(new PlatformTile(1000, 1800, 170, 32, stone));
        platformTiles.add(new PlatformTile(1170, 1800, 110, 20, trapdoor));
        platformTiles.add(new PlatformTile(1170, 1950, 110, 20, trapdoor));
        platformTiles.add(new PlatformTile(550,  260,  110, 20, trapdoor));
        platformTiles.add(new PlatformTile(600,  1800, 250, 32, stone));
        platformTiles.add(new PlatformTile(150,  260,  360, 32, stone));
        platformTiles.add(new PlatformTile(510,  260,  100, 20, trapdoor));
        platformTiles.add(new PlatformTile(610,  260,  670, 32, stone));
        platformTiles.add(new PlatformTile(0,    260,  150, 20, trapdoor));

        platformTiles.add(new PlatformTile(400, 1700, 100, 32, stone));
        platformTiles.add(new PlatformTile(650, 1670, 100, 32, stone));
        platformTiles.add(new PlatformTile(770, 1570, 100, 32, stone));
        platformTiles.add(new PlatformTile(550, 1470, 100, 32, stone));
        platformTiles.add(new PlatformTile(450, 1370, 100, 32, stone));
        platformTiles.add(new PlatformTile(260, 1270, 100, 32, stone));
        platformTiles.add(new PlatformTile(380, 1170, 100, 32, stone));
        platformTiles.add(new PlatformTile(470, 1070, 100, 32, stone));
        platformTiles.add(new PlatformTile(320, 970,  100, 32, stone));
        platformTiles.add(new PlatformTile(220, 870,  100, 32, stone));
        platformTiles.add(new PlatformTile(110, 770,  100, 32, stone));
        platformTiles.add(new PlatformTile(220, 670,  100, 32, stone));
        platformTiles.add(new PlatformTile(320, 570,  100, 32, stone));
        platformTiles.add(new PlatformTile(420, 470,  100, 32, stone));
        platformTiles.add(new PlatformTile(520, 370,  100, 32, stone));

        lavaTiles.add(new LavaTile(0, 2100, 1280));

        MovingPlatform platformaMea = new MovingPlatform(300, 2060, 120, 30, lavaplatform, 570);
        platformTiles.add(platformaMea);

        chestTiles.add(new ChestTile(1100, 2030, "fireball"));
        chestTiles.add(new ChestTile(200,  190,  "sword"));

        exitDoor = new DoorTile(1150, 260, ResourceLoader.getExitDoorTexture(), true);
        doorTiles.add(exitDoor);
    }

    private void connectButtonToAction() {
        if (pressureButton != null) {
            pressureButton.setOnActivate(() -> {
                if (barricadedDoor != null) {
                    barricadedDoor.open();
                    System.out.println("[Level 1] Mecanism activat!");
                }
            });
        }
    }



    public void update(Rectangle finnBounds, Rectangle jakeBounds) {
        for (PlatformTile plat : platformTiles) {
            if (plat instanceof MovingPlatform) {
                ((MovingPlatform) plat).update();
            }
        }
        for (LavaTile lava : lavaTiles) lava.update();
        for (ButtonTile btn : buttonTiles) btn.checkPlayers(finnBounds, jakeBounds);
    }

    // draw cu Camera - versiunea ta (culling + AffineTransform)
    public void draw(Graphics g, Camera camera) {
        Graphics2D g2 = (Graphics2D) g;
        AffineTransform oldTransform = g2.getTransform();

        g2.translate(-camera.getX(), -camera.getY());

        for (LavaTile lava : lavaTiles) {
            lava.draw(g2);
        }
        for (PlatformTile plat : platformTiles) {
            if (camera.isVisible(plat.getX(), plat.getY(), plat.getWidth(), plat.getHeight())) {
                plat.draw(g2);
            }
        }
        for (ButtonTile btn  : buttonTiles) btn.draw(g2);
        for (DoorTile   door : doorTiles)   door.draw(g2);
        for (ChestTile  chest: chestTiles)  chest.draw(g2);

        g2.setTransform(oldTransform);
    }

    // draw fara Camera - pentru compatibilitate cu nivelele ei (Level1_2 etc.)
    public void draw(Graphics g) {
        for (LavaTile     lava  : lavaTiles)    lava.draw(g);
        for (PlatformTile plat  : platformTiles) plat.draw(g);
        for (ButtonTile   btn   : buttonTiles)   btn.draw(g);
        for (DoorTile     door  : doorTiles)     door.draw(g);
        for (ChestTile    chest : chestTiles)    chest.draw(g);
    }

    public List<PlatformTile> getPlatformTiles() { return platformTiles; }
    public List<LavaTile>     getLavaTiles()     { return lavaTiles;     }
    public List<DoorTile>     getDoorTiles()     { return doorTiles;     }
    public List<ChestTile>    getChests()        { return chestTiles;    }
    public DoorTile           getExitDoor()      { return exitDoor;      }

}
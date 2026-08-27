package graphics;

import java.awt.image.BufferedImage;

public class Assets {

    public static BufferedImage tileUp, tilePA, tileMJ, tileM, tile3, tile4, tile1_3, tileJosS;

    public static BufferedImage menuBackground;
    public static BufferedImage settingsBackground;
    public static BufferedImage btnRetry, btnPlay, btnSettings, btnExit, btnLoad, btnLevels;
    public static BufferedImage pauseBackground, btnContinue, btnExitPixel;
    public static BufferedImage chestClosed, chestOpen;
    public static BufferedImage bg_loadL2_2;

    public static BufferedImage[] finnWalk, finnJump, finnIdle, finnAttack;
    public static BufferedImage[] jakeWalk, jakeJump, jakeIdle, jakeAttack;

    public static BufferedImage[] minionWalk, minionAttack;
    public static BufferedImage[] fireballFrames;

    public static BufferedImage[] finn2WalkF, finn2WalkB, finn2Iddle, finn2Attack;
    public static BufferedImage[] jake2WalkF, jake2WalkB, jake2Iddle, jake2Attack;

    public static BufferedImage[] runeZ;
    public static BufferedImage[] runeE;
    public static BufferedImage[] runeC;

    public static BufferedImage[] portalFrames;

    public static BufferedImage[] scutHarapAlb;

    public static BufferedImage[] harapiddle;
    public static BufferedImage[] lichIddle;
    public static BufferedImage[] lichA;

    private static final int FINN_W = 32;
    private static final int FINN_H = 32;

    public static void init() {

        menuBackground     = ImageLoader.loadImage("/backgrounds/menu_bg.png");
        settingsBackground = ImageLoader.loadImage("/backgrounds/settingsBg.png");
        bg_loadL2_2        = ImageLoader.loadImage("/backgrounds/bg_loadL2_2.png");

        btnPlay         = ImageLoader.loadImage("/ui/btn_play.png");
        btnSettings     = ImageLoader.loadImage("/ui/btn_settings.png");
        btnExit         = ImageLoader.loadImage("/ui/btn_exit.png");
        btnLoad         = ImageLoader.loadImage("/ui/btn_load.png");
        btnLevels       = ImageLoader.loadImage("/ui/btn_levels.png");
        btnRetry        = ImageLoader.loadImage("/ui/btn_retry.png");
        pauseBackground = ImageLoader.loadImage("/ui/pause_bg.png");
        btnContinue     = ImageLoader.loadImage("/ui/btn_continue.png");
        btnExitPixel    = ImageLoader.loadImage("/ui/btn_exit.png");
        chestClosed     = ImageLoader.loadImage("/elemente/chestC.png");
        chestOpen       = ImageLoader.loadImage("/elemente/chestO.png");

        tileUp   = ImageLoader.loadImage("/textures/level2_2/TileUp.png");
        tile4    = ImageLoader.loadImage("/textures/level2_2/Tile4.png");
        tile3    = ImageLoader.loadImage("/textures/level2_2/Tile3.png");
        tile1_3  = ImageLoader.loadImage("/textures/level2_2/Tile1(3).png");
        tileJosS = ImageLoader.loadImage("/textures/level2_2/tileJosSimplu.png");
        tileM    = ImageLoader.loadImage("/textures/level2_2/TileMargine.png");
        tileMJ   = ImageLoader.loadImage("/textures/level2_2/TileMargineJos.png");
        tilePA   = ImageLoader.loadImage("/textures/level2_2/TilePereteAdev.png");

        SpriteSheet finnSheet = new SpriteSheet(ImageLoader.loadImage("/sprites/finn.png"));
        finnIdle = new BufferedImage[] {
                finnSheet.crop(0*FINN_W, 0*FINN_H, FINN_W, FINN_H),
                finnSheet.crop(1*FINN_W, 0*FINN_H, FINN_W, FINN_H),
                finnSheet.crop(2*FINN_W, 0*FINN_H, FINN_W, FINN_H),
                finnSheet.crop(0*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                finnSheet.crop(1*FINN_W, 1*FINN_H, FINN_W, FINN_H)
        };
        finnWalk = new BufferedImage[] {
                finnSheet.crop(2*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                finnSheet.crop(0*FINN_W, 2*FINN_H, FINN_W, FINN_H),
                finnSheet.crop(1*FINN_W, 2*FINN_H, FINN_W, FINN_H)
        };
        finnJump = new BufferedImage[] {
                finnSheet.crop(2*FINN_W, 2*FINN_H, FINN_W, FINN_H)
        };

        SpriteSheet finn2Sheet = new SpriteSheet(ImageLoader.loadImage("/sprites/finnL2_1.png"));
        finn2WalkF = new BufferedImage[]{
                finn2Sheet.crop(0*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                finn2Sheet.crop(1*FINN_W, 1*FINN_H, FINN_W, FINN_H)
        };
        finn2WalkB = new BufferedImage[] {
                finn2Sheet.crop(2*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                finn2Sheet.crop(3*FINN_W, 1*FINN_H, FINN_W, FINN_H)
        };

        BufferedImage finnAttackImg = ImageLoader.loadImage("/sprites/finn_attack.png");
        finnAttack = new BufferedImage[14];
        if (finnAttackImg != null) {
            int aw = finnAttackImg.getWidth() / 4;
            int ah = finnAttackImg.getHeight() / 4;
            int idx = 0;
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 4; col++) {
                    finnAttack[idx++] = finnAttackImg.getSubimage(col*aw, row*ah, aw, ah);
                }
            }
            finnAttack[12] = finnAttackImg.getSubimage(0, 3*ah, aw, ah);
            finnAttack[13] = finnAttackImg.getSubimage(aw, 3*ah, aw, ah);
        } else {
            for (int i = 0; i < 14; i++) finnAttack[i] = finnIdle[0];
        }

        SpriteSheet jakeSheet = new SpriteSheet(ImageLoader.loadImage("/sprites/jake.png"));
        jakeIdle = new BufferedImage[] {
                jakeSheet.crop(0*FINN_W, 0*FINN_H, FINN_W, FINN_H),
                jakeSheet.crop(1*FINN_W, 0*FINN_H, FINN_W, FINN_H),
                jakeSheet.crop(2*FINN_W, 0*FINN_H, FINN_W, FINN_H),
                jakeSheet.crop(0*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                jakeSheet.crop(1*FINN_W, 1*FINN_H, FINN_W, FINN_H)
        };
        jakeWalk = new BufferedImage[] {
                jakeSheet.crop(2*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                jakeSheet.crop(0*FINN_W, 2*FINN_H, FINN_W, FINN_H),
                jakeSheet.crop(1*FINN_W, 2*FINN_H, FINN_W, FINN_H)
        };
        jakeJump = new BufferedImage[] {
                jakeSheet.crop(2*FINN_W, 2*FINN_H, FINN_W, FINN_H)
        };
        jakeAttack = new BufferedImage[] {
                jakeSheet.crop(2*FINN_W, 2*FINN_H, FINN_W, FINN_H)
        };

        SpriteSheet jake2Sheet = new SpriteSheet(ImageLoader.loadImage("/sprites/jakeL2_1.png"));
        jake2WalkB = new BufferedImage[]{
                jake2Sheet.crop(0*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                jake2Sheet.crop(1*FINN_W, 1*FINN_H, FINN_W, FINN_H)
        };
        jake2WalkF = new BufferedImage[]{
                jake2Sheet.crop(2*FINN_W, 1*FINN_H, FINN_W, FINN_H),
                jake2Sheet.crop(3*FINN_W, 1*FINN_H, FINN_W, FINN_H)
        };

        int HARAP_W = 1600, HARAP_H = 1600;
        SpriteSheet harapsheet = new SpriteSheet(ImageLoader.loadImage("/sprites/Harap-Alb.png"));
        harapiddle = new BufferedImage[]{
                harapsheet.crop(0 * HARAP_W, 0 * HARAP_H, HARAP_W, HARAP_H),
                harapsheet.crop(1 * HARAP_W, 0 * HARAP_H, HARAP_W, HARAP_H),
                harapsheet.crop(2 * HARAP_W, 0 * HARAP_H, HARAP_W, HARAP_H),
                harapsheet.crop(3 * HARAP_W, 0 * HARAP_H, HARAP_W, HARAP_H)
        };

        BufferedImage scutImg = ImageLoader.loadImage("/sprites/scut_secretar.png");
        if (scutImg != null) {
            int sw = scutImg.getWidth() / 3;
            int sh = scutImg.getHeight();
            scutHarapAlb = new BufferedImage[]{
                    scutImg.getSubimage(0 * sw, 0, sw, sh),
                    scutImg.getSubimage(1 * sw, 0, sw, sh),
                    scutImg.getSubimage(2 * sw, 0, sw, sh)
            };
        } else {
            scutHarapAlb = new BufferedImage[]{null, null, null};
        }

        BufferedImage mwImg = ImageLoader.loadImage("/sprites/helper_walk.png");
        if (mwImg != null) {
            int fw = mwImg.getWidth()/2;
            minionWalk = new BufferedImage[]{ mwImg.getSubimage(0,0,fw,mwImg.getHeight()), mwImg.getSubimage(fw,0,fw,mwImg.getHeight()) };
        } else {
            minionWalk = new BufferedImage[]{ null, null };
        }

        BufferedImage maImg = ImageLoader.loadImage("/sprites/helper_attack.png");
        if (maImg != null) {
            int fw = maImg.getWidth()/2;
            minionAttack = new BufferedImage[]{ maImg.getSubimage(0,0,fw,maImg.getHeight()), maImg.getSubimage(fw,0,fw,maImg.getHeight()) };
        } else {
            minionAttack = new BufferedImage[]{ null, null };
        }

        BufferedImage fireImg = ImageLoader.loadImage("/elemente/fireball.png");
        fireballFrames = new BufferedImage[5];
        if (fireImg != null) {
            int fw = fireImg.getWidth()/5;
            int fh = fireImg.getHeight();
            for (int i = 0; i < 5; i++) fireballFrames[i] = fireImg.getSubimage(i*fw, 0, fw, fh);
        }

        SpriteSheet portalSheet = new SpriteSheet(ImageLoader.loadImage("/elemente/portal.png"));
        portalFrames = new BufferedImage[]{
                portalSheet.crop(0 * 320, 0 * 320, 320, 320),
                portalSheet.crop(1 * 320, 0 * 320, 320, 320),
                portalSheet.crop(2 * 320, 0 * 320, 320, 320),
                portalSheet.crop(0 * 320, 1 * 320, 320, 320),
                portalSheet.crop(1 * 320, 1 * 320, 320, 320),
                portalSheet.crop(2 * 320, 1 * 320, 320, 320),
                portalSheet.crop(0 * 320, 2 * 320, 320, 320),
                portalSheet.crop(1 * 320, 2 * 320, 320, 320)
        };

        SpriteSheet runeZSprite = new SpriteSheet(ImageLoader.loadImage("/elemente/rune/runaZ.png"));
        runeZ = new BufferedImage[]{
                runeZSprite.crop(0 * 1440, 0 * 1456, 1440, 1456),
                runeZSprite.crop(0 * 1440, 1 * 1456, 1440, 1456)
        };

        SpriteSheet runeESprite = new SpriteSheet(ImageLoader.loadImage("/elemente/rune/runaE.png"));
        runeE = new BufferedImage[]{
                runeESprite.crop(0 * 1440, 0 * 1456, 1440, 1456),
                runeESprite.crop(0 * 1440, 1 * 1456, 1440, 1456)
        };

        SpriteSheet runeCSprite = new SpriteSheet(ImageLoader.loadImage("/elemente/rune/runaC.png"));
        runeC = new BufferedImage[]{
                runeCSprite.crop(0 * 1440, 0 * 1456, 1440, 1456),
                runeCSprite.crop(0 * 1440, 1 * 1456, 1440, 1456)
        };

        SpriteSheet lichImg = new SpriteSheet(ImageLoader.loadImage("/sprites/lich.png"));
        lichIddle = new BufferedImage[]{
                lichImg.crop(0 * 1600, 0 * 1600, 1600, 1600),
                lichImg.crop(1 * 1600, 0 * 1600, 1600, 1600),
                lichImg.crop(2 * 1600, 0 * 1600, 1600, 1600),
                lichImg.crop(0 * 1600, 1 * 1600, 1600, 1600),
                lichImg.crop(1 * 1600, 1 * 1600, 1600, 1600),
                lichImg.crop(2 * 1600, 1 * 1600, 1600, 1600)
        };

        SpriteSheet lichAp = new SpriteSheet(ImageLoader.loadImage("/sprites/lichA.png"));
        lichA = new BufferedImage[]{
                lichAp.crop(0 * 64, 0 * 64, 64, 64),
                lichAp.crop(1 * 64, 0 * 64, 64, 64),
                lichAp.crop(2 * 64, 0 * 64, 64, 64),
                lichAp.crop(0 * 64, 1 * 64, 64, 64),
                lichAp.crop(1 * 64, 1 * 64, 64, 64),
                lichAp.crop(2 * 64, 1 * 64, 64, 64),
                lichAp.crop(0 * 64, 2 * 64, 64, 64)
        };

        System.out.println("Assets.init() complet.");
        System.out.println("pauseBackground = " + pauseBackground);
        System.out.println("btnContinue     = " + btnContinue);
        System.out.println("btnRetry        = " + btnRetry);
        System.out.println("btnLevels       = " + btnLevels);
        System.out.println("btnExitPixel    = " + btnExitPixel);
    }
}
package map;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * MagicOrb - un orb magic care:
 * - Poate fi mutat de Jake (cand Jake e langa el si apasa interactiune)
 * - Este o sursa de lumina cu raza LIGHT_RADIUS
 * - Se deseneaza ca un cerc luminos daca nu exista sprite
 */
public class MagicOrb {

    public static final float LIGHT_RADIUS = 150f;  // raza de iluminare in pixeli
    private static final int  ORB_SIZE     = 40;    // dimensiunea vizuala a orbului
    private static final float GRAB_RANGE  = 80f;   // distanta maxima la care Jake poate apuca orbul

    private float x, y;
    private boolean grabbed = false;   // Jake tine orbul in mana

    // Offset fata de Jake cand e tinut (centrat deasupra lui)
    private static final float HOLD_OFFSET_X = 22f;
    private static final float HOLD_OFFSET_Y = -20f;

    // Animatie pulsatie
    private float pulseTimer = 0f;
    private static final float PULSE_SPEED = 0.05f;

    // Sprite optional - daca e null, desenam un cerc
    private BufferedImage sprite;

    public MagicOrb(float x, float y) {
        this.x = x;
        this.y = y;

        // Incercam sa incarcam sprite-ul; daca nu exista, ramane null
        this.sprite = null;
    }

    public float getX()       { return x; }
    public float getY()       { return y; }
    public boolean isGrabbed(){ return grabbed; }

    /** Centrul orbului (pentru calculul luminii) */
    public float getCenterX() { return x + ORB_SIZE / 2f; }
    public float getCenterY() { return y + ORB_SIZE / 2f; }

    /**
     * Apelat de Jake la fiecare frame.
     * Daca orbul e tinut, il muta odata cu Jake.
     * jakeX, jakeY = pozitia Jake (coltul stanga-sus al sprite-ului sau)
     */
    public void update(float jakeX, float jakeY, boolean jakeWantsGrab) {
        pulseTimer += PULSE_SPEED;

        if (grabbed) {
            if (jakeWantsGrab) {
                // Jake continua sa tina orbul: il muta cu el
                x = jakeX + HOLD_OFFSET_X;
                y = jakeY + HOLD_OFFSET_Y;
            } else {
                // Jake a dat drumul
                grabbed = false;
            }
        } else {
            if (jakeWantsGrab && isJakeNear(jakeX, jakeY)) {
                // Jake apuca orbul
                grabbed = true;
                x = jakeX + HOLD_OFFSET_X;
                y = jakeY + HOLD_OFFSET_Y;
            }
        }
    }

    /** Verifica daca Jake e destul de aproape ca sa apuce orbul */
    private boolean isJakeNear(float jakeX, float jakeY) {
        float jakeCX = jakeX + 42f; // centrul Jake (WIDTH=84 / 2)
        float jakeCY = jakeY + 42f;
        float dx = getCenterX() - jakeCX;
        float dy = getCenterY() - jakeCY;
        return dx * dx + dy * dy <= GRAB_RANGE * GRAB_RANGE;
    }

    public void draw(Graphics g) {
        pulseTimer += PULSE_SPEED; // redundant dar sigur

        // Pulsatie usoara: raza variaza intre 0.85 si 1.15
        float pulse = 1f + 0.15f * (float) Math.sin(pulseTimer);
        int drawSize = (int)(ORB_SIZE * pulse);
        int drawX = (int)(x - (drawSize - ORB_SIZE) / 2f);
        int drawY = (int)(y - (drawSize - ORB_SIZE) / 2f);

        if (sprite != null) {
            g.drawImage(sprite, drawX, drawY, drawSize, drawSize, null);
        } else {
            // Fallback: cerc albastru-violet luminos
            Graphics2D g2d = (Graphics2D) g;

            // Halo exterior
            g2d.setColor(new Color(100, 80, 255, 60));
            g2d.fillOval(drawX - 10, drawY - 10, drawSize + 20, drawSize + 20);

            // Corp orb
            g2d.setColor(new Color(160, 120, 255, 200));
            g2d.fillOval(drawX, drawY, drawSize, drawSize);

            // Stralucire centrala
            g2d.setColor(new Color(220, 200, 255, 240));
            int glowSize = drawSize / 3;
            g2d.fillOval(drawX + drawSize / 2 - glowSize / 2,
                    drawY + drawSize / 2 - glowSize / 2,
                    glowSize, glowSize);

            // Contur
            g2d.setColor(new Color(200, 160, 255));
            g2d.drawOval(drawX, drawY, drawSize, drawSize);
        }
    }

    /**
     * Adauga aceasta sursa de lumina in FogOfWarEffect.
     * Apelat din Level2_1/Level2_2 la fiecare frame.
     */
    public void addLightTo(FogOfWarEffect fog) {
        fog.addLight(getCenterX(), getCenterY(), LIGHT_RADIUS);
    }
}
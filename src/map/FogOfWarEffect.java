package map;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * FogOfWarEffect - deseneaza un strat negru semitransparent peste nivel
 * si "taie" gauri circulare acolo unde exista surse de lumina.
 */
public class FogOfWarEffect {

    /** O sursa de lumina: pozitie + raza */
    public static class LightSource {
        public float x, y, radius;

        public LightSource(float x, float y, float radius) {
            this.x      = x;
            this.y      = y;
            this.radius = radius;
        }
    }


    private int screenWidth;
    private int screenHeight;

    // Alpha-ul stratului negru (0=transparent, 255=opac)
    private static final int FOG_ALPHA = 200;

    /** O sursa de lumina dreptunghiulara */
    public static class RectLight {
        public float x, y, width, height;
        public RectLight(float x, float y, float width, float height) {
            this.x = x; this.y = y;
            this.width = width; this.height = height;
        }
    }

    private List<LightSource> lights     = new ArrayList<>();
    private List<RectLight>   rectLights = new ArrayList<>();

    public FogOfWarEffect(int screenWidth, int screenHeight) {
        this.screenWidth  = screenWidth;
        this.screenHeight = screenHeight;
    }

    /** Sterge toate sursele de lumina (apelat la inceputul fiecarui frame) */
    public void clearLights() {
        lights.clear();
        rectLights.clear();
    }

    /** Adauga o sursa de lumina dreptunghiulara */
    public void addRectLight(float x, float y, float width, float height) {
        rectLights.add(new RectLight(x, y, width, height));
    }

    /** Adauga o sursa de lumina */
    public void addLight(float x, float y, float radius) {
        lights.add(new LightSource(x, y, radius));
    }

    /**
     * Verifica daca un punct (px, py) este iluminat de cel putin o sursa de lumina.
     * Util pentru rune: runa poate fi activata DOAR daca este iluminata.
     */
    public boolean isIlluminated(float px, float py) {
        for (LightSource ls : lights) {
            float dx = px - ls.x;
            float dy = py - ls.y;
            if (dx * dx + dy * dy <= ls.radius * ls.radius) {
                return true;
            }
        }
        for (RectLight rl : rectLights) {
            if (px >= rl.x && px <= rl.x + rl.width &&
                    py >= rl.y && py <= rl.y + rl.height) {
                return true;
            }
        }
        return false;
    }

    /**
     * Deseneaza fog-ul peste ce s-a desenat deja pe Graphics g.
     * Tehnica: cream un BufferedImage intermediar cu AlphaComposite DST_OUT
     * ca sa "taiem" gaurile circulare din stratul negru.
     */
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        // Salvam starea grafica originala
        Composite originalComposite = g2d.getComposite();
        RenderingHints originalHints = g2d.getRenderingHints();

        // Anti-aliasing pentru cercuri mai smooth
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cream un BufferedImage temporar pentru masca de fog
        BufferedImage fogImage = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D fg = fogImage.createGraphics();
        fg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Umplem tot cu negru semitransparent
        fg.setColor(new Color(0, 0, 0, FOG_ALPHA));
        fg.fillRect(0, 0, screenWidth, screenHeight);

        // 2. "Taiem" gaurile circulare pentru fiecare sursa de lumina
        //    DST_OUT: pixelii din destinatie sunt stearsi acolo unde sursa e opaca
        fg.setComposite(AlphaComposite.getInstance(AlphaComposite.DST_OUT));

        for (LightSource ls : new ArrayList<>(lights)) {
            // Centrul gaurii este centrul sursei de lumina
            int cx = (int)(ls.x - ls.radius);
            int cy = (int)(ls.y - ls.radius);
            int diameter = (int)(ls.radius * 2);

            // Gradient radial: centru complet transparent, margini opace
            // Folosim un RadialGradientPaint pentru efect de "torch"
            float[] fractions = { 0.0f, 0.7f, 1.0f };
            Color[] colors = {
                    new Color(0, 0, 0, 255),  // centru: complet taiat
                    new Color(0, 0, 0, 200),  // mijloc: aproape taiat
                    new Color(0, 0, 0, 0)     // margine: nimic taiat (fog raman)
            };

            RadialGradientPaint gradient = new RadialGradientPaint(
                    ls.x, ls.y, ls.radius,
                    fractions, colors
            );

            fg.setPaint(gradient);
            fg.fillOval(cx, cy, diameter, diameter);
        }

        // 3. "Taiem" dreptunghiurile de lumina
        for (RectLight rl : new ArrayList<>(rectLights)) {

            float centerX = rl.x + rl.width / 2f;
            float centerY = rl.y + rl.height / 2f;

            float radius = Math.max(rl.width, rl.height) * 0.7f;

            float[] fractions = {0.0f, 0.6f, 1.0f};

            Color[] colors = {
                    new Color(0, 0, 0, 255),
                    new Color(0, 0, 0, 180),
                    new Color(0, 0, 0, 0)
            };

            RadialGradientPaint gradient = new RadialGradientPaint(
                    centerX,
                    centerY,
                    radius,
                    fractions,
                    colors
            );

            fg.setPaint(gradient);

            fg.fillRect(
                    (int) rl.x,
                    (int) rl.y,
                    (int) rl.width,
                    (int) rl.height
            );
        }

        fg.dispose();

        // 3. Desenam fog-ul peste scena
        g2d.drawImage(fogImage, 0, 0, null);

        // Restauram starea originala
        g2d.setComposite(originalComposite);
        g2d.setRenderingHints(originalHints);
    }
}
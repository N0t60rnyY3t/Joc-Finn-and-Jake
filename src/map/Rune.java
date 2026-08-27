package map;

import java.awt.*;

/**
 * Rune - o runa magica in dungeon care:
 * - Poate fi activata de Finn DOAR daca este iluminata de un orb
 * - Are stari: INACTIVE, ILLUMINATED (iluminata dar neactivata), ACTIVE
 * - La activare poate declansa un efect (usa, platforma, etc.)
 */
public class Rune {

    public enum RuneState {
        INACTIVE,    // neactivata, in intuneric
        ILLUMINATED, // iluminata de un orb, poate fi activata
        ACTIVE       // activata de Finn
    }

    private static final int   RUNE_SIZE      = 48;
    private static final float ACTIVATE_RANGE = 60f; // distanta la care Finn poate activa

    private float x, y;
    private RuneState state = RuneState.INACTIVE;

    // Timer pentru animatie pulsatie cand e iluminata
    private float glowTimer = 0f;

    // ID optional pentru a identifica runa (ex: "door_1", "platform_2")
    private String id;

    public Rune(float x, float y, String id) {
        this.x  = x;
        this.y  = y;
        this.id = id;
    }

    public Rune(float x, float y) {
        this(x, y, "rune");
    }

    public float getX()       { return x; }
    public float getY()       { return y; }
    public float getCenterX() { return x + RUNE_SIZE / 2f; }
    public float getCenterY() { return y + RUNE_SIZE / 2f; }
    public String getId()     { return id; }
    public RuneState getState() { return state; }
    public boolean isActive()   { return state == RuneState.ACTIVE; }

    /**
     * Apelat la fiecare frame.
     * fog = FogOfWarEffect cu sursele de lumina actualizate deja
     * finnX, finnY = pozitia lui Finn
     * finnWantsActivate = Finn a apasat tasta de activare
     */
    public void update(FogOfWarEffect fog, float finnX, float finnY, boolean finnWantsActivate) {
        if (state == RuneState.ACTIVE) return; // deja activata, nu mai facem nimic

        glowTimer += 0.06f;

        // Verificam daca runa e iluminata
        boolean illuminated = fog.isIlluminated(getCenterX(), getCenterY());

        if (!illuminated) {
            state = RuneState.INACTIVE;
            return;
        }

        // E iluminata
        state = RuneState.ILLUMINATED;

        // Verificam daca Finn e aproape si vrea sa activeze
        if (finnWantsActivate && isFinnNear(finnX, finnY)) {
            state = RuneState.ACTIVE;
            System.out.println("Runa '" + id + "' activata!");
        }
    }

    private boolean isFinnNear(float finnX, float finnY) {
        float finnCX = finnX + 42f; // centrul Finn
        float finnCY = finnY + 42f;
        float dx = getCenterX() - finnCX;
        float dy = getCenterY() - finnCY;
        return dx * dx + dy * dy <= ACTIVATE_RANGE * ACTIVATE_RANGE;
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        switch (state) {
            case INACTIVE -> drawInactive(g2d);
            case ILLUMINATED -> drawIlluminated(g2d);
            case ACTIVE -> drawActive(g2d);
        }
    }

    private void drawInactive(Graphics2D g) {
        // Runa abia vizibila - gri inchis
        g.setColor(new Color(60, 60, 60, 180));
        g.fillOval((int)x, (int)y, RUNE_SIZE, RUNE_SIZE);

        g.setColor(new Color(90, 90, 90));
        g.drawOval((int)x, (int)y, RUNE_SIZE, RUNE_SIZE);

        // Simbol runa (X simplu)
        g.setColor(new Color(80, 80, 80));
        drawRuneSymbol(g);
    }

    private void drawIlluminated(Graphics2D g) {
        float pulse = 1f + 0.2f * (float) Math.sin(glowTimer);

        // Halo pulsator
        int haloSize = (int)(RUNE_SIZE * pulse * 1.4f);
        int haloX = (int)(x - (haloSize - RUNE_SIZE) / 2f);
        int haloY = (int)(y - (haloSize - RUNE_SIZE) / 2f);

        g.setColor(new Color(255, 200, 50, 50));
        g.fillOval(haloX, haloY, haloSize, haloSize);

        // Corp runa - galben-auriu
        g.setColor(new Color(200, 160, 20, 220));
        g.fillOval((int)x, (int)y, RUNE_SIZE, RUNE_SIZE);

        // Contur stralucitor
        g.setColor(new Color(255, 220, 80));
        g.setStroke(new BasicStroke(2f));
        g.drawOval((int)x, (int)y, RUNE_SIZE, RUNE_SIZE);

        // Simbol runa
        g.setColor(new Color(255, 240, 150));
        drawRuneSymbol(g);

        // Text hint
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        g.setColor(new Color(255, 255, 200, 180));
        g.drawString("E", (int)getCenterX() - 3, (int)y - 5);
    }

    private void drawActive(Graphics2D g) {
        // Runa activa - verde stralucitor
        g.setColor(new Color(50, 255, 100, 200));
        g.fillOval((int)x, (int)y, RUNE_SIZE, RUNE_SIZE);

        // Halo verde
        g.setColor(new Color(50, 255, 100, 60));
        g.fillOval((int)x - 10, (int)y - 10, RUNE_SIZE + 20, RUNE_SIZE + 20);

        // Contur
        g.setColor(new Color(100, 255, 150));
        g.setStroke(new BasicStroke(2f));
        g.drawOval((int)x, (int)y, RUNE_SIZE, RUNE_SIZE);

        // Simbol runa
        g.setColor(Color.WHITE);
        drawRuneSymbol(g);
    }

    /** Deseneaza un simbol simplu de runa (stea cu 6 colturi stilizata) */
    private void drawRuneSymbol(Graphics2D g) {
        int cx = (int)getCenterX();
        int cy = (int)getCenterY();
        int r  = RUNE_SIZE / 4;

        g.setStroke(new BasicStroke(1.5f));

        // Doua triunghiuri suprapuse = Star of David (simbol magic clasic)
        // Triunghi 1 (in sus)
        int[] tx1 = { cx,       cx - r, cx + r };
        int[] ty1 = { cy - r,   cy + r/2, cy + r/2 };
        g.drawPolygon(tx1, ty1, 3);

        // Triunghi 2 (in jos)
        int[] tx2 = { cx,       cx - r, cx + r };
        int[] ty2 = { cy + r,   cy - r/2, cy - r/2 };
        g.drawPolygon(tx2, ty2, 3);
    }
}
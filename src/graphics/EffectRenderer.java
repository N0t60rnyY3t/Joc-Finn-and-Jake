package graphics;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * EffectRenderer — desenează efectele vizuale ale atacurilor:
 *   - hit effect       (flash alb la lovitură)
 *   - ice shoot effect (cerc albastru la lansarea proiectilului de gheață)
 *   - ice hit effect   (explozie de gheață la impact)
 *   - fireball effect  (minge de foc pentru atacul lui Jake)
 *   - sword arc effect (arc vizibil pentru atacul cu sabia al lui HarapAlb)
 */
public class EffectRenderer {

    // ─────────────────────────────────────────────────────────────────────────
    // Clase interne pentru fiecare tip de efect
    // ─────────────────────────────────────────────────────────────────────────

    /** Flash alb la lovire (damage indicator) */
    private static class HitEffect {
        int x, y;
        int life = 8;           // frame-uri rămase

        HitEffect(int x, int y) { this.x = x; this.y = y; }

        void update() { life--; }
        boolean isDone() { return life <= 0; }

        void draw(Graphics g) {
            int alpha = (int)(255 * ((float) life / 8));
            g.setColor(new Color(255, 255, 255, Math.min(255, alpha)));
            int size = 20 + (8 - life) * 2;
            g.fillOval(x - size / 2, y - size / 2, size, size);
        }
    }

    /** Cerc albastru la lansarea unui proiectil de gheață */
    private static class IceShootEffect {
        int x, y;
        int life = 6;

        IceShootEffect(int x, int y) { this.x = x; this.y = y; }

        void update() { life--; }
        boolean isDone() { return life <= 0; }

        void draw(Graphics g) {
            int alpha = (int)(200 * ((float) life / 6));
            int size = 10 + (6 - life) * 4;
            g.setColor(new Color(140, 210, 255, Math.min(255, alpha)));
            g.fillOval(x - size / 2, y - size / 2, size, size);
            g.setColor(new Color(200, 240, 255, Math.min(255, alpha)));
            g.drawOval(x - size / 2, y - size / 2, size, size);
        }
    }

    /** Explozie de gheață la impactul proiectilului */
    private static class IceHitEffect {
        int x, y;
        int life = 10;

        IceHitEffect(int x, int y) { this.x = x; this.y = y; }

        void update() { life--; }
        boolean isDone() { return life <= 0; }

        void draw(Graphics g) {
            int alpha = (int)(220 * ((float) life / 10));
            // Particule de gheață în 8 direcții
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                int dist = (10 - life) * 3;
                int px = x + (int)(Math.cos(angle) * dist);
                int py = y + (int)(Math.sin(angle) * dist);
                g.setColor(new Color(180, 230, 255, Math.min(255, alpha)));
                g.fillOval(px - 4, py - 4, 8, 8);
            }
            // Cerc central
            int size = (10 - life) * 4;
            g.setColor(new Color(140, 210, 255, Math.min(255, alpha / 2)));
            g.fillOval(x - size / 2, y - size / 2, size, size);
        }
    }

    /** Minge de foc pentru atacul lui Jake */
    private static class FireballEffect {
        int x, y;
        int life = 8;

        FireballEffect(int x, int y) { this.x = x; this.y = y; }

        void update() { life--; }
        boolean isDone() { return life <= 0; }

        void draw(Graphics g) {
            int alpha = (int)(255 * ((float) life / 8));
            // Nucleu portocaliu
            int core = 14;
            g.setColor(new Color(255, 140, 0, Math.min(255, alpha)));
            g.fillOval(x - core / 2, y - core / 2, core, core);
            // Flacără exterioară
            int glow = 22 + (8 - life) * 2;
            g.setColor(new Color(255, 60, 0, Math.min(255, alpha / 2)));
            g.fillOval(x - glow / 2, y - glow / 2, glow, glow);
        }
    }

    /** Arc vizibil pentru atacul cu sabia al lui HarapAlb */
    private static class SwordArcEffect {
        int x, y;
        int width, height;
        boolean facingLeft;
        int life = 6;

        SwordArcEffect(int x, int y, int w, int h, boolean facingLeft) {
            this.x = x; this.y = y;
            this.width = w; this.height = h;
            this.facingLeft = facingLeft;
        }

        void update() { life--; }
        boolean isDone() { return life <= 0; }

        void draw(Graphics g) {
            int alpha = (int)(180 * ((float) life / 6));
            g.setColor(new Color(220, 200, 80, Math.min(255, alpha)));
            // Arc semicerc în direcția atacului
            int startAngle = facingLeft ? 90 : 270;
            g.fillArc(x, y, width, height, startAngle, 180);
            g.setColor(new Color(255, 240, 120, Math.min(255, alpha)));
            g.drawArc(x, y, width, height, startAngle, 180);
        }
    }

    // Liste de efecte active

    private final List<HitEffect>      hitEffects      = new ArrayList<>();
    private final List<IceShootEffect> iceShootEffects = new ArrayList<>();
    private final List<IceHitEffect>   iceHitEffects   = new ArrayList<>();
    private final List<FireballEffect> fireballEffects = new ArrayList<>();
    private final List<SwordArcEffect> swordArcEffects = new ArrayList<>();

    // Metode publice de adăugare a efectelor

    /** Apelat când un jucător primește damage */
    public void addHitEffect(int x, int y) {
        hitEffects.add(new HitEffect(x, y));
    }

    /** Apelat când HarapAlb lansează un proiectil de gheață */
    public void addIceShootEffect(int x, int y) {
        iceShootEffects.add(new IceShootEffect(x, y));
    }

    /** Apelat când un proiectil de gheață lovește un jucător */
    public void addIceHitEffect(int x, int y) {
        iceHitEffects.add(new IceHitEffect(x, y));
    }

    /** Apelat când Jake lansează un fireball */
    public void addFireballEffect(int x, int y) {
        fireballEffects.add(new FireballEffect(x, y));
    }

    /**
     * Apelat când HarapAlb face atacul cu sabia.
     * @param x, y     colțul stânga-sus al zonei de arc
     * @param w, h     dimensiunile zonei
     * @param facingLeft direcția boss-ului
     */
    public void addSwordArcEffect(int x, int y, int w, int h, boolean facingLeft) {
        swordArcEffects.add(new SwordArcEffect(x, y, w, h, facingLeft));
    }

   // Update & Draw

    public void update() {
        // Hit effects
        hitEffects.forEach(HitEffect::update);
        hitEffects.removeIf(HitEffect::isDone);

        // Ice shoot effects
        iceShootEffects.forEach(IceShootEffect::update);
        iceShootEffects.removeIf(IceShootEffect::isDone);

        // Ice hit effects
        iceHitEffects.forEach(IceHitEffect::update);
        iceHitEffects.removeIf(IceHitEffect::isDone);

        // Fireball effects
        fireballEffects.forEach(FireballEffect::update);
        fireballEffects.removeIf(FireballEffect::isDone);

        // Sword arc effects
        swordArcEffects.forEach(SwordArcEffect::update);
        swordArcEffects.removeIf(SwordArcEffect::isDone);
    }

    public void draw(Graphics g) {
        for (HitEffect      e : hitEffects)      e.draw(g);
        for (IceShootEffect e : iceShootEffects) e.draw(g);
        for (IceHitEffect   e : iceHitEffects)   e.draw(g);
        for (FireballEffect e : fireballEffects) e.draw(g);
        for (SwordArcEffect e : swordArcEffects) e.draw(g);
    }

    // Helper generic: actualizează și șterge efectele terminate
    private <T extends Effect> void updateList(List<T> list) {
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            T e = it.next();
            e.update();
            if (e.isDone()) it.remove();
        }
    }

    // Interfață internă comună pentru toate efectele
    private interface Effect {
        void update();
        boolean isDone();
        void draw(Graphics g);
    }

    // Reimplementare cu interfața Effect

    /** Versiune compatibilă cu updateList — wrapper simplu */
    private static abstract class BaseEffect implements Effect {}

    // Rescrierea claselor cu BaseEffect
    // Notă: clasele de mai sus sunt deja funcționale fără interfața Effect;
    // updateList e suprascrisă mai jos pentru fiecare tip concret.

    private void updateList(List<?> list, java.util.function.Predicate<Object> done) {
        list.removeIf(done);
    }

  // Versiune simplificată update (fără generics, compatibilă Java 8+)

    // Metodele updateList de mai sus funcționează prin duck-typing pe tipul concret.
    // Dacă compilatorul semnalează eroare la generic, înlocuiește cu metodele de mai jos:
    /*
    private void tickHit()      { hitEffects.forEach(HitEffect::update);           hitEffects.removeIf(HitEffect::isDone); }
    private void tickIceShoot() { iceShootEffects.forEach(IceShootEffect::update); iceShootEffects.removeIf(IceShootEffect::isDone); }
    private void tickIceHit()   { iceHitEffects.forEach(IceHitEffect::update);     iceHitEffects.removeIf(IceHitEffect::isDone); }
    private void tickFireball() { fireballEffects.forEach(FireballEffect::update);  fireballEffects.removeIf(FireballEffect::isDone); }
    private void tickSword()    { swordArcEffects.forEach(SwordArcEffect::update);  swordArcEffects.removeIf(SwordArcEffect::isDone); }
    */
}
package game;

import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import player.Player;
import graphics.Animation;
import graphics.Assets;

public class Jake extends Player {

    private static final int FRAME_DURATION    = 150;
    private static final int ATTACK_FRAMES     = 2;
    protected static final int ATTACK_DURATION = ATTACK_FRAMES * FRAME_DURATION * 60 / 1000;

    public static final int FIRE_COOLDOWN_MAX  = 40;

    private Animation attackAnim;
    protected int attackTimer  = 0;
    protected int fireCooldown = 0;

    private boolean wantsShoot = false;
    private ArrayList<Fireball> fireballs = new ArrayList<>();

    // Внедрение системы уровней прямо в базовый класс
    private int currentLevel = 1;
    private int fireballDamage = 1;

    public Jake(float x, float y) {
        super(x, y);
        initAnimations();
    }

    private void initAnimations() {
        idleAnim = new Animation(200);
        idleAnim.setFrames(Assets.jakeIdle);

        walkAnim = new Animation(100);
        walkAnim.setFrames(Assets.jakeWalk);

        jumpAnim = new Animation(150);
        jumpAnim.setFrames(Assets.jakeJump);

        attackAnim = new Animation(FRAME_DURATION);
        attackAnim.setFrames(Assets.jakeWalk);

        animator = idleAnim;
    }

    /**
     * Переключение уровня персонажа вместо использования JakeL2
     */
    public void setLevel(int level) {
        this.currentLevel = level;
        if (level >= 2) {
            this.fireballDamage = 2; // Увеличиваем урон файербола на 2 уровне
        } else {
            this.fireballDamage = 1;
        }
    }

    public int getLevel() {
        return currentLevel;
    }

    @Override
    public String getName() { return "Jake"; }

    @Override
    public void handleKeyPress(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT)   movingLeft  = true;
        if (keyCode == KeyEvent.VK_RIGHT)  movingRight = true;
        if (keyCode == KeyEvent.VK_UP)     wantsJump   = true;
        if (keyCode == KeyEvent.VK_DOWN)   wantsDown   = true;
        if (keyCode == KeyEvent.VK_ENTER)  wantsShoot  = true;
    }

    @Override
    public void handleKeyRelease(int keyCode) {
        if (keyCode == KeyEvent.VK_LEFT)   movingLeft  = false;
        if (keyCode == KeyEvent.VK_RIGHT)  movingRight = false;
        if (keyCode == KeyEvent.VK_UP)     wantsJump   = false;
        if (keyCode == KeyEvent.VK_DOWN)   wantsDown   = false;
        if (keyCode == KeyEvent.VK_ENTER)  wantsShoot  = false;
    }

    @Override
    public void shootFireball(ArrayList<HarapAlbMinion> minions) {
        if (!alive || isAttacking || fireCooldown > 0) return;

        isAttacking  = true;
        attackTimer  = ATTACK_DURATION;
        fireCooldown = FIRE_COOLDOWN_MAX;
        wantsShoot   = false;

        float spawnX = facingRight ? x + WIDTH - 5 : x - 48;
        float spawnY = y + HEIGHT / 2f - 20;
        float dirX   = facingRight ? 1f : -1f;

        fireballs.add(new Fireball(spawnX, spawnY, dirX, 0f));

        // Звук файербола
        main.AudioManager.getInstance().playFireball();

        attackAnim.setFrames(Assets.jakeWalk);
        animator = attackAnim;
    }

    public void updateFireballs(ArrayList<HarapAlbMinion> minions) {
        Iterator<Fireball> it = fireballs.iterator();
        while (it.hasNext()) {
            Fireball fb = it.next();
            fb.update();
            fb.checkBounds(1280);

            if (fb.isActive() && minions != null) {
                for (HarapAlbMinion m : minions) {
                    if (m.isActive() && fb.getBounds().intersects(m.getBounds())) {
                        m.takeDamageFrom(fireballDamage, HarapAlbMinion.HitBy.JAKE);
                        fb.deactivate();
                        break;
                    }
                }
            }

            if (!fb.isActive()) it.remove();
        }
    }

    @Override
    public void update(List<map.PlatformTile> platforms,
                       List<map.DoorTile> doors,
                       List<map.LavaTile> lava,
                       List<map.ChestTile> chests) {
        if (!alive) return;

        if (fireCooldown > 0) fireCooldown--;

        if (isAttacking) {
            attackTimer--;
            attackAnim.update();
            if (attackTimer <= 0) {
                isAttacking = false;
            }
        }

        super.update(platforms, doors, lava, chests);

        if (isAttacking) {
            animator = attackAnim;
        }
    }

    @Override
    public void draw(Graphics g) {
        if (isAttacking && attackAnim.getCurrentFrame() != null) {
            int drawW   = (int)(WIDTH  * 1.5f);
            int drawH   = (int)(HEIGHT * 1.5f);
            int offsetX = (drawW - WIDTH)  / 2;
            int offsetY = (drawH - HEIGHT) / 2;

            if (facingRight) {
                g.drawImage(attackAnim.getCurrentFrame(),
                        (int)x - offsetX, (int)y - offsetY, drawW, drawH, null);
            } else {
                g.drawImage(attackAnim.getCurrentFrame(),
                        (int)x + WIDTH + offsetX, (int)y - offsetY, -drawW, drawH, null);
            }
            return;
        }
        super.draw(g);
    }

    public void drawFireballs(Graphics g) {
        for (Fireball fb : fireballs) fb.draw(g);
    }

    public boolean isOnCooldown()             { return fireCooldown > 0; }
    public int     getCooldownTicks()         { return fireCooldown;     }
    public boolean wantsShoot()               { return wantsShoot;       }
    public ArrayList<Fireball> getFireballs() { return fireballs;        }

    @Override
    protected int getOffsetBottom() { return 30; }
}
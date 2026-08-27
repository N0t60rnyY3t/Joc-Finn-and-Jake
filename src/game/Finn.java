package game;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

import player.Player;
import graphics.Animation;
import graphics.Assets;

public class Finn extends Player {

    private Animation attackAnim;

    private static final int ATTACK_FRAMES   = 14;
    private static final int FRAME_DURATION  = 60;
    private static final int ATTACK_DURATION = ATTACK_FRAMES * FRAME_DURATION * 60 / 1000;

    protected int     attackTimer  = 0;
    private static final int HIT_FRAME_START = 3;
    private static final int HIT_FRAME_END   = 10;
    protected boolean hitDealt     = false;

    private boolean wantsAttack  = false;
    private ArrayList<HarapAlbMinion> pendingMinions = null;

    // Внедрение системы уровней прямо в базовый класс
    private int currentLevel = 1;
    private int attackDamage = 1;

    public Finn(float x, float y) {
        super(x, y);
        initAnimations();
    }

    /**
     * Инициализация или переинициализация анимаций и характеристик под текущий уровень
     */
    private void initAnimations() {
        idleAnim = new Animation(200);
        idleAnim.setFrames(Assets.finnIdle);

        walkAnim = new Animation(100);
        walkAnim.setFrames(Assets.finnWalk);

        jumpAnim = new Animation(150);
        jumpAnim.setFrames(Assets.finnJump);

        attackAnim = new Animation(60);
        attackAnim.setFrames(Assets.finnAttack);

        animator = idleAnim;
    }

    /**
     * Переключение уровня персонажа вместо создания FinnL2
     */
    public void setLevel(int level) {
        this.currentLevel = level;
        if (level >= 2) {
            this.attackDamage = 2; // Например, увеличенный урон на 2 уровне
            // Если на 2 уровне используются другие ассеты, их можно переназначить здесь:
            // if (Assets.finnIdleL2 != null) idleAnim.setFrames(Assets.finnIdleL2);
        } else {
            this.attackDamage = 1;
        }
    }

    public int getLevel() {
        return currentLevel;
    }

    @Override
    public String getName() { return "Finn"; }

    @Override
    public void handleKeyPress(int keyCode) {
        if (keyCode == KeyEvent.VK_A)      movingLeft  = true;
        if (keyCode == KeyEvent.VK_D)      movingRight = true;
        if (keyCode == KeyEvent.VK_W)      wantsJump   = true;
        if (keyCode == KeyEvent.VK_S)      wantsDown   = true;
        if (keyCode == KeyEvent.VK_SPACE)  wantsAttack = true;
    }

    @Override
    public void handleKeyRelease(int keyCode) {
        if (keyCode == KeyEvent.VK_A)      movingLeft  = false;
        if (keyCode == KeyEvent.VK_D)      movingRight = false;
        if (keyCode == KeyEvent.VK_W)      wantsJump   = false;
        if (keyCode == KeyEvent.VK_S)      wantsDown   = false;
        if (keyCode == KeyEvent.VK_SPACE)  wantsAttack = false;
    }

    @Override
    public void performSwordAttack(ArrayList<HarapAlbMinion> minions) {
        if (!alive || isAttacking) return;

        isAttacking    = true;
        attackTimer    = ATTACK_DURATION;
        hitDealt       = false;
        pendingMinions = minions;

        attackAnim.setFrames(Assets.finnAttack);
        animator = attackAnim;

        // Звук меча
        main.AudioManager.getInstance().playSword();
    }

    private void checkSwordHit() {
        if (hitDealt || pendingMinions == null) return;

        int currentFrame = attackAnim.getCurrentFrameIndex();
        if (currentFrame >= HIT_FRAME_START && currentFrame <= HIT_FRAME_END) {
            Rectangle attackRange = facingRight
                    ? new Rectangle((int)x + WIDTH - 10, (int)y + 10, 60, HEIGHT - 20)
                    : new Rectangle((int)x - 60,         (int)y + 10, 60, HEIGHT - 20);

            for (HarapAlbMinion m : pendingMinions) {
                if (attackRange.intersects(m.getBounds())) {
                    m.takeDamageFrom(attackDamage, HarapAlbMinion.HitBy.FINN);
                }
            }
            hitDealt = true;
        }
    }

    @Override
    public void update(java.util.List<map.PlatformTile> platforms,
                       java.util.List<map.DoorTile> doors,
                       java.util.List<map.LavaTile> lava,
                       java.util.List<map.ChestTile> chests) {
        if (!alive) return;

        if (isAttacking) {
            attackTimer--;
            checkSwordHit();

            if (attackTimer <= 0) {
                isAttacking    = false;
                hitDealt       = false;
                pendingMinions = null;
                animator       = idleAnim;
            }
        }

        super.update(platforms, doors, lava, chests);
    }

    @Override
    public void draw(Graphics g) {
        if (isAttacking) {
            attackAnim.update();
            if (attackAnim.getCurrentFrame() != null) {
                int drawW   = (int)(WIDTH  * 1.8f);
                int drawH   = (int)(HEIGHT * 1.8f);
                int offsetX = (drawW - WIDTH)  / 2;
                int offsetY = (drawH - HEIGHT) / 2;

                if (facingRight) {
                    g.drawImage(attackAnim.getCurrentFrame(),
                            (int)x - offsetX, (int)y - offsetY,
                            drawW, drawH, null);
                } else {
                    g.drawImage(attackAnim.getCurrentFrame(),
                            (int)x + WIDTH + offsetX, (int)y - offsetY,
                            -drawW, drawH, null);
                }
            }
            return;
        }
        super.draw(g);
    }

    public boolean wantsAttack()    { return wantsAttack;  }
    public boolean isFacingRight()  { return facingRight;  }
    public boolean isAttackingNow() { return isAttacking;  }

    @Override
    protected int getOffsetBottom() { return 25; }
}
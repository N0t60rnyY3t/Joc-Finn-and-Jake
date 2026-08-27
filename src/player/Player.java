package player;

import graphics.Animation;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import game.*;

public abstract class Player {
    public static final int WIDTH  = 84;
    public static final int HEIGHT = 84;

    protected float x, y;
    protected float velX = 0, velY = 0;
    protected static final float GRAVITY       = 0.55f;
    protected static final float MAX_FALL_SPEED = 14f;
    protected static final float JUMP_FORCE    = -13f;
    protected static final float MOVE_SPEED    = 4.5f;

    protected boolean facingRight = true;
    protected boolean onGround = false, alive = true;
    protected boolean movingLeft = false, movingRight = false, wantsJump = false, wantsDown = false;
    protected int health = 5;
    protected boolean isAttacking = false;

    // Режим Top-Down (вид сверху, 2D с перемещением по Y без гравитации)
    protected boolean topDownMode = false;

    protected Animation animator = null;
    protected Animation idleAnim, walkAnim, jumpAnim;
    protected boolean hasSpecialItem = false;
    private int footstepTimer = 0;

    public Player(float x, float y) {
        this.x = x;
        this.y = y;
    }


    public void setAnimator(Animation a)  { this.animator = a; }
    public float getX()                   { return x; }
    public void  setX(float x)            { this.x = x; }
    public float getY()                   { return y; }
    public void  setY(float y)            { this.y = y; }
    public float getVelX()                { return velX; }
    public void  setVelX(float vx)        { this.velX = vx; }
    public float getVelY()                { return velY; }
    public void  setVelY(float vy)        { this.velY = vy; }

    public void setTopDownMode(boolean topDown) {
        this.topDownMode = topDown;
    }

    public boolean isTopDownMode() {
        return topDownMode;
    }

    public void takeDamage(int amount) {
        this.health -= amount;
        main.AudioManager.getInstance().playHit();
        if (this.health <= 0) {
            this.health = 0;
            this.kill();
        }
    }

    public int  getHealth()           { return health; }

    public void setHealth(int health) {
        this.health = Math.max(0, health);
        if (this.health > 0) this.alive = true;
    }

    public int     getWidth()              { return WIDTH; }
    public int     getHeight()             { return HEIGHT; }
    public boolean isAlive()               { return alive; }
    public void    kill()                  { this.alive = false; }
    public void    setOnGround(boolean b)  { this.onGround = b; }
    public boolean isDropping()            { return wantsDown; }
    public boolean hasItem()               { return hasSpecialItem; }
    public void    setHasItem(boolean h)   { this.hasSpecialItem = h; }
    public void    setIdleAnim(Animation a){ this.idleAnim = a; }
    public void    setWalkAnim(Animation a){ this.walkAnim = a; }
    public void    setJumpAnim(Animation a){ this.jumpAnim = a; }

    public void performSwordAttack(ArrayList<HarapAlbMinion> minions) {}
    public void shootFireball(ArrayList<HarapAlbMinion> minions) {}

    public abstract String getName();
    public abstract void handleKeyPress(int keyCode);
    public abstract void handleKeyRelease(int keyCode);

    public void update(List<map.PlatformTile> platforms,
                       List<map.DoorTile> doors,
                       List<map.LavaTile> lava,
                       List<map.ChestTile> chests) {
        if (!alive) return;
        if (topDownMode) {
            updateTopDownLogic();
        } else {
            updateLogic();
        }
    }

    public void resetFootstep() {
        footstepTimer = 0;
    }

    /** Логика движения для стандартного Платформера (1 уровень) */
    private void updateLogic() {
        if (movingLeft)       { velX = -MOVE_SPEED; facingRight = false; }
        else if (movingRight) { velX =  MOVE_SPEED; facingRight = true;  }
        else                  { velX = 0; }

        if (onGround && (movingLeft || movingRight)) {
            if (footstepTimer <= 0) {
                main.AudioManager.getInstance().playFootstep();
                footstepTimer = 60;
            } else {
                footstepTimer--;
            }
        } else {
            footstepTimer = 0;
        }

        if (wantsJump && onGround) {
            velY = JUMP_FORCE;
            onGround = false;
            wantsJump = false;
        }
        velY += GRAVITY;
        if (velY > MAX_FALL_SPEED) velY = MAX_FALL_SPEED;

        this.x += velX;
        this.y += velY;

        Animation nextAnim = !onGround ? jumpAnim
                : (movingLeft || movingRight ? walkAnim : idleAnim);
        if (nextAnim != animator) animator = nextAnim;
        if (animator != null) animator.update();

        if (x < 0)            x = 0;
        if (x + WIDTH > 1280) x = 1280 - WIDTH;
    }

    /** Логика движения для Top-Down (2 уровень) — БЕЗ гравитации */
    private void updateTopDownLogic() {
        // Движение по горизонтали
        if (movingLeft)       { velX = -MOVE_SPEED; facingRight = false; }
        else if (movingRight) { velX =  MOVE_SPEED; facingRight = true;  }
        else                  { velX = 0; }

        // Движение по вертикали (W / UP = вверх, S / DOWN = вниз)
        if (wantsJump)        { velY = -MOVE_SPEED; }
        else if (wantsDown)   { velY =  MOVE_SPEED; }
        else                  { velY = 0; }

        boolean isMoving = velX != 0 || velY != 0;

        if (isMoving) {
            if (footstepTimer <= 0) {
                main.AudioManager.getInstance().playFootstep();
                footstepTimer = 60;
            } else {
                footstepTimer--;
            }
        } else {
            footstepTimer = 0;
        }

        this.x += velX;
        this.y += velY;

        Animation nextAnim = isMoving ? walkAnim : idleAnim;
        if (nextAnim != animator) animator = nextAnim;
        if (animator != null) animator.update();

        // Ограничения карты
        if (x < 0)                      x = 0;
        if (x + WIDTH > 1280)           x = 1280 - WIDTH;
        if (y < 0)                      y = 0;
        if (y + HEIGHT > main.Game.HEIGHT) y = main.Game.HEIGHT - HEIGHT;
    }

    public void draw(Graphics g) {
        if (animator != null && animator.getCurrentFrame() != null) {
            if (facingRight)
                g.drawImage(animator.getCurrentFrame(), (int)x,         (int)y,  WIDTH,  HEIGHT, null);
            else
                g.drawImage(animator.getCurrentFrame(), (int)x + WIDTH, (int)y, -WIDTH,  HEIGHT, null);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int)x + 25, (int)y + 15, WIDTH - 50, HEIGHT - 15 - getOffsetBottom());
    }

    protected abstract int getOffsetBottom();

    public void setAlive(boolean alive) {
        this.alive = alive;
    }
}
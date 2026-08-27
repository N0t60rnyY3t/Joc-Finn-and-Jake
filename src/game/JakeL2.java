package game;

import graphics.Animation;
import graphics.Assets;

import java.awt.event.KeyEvent;
import java.util.List;

public class JakeL2 extends Jake {

    private Animation walkFAnim, walkBAnim;
    private boolean movingUp = false, movingDown = false;
    private int footstepTimer = 0;

    public JakeL2(float x, float y) {
        super(x, y);

        walkFAnim = new Animation(150);
        walkFAnim.setFrames(Assets.jake2WalkF);

        walkBAnim = new Animation(150);
        walkBAnim.setFrames(Assets.jake2WalkB);

        // refoloseste animatiile normale pentru idle si stanga/dreapta
        idleAnim = new Animation(200);
        idleAnim.setFrames(Assets.jakeIdle);

        walkAnim = new Animation(100);
        walkAnim.setFrames(Assets.jakeWalk);

        animator = idleAnim;
    }

    @Override
    public void handleKeyPress(int keyCode) {
        super.handleKeyPress(keyCode);
        if (keyCode == KeyEvent.VK_UP)   movingUp   = true;
        if (keyCode == KeyEvent.VK_DOWN) movingDown = true;
    }

    @Override
    public void handleKeyRelease(int keyCode) {
        super.handleKeyRelease(keyCode);
        if (keyCode == KeyEvent.VK_UP)   movingUp   = false;
        if (keyCode == KeyEvent.VK_DOWN) movingDown = false;
    }

    @Override
    public void shootFireball(java.util.ArrayList<HarapAlbMinion> minions) {
        if (!isAlive() || isAttacking || fireCooldown > 0) return;

        isAttacking  = true;
        attackTimer  = ATTACK_DURATION;
        fireCooldown = FIRE_COOLDOWN_MAX;

        float spawnX, spawnY;
        float dirX = 0, dirY = 0;

        if (movingUp) {
            dirX = 0; dirY = -1;
            spawnX = x + WIDTH / 2f - 8;
            spawnY = y - 16;
        } else if (movingDown) {
            dirX = 0; dirY = 1;
            spawnX = x + WIDTH / 2f - 8;
            spawnY = y + HEIGHT;
        } else if (!facingRight) {
            dirX = -1; dirY = 0;
            spawnX = x - 48;
            spawnY = y + HEIGHT / 2f - 20;
        } else {
            dirX = 1; dirY = 0;
            spawnX = x + WIDTH - 5;
            spawnY = y + HEIGHT / 2f - 20;
        }

        getFireballs().add(new Fireball(spawnX, spawnY, dirX, dirY));
    }

    @Override
    public void update(List<map.PlatformTile> platforms,
                       List<map.DoorTile> doors,
                       List<map.LavaTile> lava,
                       List<map.ChestTile> chests) {
        if (!isAlive()) return;

        if (fireCooldown > 0) fireCooldown--;

        if (isAttacking) {
            attackTimer--;
            if (attackTimer <= 0) {
                isAttacking = false;
                animator = idleAnim;
            }
        }

        // miscare pe X
        if (movingLeft)       { velX = -MOVE_SPEED; facingRight = false; }
        else if (movingRight) { velX =  MOVE_SPEED; facingRight = true;  }
        else                  { velX = 0; }

        // miscare pe Y - fara gravitatie
        if (movingUp)        velY = -MOVE_SPEED;
        else if (movingDown) velY =  MOVE_SPEED;
        else                 velY = 0;

        // Footstep sunet
        if (movingLeft || movingRight || movingUp || movingDown) {
            if (footstepTimer <= 0) {
                main.AudioManager.getInstance().playFootstep();
                footstepTimer = 55;
            } else {
                footstepTimer--;
            }
        } else {
            footstepTimer = 0;
        }

        x += velX;
        y += velY;

        // limite ecran
        if (x < 0)            x = 0;
        if (x + WIDTH > 1280) x = 1280 - WIDTH;
        if (y < 0)            y = 0;
        if (y + HEIGHT > 720) y = 720 - HEIGHT;

        // animatie
        if (!isAttacking) {
            Animation next;
            if (movingUp)                next = walkFAnim;
            else if (movingDown)         next = walkBAnim;
            else if (movingLeft || movingRight) next = walkAnim;
            else                         next = idleAnim;

            if (next != animator) animator = next;
            if (animator != null) animator.update();
        }
    }

    // in JakeL2.java
    @Override
    public void takeDamage(int amount) {
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            this.kill();
        }
    }

    @Override
    protected int getOffsetBottom() { return 30; }
}
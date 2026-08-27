package game;

import graphics.Animation;
import graphics.Assets;

import java.awt.event.KeyEvent;
import java.util.List;

public class FinnL2 extends Finn {

    private Animation walkFAnim, walkBAnim;
    private boolean movingUp = false, movingDown = false;
    private int footstepTimer = 0;

    public FinnL2(float x, float y) {
        super(x, y);

        walkFAnim = new Animation(150);
        walkFAnim.setFrames(Assets.finn2WalkF);

        walkBAnim = new Animation(150);
        walkBAnim.setFrames(Assets.finn2WalkB);

        // refoloseste animatiile normale pentru idle si stanga/dreapta
        idleAnim = new Animation(200);
        idleAnim.setFrames(Assets.finnIdle);

        walkAnim = new Animation(100);
        walkAnim.setFrames(Assets.finnWalk);

        animator = idleAnim;
    }

    @Override
    public void handleKeyPress(int keyCode) {
        super.handleKeyPress(keyCode);
        if (keyCode == KeyEvent.VK_W) movingUp   = true;
        if (keyCode == KeyEvent.VK_S) movingDown  = true;
    }

    @Override
    public void handleKeyRelease(int keyCode) {
        super.handleKeyRelease(keyCode);
        if (keyCode == KeyEvent.VK_W) movingUp   = false;
        if (keyCode == KeyEvent.VK_S) movingDown  = false;
    }

    @Override
    public void update(List<map.PlatformTile> platforms,
                       List<map.DoorTile> doors,
                       List<map.LavaTile> lava,
                       List<map.ChestTile> chests) {
        if (!isAlive()) return;

        if (isAttacking) {
            attackTimer--;
            if (attackTimer <= 0) {
                isAttacking = false;
                hitDealt    = false;
                animator    = idleAnim;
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

        // Footstep sunet — la miscare pe X sau Y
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

    // in FinnL2.java
    @Override
    public void takeDamage(int amount) {
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            this.kill();
        }
    }

    @Override
    protected int getOffsetBottom() { return 25; }
}
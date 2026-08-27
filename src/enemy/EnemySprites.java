package enemy;/*
package enemy;

import graphics.Animation;
import graphics.Assets;
import player.Player;

import java.awt.*;
import java.awt.image.BufferedImage;

//  Lich
public class Lich {

    public static final int WIDTH  = 80;
    public static final int HEIGHT = 80;

    private float x, y;
    private int hp = 10;
    private boolean vulnerable = false;
    private int activeRunes = 0;

    private Animation idleAnim;
    private Animation attackAnim;
    private Animation currentAnim;

    public Lich(float x, float y) {
        this.x = x;
        this.y = y;
        idleAnim   = new Animation(220); idleAnim.setFrames(Assets.lichIdle);
        attackAnim = new Animation(100); attackAnim.setFrames(Assets.lichAttack);
        currentAnim = idleAnim;
    }

    public void update() {
        if (currentAnim != null) currentAnim.update();
    }

    public void draw(Graphics g) {
        BufferedImage frame = (currentAnim != null) ? currentAnim.getCurrentFrame() : null;
        if (frame != null) {
            g.drawImage(frame, Math.round(x), Math.round(y), WIDTH, HEIGHT, null);
        } else {
            g.setColor(new Color(30, 90, 30));
            g.fillRect(Math.round(x), Math.round(y), WIDTH, HEIGHT);
        }
        drawHpBar(g);
    }

    private void drawHpBar(Graphics g) {
        int barW = 64, barH = 7;
        int bx = Math.round(x) + (WIDTH - barW) / 2;
        int by = Math.round(y) - 12;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(bx, by, barW, barH);
        g.setColor(new Color(60, 200, 60));
        g.fillRect(bx, by, barW * hp / 10, barH);
        g.setColor(Color.WHITE);
        g.drawRect(bx, by, barW, barH);
    }

    public void takeDamage(int dmg)          { hp = Math.max(0, hp - dmg); }
    public void setVulnerable(boolean v)     { this.vulnerable = v; currentAnim = v ? attackAnim : idleAnim; }
    public void setActiveRunes(int n)        { this.activeRunes = n; }
    public boolean isVulnerable()            { return vulnerable; }
    public boolean isDead()                  { return hp <= 0; }
    public int getHp()                       { return hp; }
    public float getX()                      { return x; }
    public float getY()                      { return y; }
    public Rectangle getBounds()             { return new Rectangle(Math.round(x), Math.round(y), WIDTH, HEIGHT); }
}


//  SkeletonMinion
class SkeletonMinion {

    public static final int WIDTH  = 48;
    public static final int HEIGHT = 56;

    private float x, y;
    private int hp = 2;
    private boolean active = true;
    private boolean dying  = false;
    private float velX;

    private Animation walkAnim;
    private Animation deathAnim;

    public SkeletonMinion(float x, float y) {
        this.x = x;
        this.y = y;
        this.velX = (Math.random() > 0.5) ? 1.8f : -1.8f;
        walkAnim  = new Animation(130); walkAnim.setFrames(Assets.skeletonWalk);
        deathAnim = new Animation(120); deathAnim.setFrames(Assets.skeletonDeath);
    }

    public void update(Player target) {
        if (!active) return;
        if (dying) {
            deathAnim.update();
            if (deathAnim.isDone()) active = false;
            return;
        }
        if (target != null)
            velX = (target.getX() > x) ? 1.8f : -1.8f;
        x += velX;
        walkAnim.update();
    }

    public void draw(Graphics g) {
        if (!active) return;
        Animation anim = dying ? deathAnim : walkAnim;
        BufferedImage frame = anim.getCurrentFrame();
        if (frame != null) {
            if (velX < 0) {
                g.drawImage(frame, Math.round(x) + WIDTH, Math.round(y), -WIDTH, HEIGHT, null);
            } else {
                g.drawImage(frame, Math.round(x), Math.round(y), WIDTH, HEIGHT, null);
            }
        } else {
            g.setColor(new Color(160, 160, 100));
            g.fillRect(Math.round(x), Math.round(y), WIDTH, HEIGHT);
        }
    }

    public void takeDamage(int dmg) {
        if (dying) return;
        hp -= dmg;
        if (hp <= 0) {
            dying = true;
            deathAnim.setFrames(Assets.skeletonDeath);
        }
    }

    public void attack(Player p) { p.takeDamage(1); }

    public boolean isActive()    { return active; }
    public float getX()          { return x; }
    public float getY()          { return y; }
    public Rectangle getBounds() { return new Rectangle(Math.round(x), Math.round(y), WIDTH, HEIGHT); }
}


//  Monster
class Monster {

    public static final int WIDTH  = 56;
    public static final int HEIGHT = 56;

    private float x, y;
    private boolean triggered = false;
    private float velX = 2.2f;

    private Animation moveAnim;

    public Monster(float x, float y) {
        this.x = x;
        this.y = y;
        moveAnim = new Animation(100);
        moveAnim.setFrames(Assets.monsterMove);
    }

    public void update() {
        x += velX;
        if (x <= 0 || x + WIDTH >= 1280) velX = -velX;
        moveAnim.update();
    }

    public void draw(Graphics g) {
        BufferedImage frame = moveAnim.getCurrentFrame();
        if (frame != null) {
            g.drawImage(frame, Math.round(x), Math.round(y), WIDTH, HEIGHT, null);
        } else {
            g.setColor(new Color(120, 0, 0));
            g.fillRect(Math.round(x), Math.round(y), WIDTH, HEIGHT);
        }
    }

    public void onContact(Player p) {
        if (getBounds().intersects(p.getBounds())) {
            triggered = true;
            throw new exception.DeathException("Monstrul te-a ucis!");
        }
    }

    public boolean isTriggered()  { return triggered; }
    public float getX()           { return x; }
    public float getY()           { return y; }
    public Rectangle getBounds()  { return new Rectangle(Math.round(x), Math.round(y), WIDTH, HEIGHT); }
}


//  PrincessBubblegum (NPC)
class PrincessBubblegum {

    public static final int WIDTH  = 48;
    public static final int HEIGHT = 64;

    private float x, y;
    private boolean rescued = false;
    private Animation idleAnim;

    public PrincessBubblegum(float x, float y) {
        this.x = x;
        this.y = y;
        idleAnim = new Animation(250);
        idleAnim.setFrames(Assets.princessIdle);
    }

    public void update() { idleAnim.update(); }

    public void draw(Graphics g) {
        BufferedImage frame = idleAnim.getCurrentFrame();
        if (frame != null) {
            g.drawImage(frame, Math.round(x), Math.round(y), WIDTH, HEIGHT, null);
        } else {
            g.setColor(new Color(240, 130, 180));
            g.fillRect(Math.round(x), Math.round(y), WIDTH, HEIGHT);
        }
        if (rescued) {
            g.setColor(new Color(255, 255, 255, 200));
            g.fillRoundRect(Math.round(x) - 40, Math.round(y) - 30, 180, 24, 8, 8);
            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("Arial", Font.PLAIN, 11));
            g.drawString("Multumesc ca m-ati salvat!", Math.round(x) - 36, Math.round(y) - 13);
        }
    }

    public void rescue()          { this.rescued = true; }
    public boolean isRescued()    { return rescued; }
    public float getX()           { return x; }
    public float getY()           { return y; }
    public Rectangle getBounds()  { return new Rectangle(Math.round(x), Math.round(y), WIDTH, HEIGHT); }
}*/

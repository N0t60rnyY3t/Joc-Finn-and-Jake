package player;

import exception.DeathException;
import map.DoorTile;
import map.LavaTile;
import map.PlatformTile;
import map.ChestTile;

import java.awt.*;
import java.util.List;

public class CollisionDetector {

    private static final Rectangle pRect = new Rectangle();
    private static final Rectangle tRect = new Rectangle();

    public static void resolve(Player p,
                               List<PlatformTile> platforms, //liste polimorfice. player.CollisionDetector.resolve(...) unde se iterează prin liste polimorfice de PlatformTile
                               List<DoorTile> doors,
                               List<LavaTile> lava,
                               List<ChestTile> chests) throws DeathException{
        if (!p.isAlive()) return;

        p.setOnGround(false);

        updatePlayerRect(p);

        for (PlatformTile tile : platforms) {
            Rectangle tb = tile.getBounds();
            tRect.setBounds(tb.x, tb.y, tb.width, tb.height);
            if (pRect.intersects(tRect)) {
                handleSolidCollision(p, tRect, tile.getHeight(), tile);
                updatePlayerRect(p);
            }
        }

        if (chests != null) {
            for (ChestTile chest : chests) {
                Rectangle cb = chest.getBounds();
                tRect.setBounds(cb.x, cb.y, cb.width, cb.height);
                if (pRect.intersects(tRect)) {
                    handleSolidCollision(p, tRect, 64, null);
                    updatePlayerRect(p);
                }
            }
        }

        updatePlayerRect(p);
        for (LavaTile l : lava) {
            Rectangle lb = l.getBounds();
            if (pRect.intersects(lb)) {
                p.kill();
                throw new DeathException(p.getName() + " a cazut in lava!", DeathException.Cause.LAVA);

            }
        }

        for (DoorTile d : doors) {
            Rectangle db = d.getBounds();
            if (pRect.intersects(db) && d.isOpen()) {
                System.out.println(p.getName() + " a ajuns la final!");
            }
        }
    }

    private static void updatePlayerRect(Player p) {
        Rectangle b = p.getBounds();
        pRect.setBounds(b.x, b.y, b.width, b.height);
    }

    private static void handleSolidCollision(Player p, Rectangle tBounds,
                                             int tileHeight, PlatformTile tile) {
        if (tileHeight <= 20) {
            if (p.isDropping())    return;
            if (p.getVelY() < 0)   return;
        }

        int overlapTop    = (pRect.y + pRect.height) - tBounds.y;
        int overlapBottom = (tBounds.y + tBounds.height) - pRect.y;
        int overlapLeft   = (pRect.x + pRect.width)  - tBounds.x;
        int overlapRight  = (tBounds.x + tBounds.width)  - pRect.x;

        boolean fromTop    = overlapTop <= overlapBottom && overlapTop <= overlapLeft && overlapTop <= overlapRight;
        boolean fromBottom = overlapBottom < overlapTop  && overlapBottom <= overlapLeft && overlapBottom <= overlapRight;
        boolean fromLeft   = overlapLeft < overlapTop    && overlapLeft < overlapBottom  && overlapLeft <= overlapRight;
        boolean fromRight  = overlapRight < overlapTop   && overlapRight < overlapBottom && overlapRight < overlapLeft;

        if (fromTop && p.getVelY() >= 0) {
            int feetOffset = pRect.height + (pRect.y - (int) p.getY());
            p.setY(tBounds.y - feetOffset);
            p.setVelY(1f);
            p.setOnGround(true);
            if (tile instanceof map.MovingPlatform) {
                p.setX(p.getX() + ((map.MovingPlatform) tile).getDeltaX());
            }
        } else if (fromBottom && p.getVelY() < 0) {
            p.setY(tBounds.y + tBounds.height - (pRect.y - (int) p.getY()));
            p.setVelY(0f);
        } else if (fromLeft && tileHeight > 20) {
            p.setX(tBounds.x - p.getWidth() + (p.getWidth() - pRect.width) / 2 - 1);
            p.setVelX(0);
        } else if (fromRight && tileHeight > 20) {
            p.setX(tBounds.x + tBounds.width - (p.getWidth() - pRect.width) / 2 + 1);
            p.setVelX(0);
        }
    }
}
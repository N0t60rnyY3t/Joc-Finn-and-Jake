package game;
// Implementat Tautul Danil
import main.Game;
import player.Player;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class Shop {

    private boolean open = false;
    private int     selectedIndex = 0;

    private final List<ShopItem> items = new ArrayList<>();

    private final Player finn;
    private final Player jake;
    private       int[]  coinRef;

    private static final Color BG_COLOR       = new Color(20,  12,  45,  220);
    private static final Color BORDER_COLOR   = new Color(180, 140, 60);
    private static final Color SELECTED_COLOR = new Color(80,  60,  160, 200);
    private static final Color TEXT_COLOR     = Color.WHITE;
    private static final Color COIN_COLOR     = new Color(255, 215, 0);
    private static final Color CANT_AFFORD    = new Color(180, 60,  60);

    public Shop(Player finn, Player jake) {
        this.finn    = finn;
        this.jake    = jake;
        this.coinRef = new int[]{0};

        items.add(new ShopItem(
                ShopItem.Type.HEALING_POTION,
                "Health Potion",
                "+2 HP pentru Finn & Jake",
                10
        ));
        items.add(new ShopItem(
                ShopItem.Type.FINN_BOOST,
                "Power Boost (dev)",
                "Finn da +1 damage [Level 3]",
                25
        ));
    }

    public void setCoins(int[] ref) { this.coinRef = ref; }

    public boolean isOpen() { return open; }

    public void toggle() {
        // Dacă este activat Hardcore Mode, nu permitem deschiderea shop-ului
        if (main.Game.hardcoreMode) {
            return;
        }
        this.open = !this.open;
        this.selectedIndex = 0;
    }

    public void handleKey(int keyCode) {
        // Acopera cazul in care Hardcore este activat cat timp shop-ul era deja deschis.
        if (main.Game.hardcoreMode) {
            open = false;
            return;
        }
        if (!open) return;

        if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_W) {
            selectedIndex = (selectedIndex - 1 + items.size()) % items.size();
        } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_S) {
            selectedIndex = (selectedIndex + 1) % items.size();
        } else if (keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            tryBuy();
        } else if (keyCode == KeyEvent.VK_B || keyCode == KeyEvent.VK_ESCAPE) {
            open = false;
        }
    }

    private void tryBuy() {
        ShopItem item = items.get(selectedIndex);
        if (coinRef[0] < item.getCost()) return;

        coinRef[0] -= item.getCost();
        main.AudioManager.getInstance().playSFX("buy");

        switch (item.getType()) {
            case HEALING_POTION:
                applyHeal(finn, 2);
                applyHeal(jake, 2);
                break;
            case FINN_BOOST:
                System.out.println("[Shop] Finn Power Boost cumparat (activ in Level 3)");
                break;
        }
    }

    private void applyHeal(Player p, int amount) {
        int newHp = Math.min(p.getHealth() + amount, 5);
        p.setHealth(newHp);
    }

    public void draw(Graphics g) {
        if (main.Game.hardcoreMode) {
            open = false;
            return;
        }
        if (!open) return;

        int panelW = 420;
        int panelH = 80 + items.size() * 80 + 60;
        int panelX = (Game.WIDTH  - panelW) / 2;
        int panelY = (Game.HEIGHT - panelH) / 2;

        g.setColor(BG_COLOR);
        g.fillRoundRect(panelX, panelY, panelW, panelH, 20, 20);
        g.setColor(BORDER_COLOR);
        ((Graphics2D) g).setStroke(new BasicStroke(3));
        g.drawRoundRect(panelX, panelY, panelW, panelH, 20, 20);

        g.setFont(new Font("Arial", Font.BOLD, 26));
        g.setColor(COIN_COLOR);
        String title = "SHOP";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, panelX + (panelW - tw) / 2, panelY + 40);

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(COIN_COLOR);
        g.drawString("Coins: " + coinRef[0], panelX + 16, panelY + 65);

        for (int i = 0; i < items.size(); i++) {
            ShopItem item = items.get(i);
            int itemY  = panelY + 80 + i * 80;
            boolean sel        = (i == selectedIndex);
            boolean canAfford  = coinRef[0] >= item.getCost();

            if (sel) {
                g.setColor(SELECTED_COLOR);
                g.fillRoundRect(panelX + 8, itemY, panelW - 16, 70, 12, 12);
                g.setColor(BORDER_COLOR);
                g.drawRoundRect(panelX + 8, itemY, panelW - 16, 70, 12, 12);
            }

            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(canAfford ? TEXT_COLOR : CANT_AFFORD);
            g.drawString((sel ? "► " : "  ") + item.getName(), panelX + 20, itemY + 24);

            g.setFont(new Font("Arial", Font.PLAIN, 13));
            g.setColor(new Color(200, 200, 200));
            g.drawString(item.getDescription(), panelX + 28, itemY + 44);

            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.setColor(canAfford ? COIN_COLOR : CANT_AFFORD);
            String priceStr = item.getCost() + " coins";
            int pw = g.getFontMetrics().stringWidth(priceStr);
            g.drawString(priceStr, panelX + panelW - pw - 20, itemY + 24);
        }

        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(new Color(180, 180, 180));
        String hint = "[↑↓] Naviga   [ENTER] Cumpara   [B/ESC] Inchide";
        int hw = g.getFontMetrics().stringWidth(hint);
        g.drawString(hint, panelX + (panelW - hw) / 2, panelY + panelH - 14);
    }

    public int getCoins()              { return coinRef[0]; }
    public void setCoinsValue(int c)   { coinRef[0] = c; }
}

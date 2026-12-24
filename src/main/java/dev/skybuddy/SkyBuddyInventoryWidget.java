package dev.skybuddy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;

/** A compact action panel shown beside the player's inventory. */
public final class SkyBuddyInventoryWidget {
    private static final String[] LABELS = {"Backpack", "Bazaar", "Auction House", "Wardrobe", "Collection", "Pets", "Skills", "Fast Travel"};
    private static final String[] COMMANDS = {"storage", "bz", "ah", "wardrobe", "collection", "pets", "skills", "warp"};
    private SkyBuddyInventoryWidget() {}
    public static boolean supports(Screen screen) { return screen instanceof InventoryScreen; }
    private static int panelX(Screen screen) { return Math.max(4, Math.min(screen.width - 136, screen.width / 2 + 104)); }
    private static int panelY(Screen screen) { return Math.max(4, Math.min(screen.height - 164, screen.height / 2 - 58)); }
    public static void render(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (!supports(screen)) return;
        int x = panelX(screen), y = panelY(screen);
        g.fill(x - 2, y - 2, x + 132, y + 160, 0xFF071321);
        g.fill(x - 1, y - 1, x + 131, y + 159, 0xFF4FC8F0);
        g.fill(x, y, x + 130, y + 158, 0xF2112034);
        g.text(Minecraft.getInstance().font, "SKYBUDDY", x + 8, y + 7, 0xFF8FE5FF);
        g.fill(x + 7, y + 20, x + 103, y + 21, 0xFF355A78);
        for (int i = 0; i < LABELS.length; i++) {
            int by = y + 27 + i * 16;
            boolean hover = mouseX >= x + 5 && mouseX <= x + 105 && mouseY >= by && mouseY <= by + 14;
            g.fill(x + 5, by, x + 105, by + 14, hover ? 0xFF315C7A : 0xFF1B344D);
            g.text(Minecraft.getInstance().font, LABELS[i], x + 12, by + 3, 0xFFF0F8FF);
        }
    }
    /** Return false to consume clicks inside our panel. */
    public static boolean click(Screen screen, MouseButtonEvent event) {
        if (!supports(screen) || event.button() != 0) return true;
        int x = panelX(screen), y = panelY(screen);
        int mx = (int) event.x(), my = (int) event.y();
        if (mx < x - 2 || mx > x + 132 || my < y - 2 || my > y + 160) return true;
        int index = (my - (y + 27)) / 16;
        if (index >= 0 && index < COMMANDS.length && my >= y + 27 && my <= y + 27 + 8 * 16) {
            if (index == 0 && !SkyBuddyConfig.backpackShortcut) Minecraft.getInstance().gui.setScreen(null);
            else if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.connection.sendCommand(COMMANDS[index]);
                Minecraft.getInstance().gui.setScreen(null);
            }
        }
        return false;
    }
}

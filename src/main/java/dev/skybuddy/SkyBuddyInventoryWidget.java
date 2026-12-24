package dev.skybuddy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.WeakHashMap;

/** Small companion button and pop-out action panel attached to the player inventory. */
public final class SkyBuddyInventoryWidget {
    private static final Map<Screen, Boolean> OPEN = new WeakHashMap<>();
    private static final String[] LABELS = {"▣  Backpack", "✦  Bazaar", "◉  Profile", "⚔  Skills", "⌖  Fast Travel", "⚙  Settings"};
    private static final String[] COMMANDS = {"storage", "bz", "profile", "skills", "warp", "settings"};

    private SkyBuddyInventoryWidget() {}

    public static boolean supports(Screen screen) {
        return screen instanceof InventoryScreen;
    }

    private static int buttonX(Screen screen) {
        return Math.min(screen.width - 25, screen.width / 2 + 94);
    }

    private static int buttonY(Screen screen) {
        return screen.height / 2 - 78;
    }

    public static void render(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (!supports(screen)) return;
        int x = buttonX(screen), y = buttonY(screen);
        boolean open = OPEN.getOrDefault(screen, false);
        g.fill(x - 2, y - 2, x + 24, y + 24, 0xFF071321);
        g.fill(x - 1, y - 1, x + 23, y + 23, 0xFF55C9F2);
        g.fill(x, y, x + 22, y + 22, 0xFF17334D);
        g.centeredText(Minecraft.getInstance().font, "🐉", x + 11, y + 6, 0xFFFFFFFF);

        if (!open) return;
        int px = Math.max(4, Math.min(screen.width - 116, x + 27));
        int py = Math.max(4, Math.min(screen.height - 132, y - 4));
        g.fill(px - 2, py - 2, px + 112, py + 128, 0xFF071321);
        g.fill(px - 1, py - 1, px + 111, py + 127, 0xFF4FC8F0);
        g.fill(px, py, px + 110, py + 126, 0xF2112034);
        g.text(Minecraft.getInstance().font, "SKYBUDDY", px + 8, py + 7, 0xFF8FE5FF);
        g.fill(px + 7, py + 20, px + 103, py + 21, 0xFF355A78);
        for (int i = 0; i < LABELS.length; i++) {
            int by = py + 25 + i * 16;
            boolean hover = mouseX >= px + 5 && mouseX <= px + 105 && mouseY >= by && mouseY <= by + 14;
            g.fill(px + 5, by, px + 105, by + 14, hover ? 0xFF315C7A : 0xFF1B344D);
            g.text(Minecraft.getInstance().font, LABELS[i], px + 10, by + 3, 0xFFF0F8FF);
        }
    }

    /** Returns false to consume clicks inside our panel so vanilla won't close the inventory. */
    public static boolean click(Screen screen, MouseButtonEvent event) {
        if (!supports(screen) || event.button() != 0) return true;
        int mx = (int) event.x(), my = (int) event.y();
        int x = buttonX(screen), y = buttonY(screen);
        boolean open = OPEN.getOrDefault(screen, false);
        if (mx >= x - 2 && mx <= x + 24 && my >= y - 2 && my <= y + 24) {
            OPEN.put(screen, !open);
            return false;
        }
        if (!open) return true;

        int px = Math.max(4, Math.min(screen.width - 116, x + 27));
        int py = Math.max(4, Math.min(screen.height - 132, y - 4));
        if (mx >= px - 2 && mx <= px + 112 && my >= py - 2 && my <= py + 128) {
            int index = (my - (py + 25)) / 16;
            if (index >= 0 && index < COMMANDS.length && my >= py + 25 && my <= py + 25 + 6 * 16) {
                if (index == 5) {
                    Minecraft.getInstance().gui.setScreen(new SkyBuddyScreen(true));
                } else if (index == 0 && !SkyBuddyConfig.backpackShortcut) {
                    Minecraft.getInstance().gui.setScreen(null);
                } else if (Minecraft.getInstance().player != null) {
                    Minecraft.getInstance().player.connection.sendCommand(COMMANDS[index]);
                    Minecraft.getInstance().gui.setScreen(null);
                }
            }
            return false;
        }
        return true;
    }
}

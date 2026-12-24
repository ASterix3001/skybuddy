package dev.skybuddy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class SkyBuddyScreen extends Screen {
    private boolean settings;

    public SkyBuddyScreen() {
        super(Component.literal("SkyBuddy"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB9101728);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int cx = width / 2;
        int cy = height / 2;
        panel(g, cx - 155, cy - 112, cx + 155, cy + 112, 0xF21B2940);
        g.centeredText(font, "SKYBUDDY", cx, cy - 98, 0xFFFFFFFF);
        g.centeredText(font, settings ? "COMPANION SETTINGS" : "QUICK ACCESS", cx, cy - 82, 0xFF8FDFFF);

        if (!settings) {
            g.centeredText(font, "✦", cx, cy - 12, SkyBuddyConfig.buddyColor);
            g.centeredText(font, "Your little sidekick", cx, cy + 8, 0xFFDAE8F7);
            button(g, cx - 132, cy - 55, cx - 12, cy - 23, "Backpack", 0xFF345D78);
            button(g, cx + 12, cy - 55, cx + 132, cy - 23, "Bazaar", 0xFF345D78);
            button(g, cx - 132, cy - 15, cx - 12, cy + 17, "Profile", 0xFF345D78);
            button(g, cx + 12, cy - 15, cx + 132, cy + 17, "Skills", 0xFF345D78);
            button(g, cx - 132, cy + 25, cx - 12, cy + 57, "Fast Travel", 0xFF345D78);
            button(g, cx + 12, cy + 25, cx + 132, cy + 57, "Settings", 0xFF52617E);
            g.centeredText(font, "Click an option • Esc to close", cx, cy + 83, 0xFF9EADC0);
        } else {
            g.text(font, "Buddy visibility: " + (SkyBuddyConfig.enabled ? "ON" : "OFF"), cx - 122, cy - 48, 0xFFFFFFFF);
            g.text(font, "Backpack shortcut: " + (SkyBuddyConfig.backpackShortcut ? "ON" : "OFF"), cx - 122, cy - 18, 0xFFFFFFFF);
            g.text(font, "Buddy size: " + SkyBuddyConfig.scale + "%", cx - 122, cy + 12, 0xFFFFFFFF);
            g.text(font, "Skin: " + SkyBuddyConfig.skin, cx - 122, cy + 42, 0xFFFFFFFF);
            button(g, cx + 74, cy - 58, cx + 130, cy - 32, "Toggle", 0xFF345D78);
            button(g, cx + 74, cy - 28, cx + 130, cy - 2, "Toggle", 0xFF345D78);
            button(g, cx + 74, cy + 2, cx + 130, cy + 28, "- / +", 0xFF345D78);
            button(g, cx + 74, cy + 32, cx + 130, cy + 58, "Change", 0xFF345D78);
            button(g, cx - 58, cy + 72, cx + 58, cy + 98, "Back", 0xFF52617E);
            g.centeredText(font, "Settings save automatically", cx, cy + 61, 0xFF9EADC0);
        }
    }

    private void button(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, String label, int color) {
        boolean hover = minecraft != null && minecraft.mouseHandler.xpos() >= 0
                && x1 <= mouseX() && mouseX() <= x2 && y1 <= mouseY() && mouseY() <= y2;
        g.fill(x1, y1, x2, y2, hover ? 0xFF527FA0 : color);
        g.centeredText(font, label, (x1 + x2) / 2, y1 + 10, 0xFFFFFFFF);
    }

    private int mouseX() {
        return (int) (minecraft.mouseHandler.xpos() * width / minecraft.getWindow().getScreenWidth());
    }

    private int mouseY() {
        return (int) (minecraft.mouseHandler.ypos() * height / minecraft.getWindow().getScreenHeight());
    }

    private static void panel(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
        g.fill(x1, y1, x2, y1 + 2, 0xFF62C9F4);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = (int) event.x();
        int y = (int) event.y();
        int cx = width / 2;
        int cy = height / 2;
        if (!settings) {
            if (inside(x, y, cx - 132, cy - 55, cx - 12, cy - 23)) runShortcut("storage");
            else if (inside(x, y, cx + 12, cy - 55, cx + 132, cy - 23)) runShortcut("bz");
            else if (inside(x, y, cx - 132, cy - 15, cx - 12, cy + 17)) runShortcut("profile");
            else if (inside(x, y, cx + 12, cy - 15, cx + 132, cy + 17)) runShortcut("skills");
            else if (inside(x, y, cx - 132, cy + 25, cx - 12, cy + 57)) runShortcut("warp");
            else if (inside(x, y, cx + 12, cy + 25, cx + 132, cy + 57)) settings = true;
        } else {
            if (inside(x, y, cx + 74, cy - 58, cx + 130, cy - 32)) SkyBuddyConfig.enabled = !SkyBuddyConfig.enabled;
            else if (inside(x, y, cx + 74, cy - 28, cx + 130, cy - 2)) SkyBuddyConfig.backpackShortcut = !SkyBuddyConfig.backpackShortcut;
            else if (inside(x, y, cx + 74, cy + 2, cx + 130, cy + 28)) SkyBuddyConfig.scale = SkyBuddyConfig.scale >= 140 ? 80 : SkyBuddyConfig.scale + 20;
            else if (inside(x, y, cx + 74, cy + 32, cx + 130, cy + 58)) SkyBuddyConfig.skin = SkyBuddyConfig.skin.equals("Cloud") ? "Star" : SkyBuddyConfig.skin.equals("Star") ? "Slime" : "Cloud";
            else if (inside(x, y, cx - 58, cy + 72, cx + 58, cy + 98)) settings = false;
            SkyBuddyConfig.save();
        }
        return true;
    }

    private static boolean inside(int x, int y, int x1, int y1, int x2, int y2) {
        return x >= x1 && x <= x2 && y >= y1 && y <= y2;
    }

    private void runShortcut(String command) {
        if (command.equals("storage") && !SkyBuddyConfig.backpackShortcut) {
            Minecraft.getInstance().player.displayClientMessage(Component.literal("Backpack shortcut is disabled in SkyBuddy settings."), false);
            return;
        }
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.connection.sendCommand(command);
        }
        onClose();
    }
}

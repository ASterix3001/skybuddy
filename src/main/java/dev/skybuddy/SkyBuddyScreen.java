package dev.skybuddy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class SkyBuddyScreen extends Screen {
    private boolean settings;

    public SkyBuddyScreen() { this(false); }

    public SkyBuddyScreen(boolean openSettings) {
        super(Component.literal("SkyBuddy"));
        this.settings = openSettings;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xB90A1222);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int cx = width / 2;
        int cy = height / 2;

        panel(g, cx - 220, cy - 132, cx + 220, cy + 132);
        g.centeredText(font, "SKYBUDDY", cx, cy - 116, 0xFFF4FAFF);
        g.centeredText(font, settings ? "DRAGON CONTROL DECK" : "YOUR LITTLE SKY COMPANION",
                cx, cy - 99, 0xFF8FDFFF);
        g.fill(cx - 190, cy - 88, cx + 190, cy - 87, 0x665AC8F4);

        if (!settings) {
            // Dragon preview panel.
            card(g, cx - 195, cy - 70, cx - 48, cy + 88, 0xFF172B43);
            g.centeredText(font, "🐉", cx - 121, cy - 35, SkyBuddyConfig.buddyColor);
            g.centeredText(font, "SKY DRAGON", cx - 121, cy + 22, 0xFFEAF7FF);
            g.centeredText(font, SkyBuddyConfig.enabled ? "FOLLOWING YOU" : "RESTING",
                    cx - 121, cy + 40, SkyBuddyConfig.enabled ? 0xFF79E6B0 : 0xFFFFB36B);

            int x1 = cx - 30, x2 = cx + 115;
            int y1 = cy - 66, y2 = cy - 15, y3 = cy + 36;
            menuButton(g, x1, y1, x1 + 135, y1 + 40, "▣  Backpack", 0xFF245A78);
            menuButton(g, x2, y1, x2 + 135, y1 + 40, "✦  Bazaar", 0xFF245A78);
            menuButton(g, x1, y2, x1 + 135, y2 + 40, "◉  Profile", 0xFF245A78);
            menuButton(g, x2, y2, x2 + 135, y2 + 40, "⚔  Skills", 0xFF245A78);
            menuButton(g, x1, y3, x1 + 135, y3 + 40, "⌖  Fast Travel", 0xFF245A78);
            menuButton(g, x2, y3, x2 + 135, y3 + 40, "⚙  Settings", 0xFF465878);
            g.centeredText(font, "Click a tile  •  ESC to close", cx + 72, cy + 94, 0xFF9FB5CA);
        } else {
            card(g, cx - 185, cy - 70, cx + 185, cy + 88, 0xFF172B43);
            settingRow(g, cx - 160, cy - 48, "Dragon companion", SkyBuddyConfig.enabled ? "ON" : "OFF",
                    SkyBuddyConfig.enabled ? 0xFF79E6B0 : 0xFFFFB36B);
            settingRow(g, cx - 160, cy - 10, "Backpack shortcut", SkyBuddyConfig.backpackShortcut ? "ON" : "OFF", 0xFF8FDFFF);
            settingRow(g, cx - 160, cy + 28, "Follow distance", SkyBuddyConfig.scale + "%", 0xFF8FDFFF);
            settingRow(g, cx - 160, cy + 66, "Dragon color", SkyBuddyConfig.skin, SkyBuddyConfig.buddyColor);
            menuButton(g, cx + 88, cy - 58, cx + 160, cy - 34, "Toggle", 0xFF245A78);
            menuButton(g, cx + 88, cy - 20, cx + 160, cy + 4, "Toggle", 0xFF245A78);
            menuButton(g, cx + 88, cy + 18, cx + 160, cy + 42, "- / +", 0xFF245A78);
            menuButton(g, cx + 88, cy + 56, cx + 160, cy + 80, "Change", 0xFF245A78);
        }
        menuButton(g, cx - 54, cy + 103, cx + 54, cy + 125, settings ? "Back" : "Close", 0xFF465878);
    }

    private void panel(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, 0xF2111E31);
        g.fill(x1, y1, x2, y1 + 3, 0xFF65D2F5);
        g.fill(x1, y2 - 2, x2, y2, 0xFF29435E);
        g.fill(x1, y1, x1 + 2, y2, 0xFF29435E);
        g.fill(x2 - 2, y1, x2, y2, 0xFF29435E);
    }

    private void card(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
        g.fill(x1, y1, x2, y1 + 1, 0xFF3B6684);
    }

    private void menuButton(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, String label, int color) {
        g.fill(x1, y1, x2, y2, 0xFF0C1726);
        g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, color);
        g.fill(x1 + 1, y1 + 1, x1 + 3, y2 - 1, 0xFF8FDFFF);
        g.centeredText(font, label, (x1 + x2) / 2, y1 + (y2 - y1 - 9) / 2, 0xFFFFFFFF);
    }

    private void settingRow(GuiGraphicsExtractor g, int x, int y, String name, String value, int valueColor) {
        g.text(font, name, x, y, 0xFFEAF3FC);
        g.text(font, value, x + 172, y, valueColor);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = (int) event.x(), y = (int) event.y();
        int cx = width / 2, cy = height / 2;

        if (!settings) {
            int x1 = cx - 30, x2 = cx + 115;
            int y1 = cy - 66, y2 = cy - 15, y3 = cy + 36;
            if (inside(x,y,x1,y1,x1+135,y1+40)) runShortcut("storage");
            else if (inside(x,y,x2,y1,x2+135,y1+40)) runShortcut("bz");
            else if (inside(x,y,x1,y2,x1+135,y2+40)) runShortcut("profile");
            else if (inside(x,y,x2,y2,x2+135,y2+40)) runShortcut("skills");
            else if (inside(x,y,x1,y3,x1+135,y3+40)) runShortcut("warp");
            else if (inside(x,y,x2,y3,x2+135,y3+40)) settings = true;
            else if (inside(x,y,cx-54,cy+103,cx+54,cy+125)) onClose();
        } else {
            if (inside(x,y,cx+88,cy-58,cx+160,cy-34)) SkyBuddyConfig.enabled = !SkyBuddyConfig.enabled;
            else if (inside(x,y,cx+88,cy-20,cx+160,cy+4)) SkyBuddyConfig.backpackShortcut = !SkyBuddyConfig.backpackShortcut;
            else if (inside(x,y,cx+88,cy+18,cx+160,cy+42)) SkyBuddyConfig.scale = SkyBuddyConfig.scale >= 140 ? 80 : SkyBuddyConfig.scale + 20;
            else if (inside(x,y,cx+88,cy+56,cx+160,cy+80)) {
                SkyBuddyConfig.skin = SkyBuddyConfig.skin.equals("Cloud") ? "Star" :
                        SkyBuddyConfig.skin.equals("Star") ? "Slime" : "Cloud";
                SkyBuddyConfig.buddyColor = switch (SkyBuddyConfig.skin) {
                    case "Star" -> 0xFFFFD66B;
                    case "Slime" -> 0xFF76E6A5;
                    default -> 0xFF75D7FF;
                };
            } else if (inside(x,y,cx-54,cy+103,cx+54,cy+125)) settings = false;
            SkyBuddyConfig.save();
        }
        return true;
    }

    private static boolean inside(int x, int y, int x1, int y1, int x2, int y2) {
        return x >= x1 && x <= x2 && y >= y1 && y <= y2;
    }

    private void runShortcut(String command) {
        if (command.equals("storage") && !SkyBuddyConfig.backpackShortcut) { onClose(); return; }
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.connection.sendCommand(command);
        onClose();
    }
}

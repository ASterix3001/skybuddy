package dev.skybuddy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class SkyBuddyClient implements ClientModInitializer {
    private static int animationTick;

    @Override
    public void onInitializeClient() {
        SkyBuddyConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(ClientCommands.literal("skybuddy")
                        .executes(context -> {
                            Minecraft.getInstance().execute(() ->
                                    Minecraft.getInstance().gui.setScreen(new SkyBuddyScreen()));
                            context.getSource().sendFeedback(Component.literal("§bOpening SkyBuddy..."));
                            return 1;
                        })
                        .then(ClientCommands.literal("on").executes(context -> {
                            SkyBuddyConfig.enabled = true;
                            SkyBuddyConfig.save();
                            context.getSource().sendFeedback(Component.literal("§aSkyBuddy enabled."));
                            return 1;
                        }))
                        .then(ClientCommands.literal("off").executes(context -> {
                            SkyBuddyConfig.enabled = false;
                            SkyBuddyConfig.save();
                            context.getSource().sendFeedback(Component.literal("§cSkyBuddy disabled."));
                            return 1;
                        }))
                        .then(ClientCommands.literal("toggle").executes(context -> {
                            SkyBuddyConfig.enabled = !SkyBuddyConfig.enabled;
                            SkyBuddyConfig.save();
                            context.getSource().sendFeedback(Component.literal(
                                    SkyBuddyConfig.enabled ? "§aSkyBuddy enabled." : "§cSkyBuddy disabled."
                            ));
                            return 1;
                        }))
                        .then(ClientCommands.literal("settings").executes(context -> {
                            Minecraft.getInstance().execute(() ->
                                    Minecraft.getInstance().gui.setScreen(new SkyBuddyScreen(true)));
                            return 1;
                        }))
                        .then(ClientCommands.literal("left").executes(context -> moveBuddy(-10, 0, context.getSource())))
                        .then(ClientCommands.literal("right").executes(context -> moveBuddy(10, 0, context.getSource())))
                        .then(ClientCommands.literal("up").executes(context -> moveBuddy(0, -10, context.getSource())))
                        .then(ClientCommands.literal("down").executes(context -> moveBuddy(0, 10, context.getSource())))
                        .then(ClientCommands.literal("resetposition").executes(context -> {
                            SkyBuddyConfig.offsetX = 0;
                            SkyBuddyConfig.offsetY = 0;
                            SkyBuddyConfig.save();
                            context.getSource().sendFeedback(Component.literal("§aSkyBuddy position reset."));
                            return 1;
                        }))
                )
        );

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("skybuddy", "companion"),
                (graphics, deltaTracker) -> renderBuddy(graphics));
    }

    private static int moveBuddy(int dx, int dy, net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        SkyBuddyConfig.offsetX = Math.max(-300, Math.min(300, SkyBuddyConfig.offsetX + dx));
        SkyBuddyConfig.offsetY = Math.max(-200, Math.min(200, SkyBuddyConfig.offsetY + dy));
        SkyBuddyConfig.save();
        source.sendFeedback(Component.literal("§bSkyBuddy position updated."));
        return 1;
    }

    private static void renderBuddy(GuiGraphicsExtractor g) {
        if (!SkyBuddyConfig.enabled || Minecraft.getInstance().player == null) return;
        animationTick++;
        int scale = SkyBuddyConfig.scale;
        int size = 28 * scale / 100;
        int x = g.guiWidth() - size - 18 + SkyBuddyConfig.offsetX;
        int y = g.guiHeight() - size - 58 + SkyBuddyConfig.offsetY + (int)(Math.sin(animationTick * 0.08) * 2);
        int color = SkyBuddyConfig.buddyColor;
        int shade = (color & 0xFFFEFEFE) >>> 1;
        g.fill(x + size / 4, y, x + size * 3 / 4, y + size / 5, 0xFFEDF8FF);
        g.fill(x + size / 6, y + size / 6, x + size * 5 / 6, y + size * 4 / 5, color);
        g.fill(x + size / 6, y + size * 4 / 5, x + size / 3, y + size, shade);
        g.fill(x + size * 2 / 3, y + size * 4 / 5, x + size * 5 / 6, y + size, shade);
        g.fill(x + size / 3, y + size / 3, x + size * 2 / 5, y + size * 9 / 20, 0xFF142033);
        g.fill(x + size * 3 / 5, y + size / 3, x + size * 2 / 3, y + size * 9 / 20, 0xFF142033);
        g.text(Minecraft.getInstance().font, "SkyBuddy", x - 6, y + size + 2, 0xFFEAF7FF);
    }
}

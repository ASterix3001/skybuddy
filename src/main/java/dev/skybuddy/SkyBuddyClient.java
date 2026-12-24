package dev.skybuddy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.network.chat.Component;

public final class SkyBuddyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SkyBuddyConfig.load();
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof InventoryScreen) {
                ScreenEvents.afterExtract(screen).register(SkyBuddyInventoryWidget::render);
                ScreenMouseEvents.allowMouseClick(screen).register(SkyBuddyInventoryWidget::click);
            }
        });
        // Hide the crude placeholder model until a proper textured elf model replaces it.

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(ClientCommands.literal("skybuddysettings")
                        .executes(context -> {
                            Minecraft.getInstance().execute(() ->
                                    Minecraft.getInstance().gui.setScreen(new SkyBuddyScreen(true)));
                            context.getSource().sendFeedback(Component.literal("§bOpening SkyBuddy settings..."));
                            return 1;
                        })));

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
    }

    private static int moveBuddy(int dx, int dy, net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        SkyBuddyConfig.offsetX = Math.max(-300, Math.min(300, SkyBuddyConfig.offsetX + dx));
        SkyBuddyConfig.offsetY = Math.max(-200, Math.min(200, SkyBuddyConfig.offsetY + dy));
        SkyBuddyConfig.save();
        source.sendFeedback(Component.literal("§bSkyBuddy position updated."));
        return 1;
    }
}

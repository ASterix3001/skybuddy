package dev.skybuddy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

/**
 * SkyBuddy client entry point.
 * Commands are executed locally; no server packets or gameplay automation are used.
 */
public final class SkyBuddyClient implements ClientModInitializer {
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(ClientCommands.literal("skybuddy")
                        .executes(context -> {
                            enabled = true;
                            context.getSource().sendFeedback(Component.literal(
                                    "§bSkyBuddy §7is enabled. The companion menu is coming soon."
                            ));
                            return 1;
                        })
                        .then(ClientCommands.literal("on").executes(context -> {
                            enabled = true;
                            context.getSource().sendFeedback(Component.literal("§aSkyBuddy enabled."));
                            return 1;
                        }))
                        .then(ClientCommands.literal("off").executes(context -> {
                            enabled = false;
                            context.getSource().sendFeedback(Component.literal("§cSkyBuddy disabled."));
                            return 1;
                        }))
                        .then(ClientCommands.literal("toggle").executes(context -> {
                            enabled = !enabled;
                            context.getSource().sendFeedback(Component.literal(
                                    enabled ? "§aSkyBuddy enabled." : "§cSkyBuddy disabled."
                            ));
                            return 1;
                        }))
                )
        );
    }

    public static boolean isEnabled() {
        return enabled;
    }
}

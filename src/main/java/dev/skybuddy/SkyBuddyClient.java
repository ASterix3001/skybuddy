package dev.skybuddy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class SkyBuddyClient implements ClientModInitializer {
    private static Mob follower;
    private static ClientLevel followerLevel;
    private static String followerSkin = "";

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

        ClientTickEvents.END_CLIENT_TICK.register(SkyBuddyClient::tickFollower);
    }

    private static int moveBuddy(int dx, int dy, net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source) {
        SkyBuddyConfig.offsetX = Math.max(-300, Math.min(300, SkyBuddyConfig.offsetX + dx));
        SkyBuddyConfig.offsetY = Math.max(-200, Math.min(200, SkyBuddyConfig.offsetY + dy));
        SkyBuddyConfig.save();
        source.sendFeedback(Component.literal("§bSkyBuddy follower position updated."));
        return 1;
    }

    private static void tickFollower(Minecraft client) {
        // Never insert a locally-created entity into a remote multiplayer ClientLevel.
        // This avoids entity-ID collisions and compatibility problems with server packets
        // and other client mods. The quick menu and commands remain available online.
        if (client.getCurrentServer() != null) {
            removeFollower();
            return;
        }

        if (!SkyBuddyConfig.enabled || client.player == null || client.level == null) {
            removeFollower();
            return;
        }

        if (follower == null || followerLevel != client.level || !followerSkin.equals(SkyBuddyConfig.skin)) {
            removeFollower();
            EntityType<?> type = switch (SkyBuddyConfig.skin) {
                case "Star" -> EntityTypes.VEX;
                case "Slime" -> EntityTypes.SLIME;
                default -> EntityTypes.ALLAY;
            };
            Mob created = (Mob) type.create(client.level, EntitySpawnReason.TRIGGERED);
            if (created == null) return;
            follower = created;
            followerLevel = client.level;
            followerSkin = SkyBuddyConfig.skin;
            follower.setNoAi(true);
            follower.setPersistenceRequired();
            follower.setInvulnerable(true);
            follower.setNoGravity(true);
            follower.setSilent(true);
            follower.setCustomName(Component.literal("SkyBuddy"));
            follower.setCustomNameVisible(false);
            follower.setDeltaMovement(Vec3.ZERO);
            followerLevel.addEntity(follower);
        }

        float yaw = client.player.getYRot() * ((float) Math.PI / 180.0F);
        double spacing = SkyBuddyConfig.scale / 100.0;
        double behindX = -Math.sin(yaw) * 1.25 * spacing;
        double behindZ = Math.cos(yaw) * 1.25 * spacing;
        double sideX = Math.cos(yaw) * (0.65 + SkyBuddyConfig.offsetX * 0.01);
        double sideZ = Math.sin(yaw) * (0.65 + SkyBuddyConfig.offsetX * 0.01);
        double bob = Math.sin(client.player.tickCount * 0.12) * 0.12;
        follower.setPos(
                client.player.getX() + behindX + sideX,
                client.player.getY() + 0.35 + bob + SkyBuddyConfig.offsetY * 0.01,
                client.player.getZ() + behindZ + sideZ
        );
        follower.setYRot(client.player.getYRot());
        follower.setXRot(0.0F);
        follower.setDeltaMovement(Vec3.ZERO);
    }

    private static void removeFollower() {
        if (follower != null) {
            follower.discard();
            follower = null;
            followerLevel = null;
            followerSkin = "";
        }
    }
}

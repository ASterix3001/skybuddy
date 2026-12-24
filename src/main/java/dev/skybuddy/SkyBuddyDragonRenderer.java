package dev.skybuddy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Draws SkyBuddy as client-only geometry. It never creates or adds an Entity
 * to ClientLevel, so it cannot collide with entity IDs sent by multiplayer servers.
 */
public final class SkyBuddyDragonRenderer {
    private SkyBuddyDragonRenderer() {}

    public static void register() {
        LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> {
            Minecraft client = Minecraft.getInstance();
            if (!SkyBuddyConfig.enabled || client.player == null || client.level == null) return;

            var player = client.player;
            Vec3 camera = client.gameRenderer.mainCamera().position();
            float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
            double distance = 1.35 * SkyBuddyConfig.scale / 100.0;
            double x = player.getX() - Math.sin(yaw) * distance + Math.cos(yaw) * 0.9;
            double z = player.getZ() + Math.cos(yaw) * distance + Math.sin(yaw) * 0.9;
            double bob = Math.sin(player.tickCount * 0.12) * 0.16;
            double y = player.getY() + 1.15 + bob;

            PoseStack stack = context.poseStack();
            stack.pushPose();
            stack.translate(x - camera.x, y - camera.y, z - camera.z);
            stack.mulPose(Axis.YP.rotation(-yaw));
            stack.scale(0.72F, 0.72F, 0.72F);

            float flap = (float) Math.sin(player.tickCount * 0.55) * 0.48F;
            context.submitNodeCollector().submitCustomGeometry(
                    stack, RenderTypes.debugQuads(),
                    (pose, out) -> drawDragon(pose, out, flap, SkyBuddyConfig.buddyColor)
            );
            stack.popPose();
        });
    }

    private static void drawDragon(PoseStack.Pose pose, VertexConsumer out, float flap, int accent) {
        int body = 0xFF4D9ED8;
        int belly = 0xFFFFD98A;
        int dark = 0xFF285078;
        int eye = 0xFFFFFFFF;

        // Rounded-looking blocky body, head, muzzle and tail.
        cube(pose, out, -0.25F, -0.16F, -0.34F, 0.25F, 0.16F, 0.30F, body);
        cube(pose, out, -0.19F, 0.02F, 0.20F, 0.19F, 0.34F, 0.53F, body);
        cube(pose, out, -0.13F, -0.06F, 0.48F, 0.13F, 0.08F, 0.66F, belly);
        cube(pose, out, -0.18F, -0.16F, -0.22F, 0.18F, -0.10F, 0.19F, belly);
        quad(pose, out, 0, 0.02F, -0.30F, -0.11F, 0.12F, -0.72F,
                0.11F, 0.12F, -0.72F, 0, 0.20F, -0.84F, accent);

        // Little ears / horns.
        quad(pose, out, -0.14F, 0.28F, 0.27F, -0.25F, 0.48F, 0.17F,
                -0.06F, 0.32F, 0.12F, -0.10F, 0.22F, 0.20F, belly);
        quad(pose, out, 0.14F, 0.28F, 0.27F, 0.25F, 0.48F, 0.17F,
                0.06F, 0.32F, 0.12F, 0.10F, 0.22F, 0.20F, belly);

        // Eyes on the front-facing sides of the head.
        cube(pose, out, -0.145F, 0.17F, 0.48F, -0.075F, 0.24F, 0.505F, dark);
        cube(pose, out, 0.075F, 0.17F, 0.48F, 0.145F, 0.24F, 0.505F, dark);
        cube(pose, out, -0.125F, 0.19F, 0.505F, -0.095F, 0.22F, 0.515F, eye);
        cube(pose, out, 0.095F, 0.19F, 0.505F, 0.125F, 0.22F, 0.515F, eye);

        // Broad flapping wings, built as colored quads.
        float leftTipY = 0.22F + flap * 0.40F;
        float rightTipY = 0.22F + flap * 0.40F;
        quad(pose, out, -0.20F, 0.10F, 0.02F, -0.78F, leftTipY, -0.12F,
                -0.88F, leftTipY - 0.10F, -0.48F, -0.26F, 0.02F, -0.30F, accent);
        quad(pose, out, 0.20F, 0.10F, 0.02F, 0.78F, rightTipY, -0.12F,
                0.88F, rightTipY - 0.10F, -0.48F, 0.26F, 0.02F, -0.30F, accent);
        quad(pose, out, -0.25F, 0.08F, -0.12F, -0.78F, leftTipY - 0.03F, -0.12F,
                -0.48F, -0.04F, -0.42F, -0.18F, -0.12F, -0.30F, belly);
        quad(pose, out, 0.25F, 0.08F, -0.12F, 0.78F, rightTipY - 0.03F, -0.12F,
                0.48F, -0.04F, -0.42F, 0.18F, -0.12F, -0.30F, belly);

        // Tiny feet.
        cube(pose, out, -0.18F, -0.28F, 0.04F, -0.08F, -0.17F, 0.17F, dark);
        cube(pose, out, 0.08F, -0.28F, 0.04F, 0.18F, -0.17F, 0.17F, dark);
    }

    private static void cube(PoseStack.Pose pose, VertexConsumer out,
                             float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        quad(pose, out, x1,y1,z1, x2,y1,z1, x2,y2,z1, x1,y2,z1, color);
        quad(pose, out, x2,y1,z2, x1,y1,z2, x1,y2,z2, x2,y2,z2, color);
        quad(pose, out, x1,y1,z2, x1,y1,z1, x1,y2,z1, x1,y2,z2, color);
        quad(pose, out, x2,y1,z1, x2,y1,z2, x2,y2,z2, x2,y2,z1, color);
        quad(pose, out, x1,y2,z1, x2,y2,z1, x2,y2,z2, x1,y2,z2, color);
        quad(pose, out, x1,y1,z2, x2,y1,z2, x2,y1,z1, x1,y1,z1, color);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, int color) {
        out.addVertex(pose, ax, ay, az).setColor(color);
        out.addVertex(pose, bx, by, bz).setColor(color);
        out.addVertex(pose, cx, cy, cz).setColor(color);
        out.addVertex(pose, dx, dy, dz).setColor(color);
    }
}

package dev.skybuddy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** Client-only cosmetic dragon. No fake entities are ever inserted into multiplayer worlds. */
public final class SkyBuddyDragonRenderer {
    private SkyBuddyDragonRenderer() {}

    public static void register() {
        LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> {
            Minecraft client = Minecraft.getInstance();
            if (!SkyBuddyConfig.enabled || client.player == null || client.level == null) return;

            var player = client.player;
            Vec3 camera = client.gameRenderer.mainCamera().position();
            float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
            double distance = 1.45 * SkyBuddyConfig.scale / 100.0;
            double x = player.getX() - Math.sin(yaw) * distance + Math.cos(yaw) * 0.88;
            double z = player.getZ() + Math.cos(yaw) * distance + Math.sin(yaw) * 0.88;
            double bob = Math.sin((player.tickCount + context.tickCounter().getGameTimeDeltaPartialTick(false)) * 0.10) * 0.10;
            double y = player.getY() + 1.18 + bob;

            PoseStack stack = context.poseStack();
            stack.pushPose();
            stack.translate(x - camera.x, y - camera.y, z - camera.z);
            stack.mulPose(Axis.YP.rotation(-yaw));
            stack.scale(0.78F, 0.78F, 0.78F);

            float time = player.tickCount;
            float flap = (float) Math.sin(time * 0.38F) * 0.30F;
            float tailWag = (float) Math.sin(time * 0.16F) * 0.08F;
            context.submitNodeCollector().submitCustomGeometry(
                    stack, RenderTypes.debugQuads(),
                    (pose, out) -> drawDragon(pose, out, flap, tailWag, SkyBuddyConfig.buddyColor)
            );
            stack.popPose();
        });
    }

    private static void drawDragon(PoseStack.Pose pose, VertexConsumer out, float flap, float tailWag, int accent) {
        int body = 0xFF55AEE2;
        int bodyLight = 0xFF83D3F4;
        int belly = 0xFFFFDFA0;
        int shadow = 0xFF28618D;
        int eye = 0xFF10263B;
        int shine = 0xFFFFFFFF;

        // Soft, rounded body and oversized friendly head.
        ellipsoid(pose, out, 0, -0.02F, -0.03F, 0.30F, 0.25F, 0.43F, body, 10, 6);
        ellipsoid(pose, out, 0, -0.13F, 0.04F, 0.235F, 0.105F, 0.32F, belly, 10, 5);
        ellipsoid(pose, out, 0, 0.15F, 0.36F, 0.285F, 0.255F, 0.29F, bodyLight, 10, 6);
        ellipsoid(pose, out, 0, 0.045F, 0.60F, 0.205F, 0.125F, 0.19F, body, 10, 5);

        // Rounded snout nostrils and big glossy eyes.
        ellipsoid(pose, out, -0.105F, 0.075F, 0.755F, 0.025F, 0.018F, 0.012F, shadow, 6, 4);
        ellipsoid(pose, out, 0.105F, 0.075F, 0.755F, 0.025F, 0.018F, 0.012F, shadow, 6, 4);
        ellipsoid(pose, out, -0.205F, 0.205F, 0.555F, 0.060F, 0.078F, 0.045F, eye, 8, 5);
        ellipsoid(pose, out, 0.205F, 0.205F, 0.555F, 0.060F, 0.078F, 0.045F, eye, 8, 5);
        ellipsoid(pose, out, -0.220F, 0.235F, 0.592F, 0.022F, 0.027F, 0.014F, shine, 6, 4);
        ellipsoid(pose, out, 0.190F, 0.235F, 0.592F, 0.022F, 0.027F, 0.014F, shine, 6, 4);

        // Small curved horns and cheek fins.
        ellipsoid(pose, out, -0.17F, 0.385F, 0.30F, 0.075F, 0.13F, 0.075F, accent, 8, 4);
        ellipsoid(pose, out, 0.17F, 0.385F, 0.30F, 0.075F, 0.13F, 0.075F, accent, 8, 4);
        ellipsoid(pose, out, -0.265F, 0.02F, 0.30F, 0.08F, 0.12F, 0.12F, accent, 8, 4);
        ellipsoid(pose, out, 0.265F, 0.02F, 0.30F, 0.08F, 0.12F, 0.12F, accent, 8, 4);

        // Curved tail, built from overlapping tapered rounded segments.
        ellipsoid(pose, out, 0, 0.00F, -0.47F, 0.17F, 0.15F, 0.28F, body, 8, 5);
        ellipsoid(pose, out, tailWag, 0.045F, -0.73F, 0.105F, 0.10F, 0.23F, bodyLight, 8, 5);
        ellipsoid(pose, out, tailWag * 1.8F, 0.10F, -0.94F, 0.045F, 0.055F, 0.18F, accent, 8, 4);
        ellipsoid(pose, out, tailWag * 1.8F, 0.10F, -1.10F, 0.09F, 0.08F, 0.10F, accent, 8, 4);

        // Wide, curved wing membranes. The tips rise and fall together like a gentle flap.
        float tipY = 0.16F + flap;
        quad(pose, out, -0.20F, 0.12F, -0.08F, -0.66F, tipY, -0.16F,
                -0.98F, tipY - 0.08F, -0.48F, -0.34F, -0.06F, -0.40F, accent);
        quad(pose, out, -0.34F, -0.06F, -0.40F, -0.98F, tipY - 0.08F, -0.48F,
                -0.70F, -0.20F + flap * 0.35F, -0.68F, -0.25F, -0.18F, -0.38F, bodyLight);
        quad(pose, out, 0.20F, 0.12F, -0.08F, 0.66F, tipY, -0.16F,
                0.98F, tipY - 0.08F, -0.48F, 0.34F, -0.06F, -0.40F, accent);
        quad(pose, out, 0.34F, -0.06F, -0.40F, 0.98F, tipY - 0.08F, -0.48F,
                0.70F, -0.20F + flap * 0.35F, -0.68F, 0.25F, -0.18F, -0.38F, bodyLight);

        // Tiny dangling feet.
        ellipsoid(pose, out, -0.17F, -0.245F, 0.12F, 0.085F, 0.075F, 0.11F, shadow, 8, 4);
        ellipsoid(pose, out, 0.17F, -0.245F, 0.12F, 0.085F, 0.075F, 0.11F, shadow, 8, 4);
    }

    /** Low-poly smooth ellipsoid, much softer than the old collection of cubes. */
    private static void ellipsoid(PoseStack.Pose pose, VertexConsumer out,
                                  float cx, float cy, float cz, float rx, float ry, float rz,
                                  int color, int segments, int rings) {
        for (int ring = 0; ring < rings; ring++) {
            double a0 = -Math.PI / 2.0 + Math.PI * ring / rings;
            double a1 = -Math.PI / 2.0 + Math.PI * (ring + 1) / rings;
            for (int i = 0; i < segments; i++) {
                double b0 = Math.PI * 2.0 * i / segments;
                double b1 = Math.PI * 2.0 * (i + 1) / segments;
                float ax = cx + rx * (float)(Math.cos(a0) * Math.cos(b0));
                float ay = cy + ry * (float)Math.sin(a0);
                float az = cz + rz * (float)(Math.cos(a0) * Math.sin(b0));
                float bx = cx + rx * (float)(Math.cos(a0) * Math.cos(b1));
                float by = ay;
                float bz = cz + rz * (float)(Math.cos(a0) * Math.sin(b1));
                float cx2 = cx + rx * (float)(Math.cos(a1) * Math.cos(b1));
                float cy2 = cy + ry * (float)Math.sin(a1);
                float cz2 = cz + rz * (float)(Math.cos(a1) * Math.sin(b1));
                float dx = cx + rx * (float)(Math.cos(a1) * Math.cos(b0));
                float dy = cy2;
                float dz = cz + rz * (float)(Math.cos(a1) * Math.sin(b0));
                quad(pose, out, ax,ay,az, bx,by,bz, cx2,cy2,cz2, dx,dy,dz, color);
            }
        }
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

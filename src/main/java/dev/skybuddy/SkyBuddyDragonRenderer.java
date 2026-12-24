package dev.skybuddy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** Client-only cosmetic elf companion. No fake entities are ever inserted into multiplayer worlds. */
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
            double y = player.getY() + 0.43;

            PoseStack stack = context.poseStack();
            stack.pushPose();
            stack.translate(x - camera.x, y - camera.y, z - camera.z);
            stack.mulPose(Axis.YP.rotation(-yaw));
            stack.scale(0.82F, 0.82F, 0.82F);

            float time = player.tickCount;
            float step = (float) Math.sin(time * 0.34F) * (player.getDeltaMovement().horizontalDistanceSqr() > 0.0025 ? 0.045F : 0.006F);
            context.submitNodeCollector().submitCustomGeometry(
                    stack, RenderTypes.debugFilledBox(),
                    (pose, out) -> drawElf(pose, out, step, SkyBuddyConfig.buddyColor)
            );
            stack.popPose();
        });
    }

    private static void drawElf(PoseStack.Pose pose, VertexConsumer out, float step, int accent) {
        int tunic = 0xFF55A66B;
        int tunicLight = 0xFF83C98A;
        int skin = 0xFFFFC99F;
        int skinShadow = 0xFFCF936F;
        int hair = 0xFF70452F;
        int boots = 0xFF68442F;
        int eye = 0xFF34251F;
        int shine = 0xFFFFFFFF;

        // A compact, upright silhouette: round belly, short legs, and a large friendly head.
        ellipsoid(pose, out, 0, 0.02F, 0.00F, 0.285F, 0.265F, 0.235F, tunic, 12, 7);
        ellipsoid(pose, out, 0, -0.035F, 0.205F, 0.19F, 0.16F, 0.075F, tunicLight, 10, 6);
        ellipsoid(pose, out, 0, 0.47F, 0.035F, 0.285F, 0.285F, 0.245F, skin, 12, 8);

        // Short pointed ears with rounded bases.
        ellipsoid(pose, out, -0.315F, 0.475F, 0.015F, 0.105F, 0.070F, 0.075F, skin, 10, 6);
        ellipsoid(pose, out, 0.315F, 0.475F, 0.015F, 0.105F, 0.070F, 0.075F, skin, 10, 6);
        triangle(pose, out, -0.36F, 0.49F, 0.025F, -0.54F, 0.58F, 0.00F, -0.34F, 0.43F, 0.035F, skin);
        triangle(pose, out, 0.36F, 0.49F, 0.025F, 0.54F, 0.58F, 0.00F, 0.34F, 0.43F, 0.035F, skin);
        triangle(pose, out, -0.37F, 0.49F, 0.045F, -0.49F, 0.55F, 0.025F, -0.35F, 0.455F, 0.05F, skinShadow);
        triangle(pose, out, 0.37F, 0.49F, 0.045F, 0.49F, 0.55F, 0.025F, 0.35F, 0.455F, 0.05F, skinShadow);

        // Fluffy hair framing the face and a little pointed green elf cap.
        ellipsoid(pose, out, 0, 0.69F, -0.025F, 0.285F, 0.12F, 0.235F, hair, 10, 5);
        ellipsoid(pose, out, -0.20F, 0.49F, -0.12F, 0.10F, 0.20F, 0.12F, hair, 8, 5);
        ellipsoid(pose, out, 0.20F, 0.49F, -0.12F, 0.10F, 0.20F, 0.12F, hair, 8, 5);
        ellipsoid(pose, out, 0, 0.735F, 0.005F, 0.245F, 0.095F, 0.205F, accent, 10, 5);
        ellipsoid(pose, out, 0, 0.84F, -0.025F, 0.13F, 0.15F, 0.12F, accent, 9, 5);
        ellipsoid(pose, out, 0, 0.955F, -0.055F, 0.045F, 0.09F, 0.045F, accent, 8, 4);

        // Big friendly eyes, tiny nose, and rosy cheeks.
        ellipsoid(pose, out, -0.105F, 0.50F, 0.269F, 0.047F, 0.061F, 0.025F, eye, 10, 6);
        ellipsoid(pose, out, 0.105F, 0.50F, 0.269F, 0.047F, 0.061F, 0.025F, eye, 10, 6);
        ellipsoid(pose, out, -0.117F, 0.523F, 0.279F, 0.014F, 0.018F, 0.009F, shine, 6, 4);
        ellipsoid(pose, out, 0.093F, 0.523F, 0.279F, 0.014F, 0.018F, 0.009F, shine, 6, 4);
        ellipsoid(pose, out, 0, 0.425F, 0.278F, 0.025F, 0.022F, 0.018F, skinShadow, 6, 4);
        ellipsoid(pose, out, -0.19F, 0.405F, 0.225F, 0.055F, 0.028F, 0.018F, 0xFFFFA6A6, 7, 4);
        ellipsoid(pose, out, 0.19F, 0.405F, 0.225F, 0.055F, 0.028F, 0.018F, 0xFFFFA6A6, 7, 4);

        // Short rounded arms and hands.
        ellipsoid(pose, out, -0.30F, 0.06F + step, 0.00F, 0.105F, 0.18F, 0.12F, tunic, 8, 5);
        ellipsoid(pose, out, 0.30F, 0.06F - step, 0.00F, 0.105F, 0.18F, 0.12F, tunic, 8, 5);
        ellipsoid(pose, out, -0.31F, -0.105F + step, 0.035F, 0.075F, 0.075F, 0.08F, skin, 8, 5);
        ellipsoid(pose, out, 0.31F, -0.105F - step, 0.035F, 0.075F, 0.075F, 0.08F, skin, 8, 5);

        // Two stubby legs and boots, always pointing down: the elf stands on the ground.
        ellipsoid(pose, out, -0.13F, -0.255F + step, 0.015F, 0.095F, 0.14F, 0.10F, tunic, 8, 5);
        ellipsoid(pose, out, 0.13F, -0.255F - step, 0.015F, 0.095F, 0.14F, 0.10F, tunic, 8, 5);
        ellipsoid(pose, out, -0.13F, -0.365F + step, 0.065F, 0.105F, 0.065F, 0.14F, boots, 8, 5);
        ellipsoid(pose, out, 0.13F, -0.365F - step, 0.065F, 0.105F, 0.065F, 0.14F, boots, 8, 5);
    }

    private static void triangle(PoseStack.Pose pose, VertexConsumer out,
                                 float ax, float ay, float az, float bx, float by, float bz,
                                 float cx, float cy, float cz, int color) {
        out.addVertex(pose, ax, ay, az).setColor(color);
        out.addVertex(pose, bx, by, bz).setColor(color);
        out.addVertex(pose, cx, cy, cz).setColor(color);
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

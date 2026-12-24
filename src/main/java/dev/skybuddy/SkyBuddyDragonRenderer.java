package dev.skybuddy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** Opaque, block-built robot cat companion. */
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

            float time = player.tickCount + context.tickCounter().getGameTimeDeltaPartialTick(false);
            float bob = (float) Math.sin(time * 0.085F) * 0.075F;
            float sway = (float) Math.sin(time * 0.055F) * 0.045F;
            double y = player.getY() + 0.85 + bob;

            PoseStack stack = context.poseStack();
            stack.pushPose();
            stack.translate(x - camera.x, y - camera.y, z - camera.z);
            stack.mulPose(Axis.YP.rotation(-yaw));
            stack.mulPose(Axis.ZP.rotation(sway));
            stack.scale(0.78F, 0.78F, 0.78F);
            context.submitNodeCollector().submitCustomGeometry(stack, RenderTypes.debugFilledBox(),
                    (pose, out) -> drawRobot(pose, out, SkyBuddyConfig.buddyColor, time));
            stack.popPose();
        });
    }

    private static void drawRobot(PoseStack.Pose p, VertexConsumer v, int accent, float time) {
        int shell = 0xFF91A9B8, light = 0xFFD4E0E7, dark = 0xFF405766;
        int glow = 0xFF42E8FF, pink = 0xFFFF9DBB, black = 0xFF172B39, white = 0xFFFFFFFF;
        boolean blink = time % 115.0F > 111.5F;
        int eye = blink ? dark : glow;

        // Pointed, stepped cat ears with solid pink inner pixels.
        cube(p,v,-0.34F,0.82F,-0.12F,-0.16F,1.08F,0.12F,dark);
        cube(p,v,-0.30F,0.88F,0.105F,-0.19F,1.00F,0.14F,pink);
        cube(p,v,0.16F,0.82F,-0.12F,0.34F,1.08F,0.12F,dark);
        cube(p,v,0.19F,0.88F,0.105F,0.30F,1.00F,0.14F,pink);

        // Square head and opaque faceplate.
        cube(p,v,-0.36F,0.36F,-0.22F,0.36F,0.88F,0.22F,shell);
        cube(p,v,-0.30F,0.43F,0.205F,0.30F,0.82F,0.25F,light);
        cube(p,v,-0.22F,0.61F,0.25F,-0.09F,blink?0.635F:0.72F,0.275F,eye);
        cube(p,v,0.09F,0.61F,0.25F,0.22F,blink?0.635F:0.72F,0.275F,eye);
        if (!blink) {
            cube(p,v,-0.19F,0.68F,0.276F,-0.15F,0.71F,0.284F,white);
            cube(p,v,0.12F,0.68F,0.276F,0.16F,0.71F,0.284F,white);
        }
        cube(p,v,-0.045F,0.53F,0.255F,0.045F,0.59F,0.285F,pink);
        cube(p,v,-0.018F,0.48F,0.26F,0.018F,0.52F,0.28F,black);

        // Pixel whiskers.
        cube(p,v,-0.48F,0.56F,0.245F,-0.28F,0.585F,0.27F,dark);
        cube(p,v,-0.47F,0.50F,0.245F,-0.29F,0.525F,0.27F,dark);
        cube(p,v,0.28F,0.56F,0.245F,0.48F,0.585F,0.27F,dark);
        cube(p,v,0.29F,0.50F,0.245F,0.47F,0.525F,0.27F,dark);

        // Chunky body, chest light, paws and feet.
        cube(p,v,-0.25F,-0.12F,-0.18F,0.25F,0.39F,0.18F,dark);
        cube(p,v,-0.21F,-0.07F,0.185F,0.21F,0.32F,0.215F,accent);
        cube(p,v,-0.075F,0.04F,0.218F,0.075F,0.20F,0.24F,glow);
        cube(p,v,-0.39F,-0.03F,-0.10F,-0.25F,0.25F,0.11F,shell);
        cube(p,v,0.25F,-0.03F,-0.10F,0.39F,0.25F,0.11F,shell);
        cube(p,v,-0.42F,-0.09F,0.02F,-0.23F,0.02F,0.17F,dark);
        cube(p,v,0.23F,-0.09F,0.02F,0.42F,0.02F,0.17F,dark);
        cube(p,v,-0.19F,-0.32F,-0.12F,-0.035F,-0.10F,0.12F,shell);
        cube(p,v,0.035F,-0.32F,-0.12F,0.19F,-0.10F,0.12F,shell);
        cube(p,v,-0.22F,-0.36F,-0.15F,-0.015F,-0.29F,0.16F,glow);
        cube(p,v,0.015F,-0.36F,-0.15F,0.22F,-0.29F,0.16F,glow);

        // Tail swishes independently from the body.
        PoseStack tail = new PoseStack();
        tail.mulPose(Axis.YP.rotation((float)Math.sin(time * 0.12F) * 0.48F));
        PoseStack.Pose tp = tail.last();
        cube(tp,v,0.28F,0.02F,-0.28F,0.42F,0.15F,-0.17F,dark);
        cube(tp,v,0.37F,0.13F,-0.36F,0.49F,0.29F,-0.24F,shell);
        cube(tp,v,0.42F,0.27F,-0.37F,0.55F,0.40F,-0.25F,glow);
    }

    private static void cube(PoseStack.Pose p, VertexConsumer v, float x0,float y0,float z0,float x1,float y1,float z1,int c) {
        face(p,v,x0,y0,z1,x1,y0,z1,x1,y1,z1,x0,y1,z1,c);
        face(p,v,x1,y0,z0,x0,y0,z0,x0,y1,z0,x1,y1,z0,c);
        face(p,v,x0,y0,z0,x0,y0,z1,x0,y1,z1,x0,y1,z0,c);
        face(p,v,x1,y0,z1,x1,y0,z0,x1,y1,z0,x1,y1,z1,c);
        face(p,v,x0,y1,z1,x1,y1,z1,x1,y1,z0,x0,y1,z0,c);
        face(p,v,x0,y0,z0,x1,y0,z0,x1,y0,z1,x0,y0,z1,c);
    }

    private static void face(PoseStack.Pose p,VertexConsumer v,float ax,float ay,float az,float bx,float by,float bz,float cx,float cy,float cz,float dx,float dy,float dz,int color) {
        v.addVertex(p,ax,ay,az).setColor(color);
        v.addVertex(p,bx,by,bz).setColor(color);
        v.addVertex(p,cx,cy,cz).setColor(color);
        v.addVertex(p,dx,dy,dz).setColor(color);
    }
}
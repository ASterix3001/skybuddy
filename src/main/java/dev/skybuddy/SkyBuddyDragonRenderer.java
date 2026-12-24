package dev.skybuddy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;

/** Client-only floating pixel robot companion. Never inserts an entity into multiplayer worlds. */
public final class SkyBuddyDragonRenderer {
    private SkyBuddyDragonRenderer() {}
    public static void register() {
        LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> {
            Minecraft client=Minecraft.getInstance();
            if(!SkyBuddyConfig.enabled||client.player==null||client.level==null)return;
            var player=client.player;
            Vec3 camera=client.gameRenderer.mainCamera().position();
            float yaw=player.getYRot()*((float)Math.PI/180.0F);
            double distance=1.45*SkyBuddyConfig.scale/100.0;
            double x=player.getX()-Math.sin(yaw)*distance+Math.cos(yaw)*0.88;
            double z=player.getZ()+Math.cos(yaw)*distance+Math.sin(yaw)*0.88;
            float time=player.tickCount+client.getTimer().getGameTimeDeltaPartialTick(false);
            double y=player.getY()+0.85+Math.sin(time*0.09F)*0.075;
            PoseStack stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-camera.x,y-camera.y,z-camera.z);
            stack.mulPose(Axis.YP.rotation(-yaw));
            stack.scale(0.78F,0.78F,0.78F);
            context.submitNodeCollector().submitCustomGeometry(stack,RenderTypes.debugFilledBox(),
                    (pose,out)->drawRobot(pose,out,SkyBuddyConfig.buddyColor));
            stack.popPose();
        });
    }

    private static void drawRobot(PoseStack.Pose p,VertexConsumer v,int accent){
        int metal=0xFF8299A8,light=0xFFB9CBD5,dark=0xFF405766,black=0xFF172B39,glow=0xFF42E8FF;
        // Oversized square head and compact, chunky body; front is +Z.
        cube(p,v,-0.29F,0.36F,-0.22F,0.29F,0.90F,0.22F,metal);
        cube(p,v,-0.24F,0.42F,0.205F,0.24F,0.84F,0.245F,light);
        cube(p,v,-0.17F,0.60F,0.249F,-0.055F,0.70F,0.27F,glow);
        cube(p,v,0.055F,0.60F,0.249F,0.17F,0.70F,0.27F,glow);
        cube(p,v,-0.08F,0.48F,0.25F,0.08F,0.515F,0.27F,dark);
        cube(p,v,-0.36F,0.57F,-0.08F,-0.29F,0.73F,0.08F,dark);
        cube(p,v,0.29F,0.57F,-0.08F,0.36F,0.73F,0.08F,dark);
        cube(p,v,-0.21F,-0.10F,-0.17F,0.21F,0.34F,0.17F,dark);
        cube(p,v,-0.18F,-0.06F,0.175F,0.18F,0.28F,0.205F,accent);
        cube(p,v,-0.075F,0.04F,0.207F,0.075F,0.18F,0.225F,glow);
        cube(p,v,-0.39F,-0.04F,-0.08F,-0.22F,0.24F,0.09F,metal);
        cube(p,v,0.22F,-0.04F,-0.08F,0.39F,0.24F,0.09F,metal);
        cube(p,v,-0.18F,-0.31F,-0.12F,-0.035F,-0.09F,0.12F,metal);
        cube(p,v,0.035F,-0.31F,-0.12F,0.18F,-0.09F,0.12F,metal);
        cube(p,v,-0.21F,-0.34F,-0.13F,-0.02F,-0.29F,0.15F,glow);
        cube(p,v,0.02F,-0.34F,-0.13F,0.21F,-0.29F,0.15F,glow);
        // Small antenna.
        cube(p,v,-0.035F,0.90F,-0.035F,0.035F,1.00F,0.035F,dark);
        cube(p,v,-0.075F,1.00F,-0.075F,0.075F,1.075F,0.075F,glow);
    }

    private static void cube(PoseStack.Pose p,VertexConsumer v,float x0,float y0,float z0,float x1,float y1,float z1,int c){
        face(p,v,x0,y0,z1,x1,y0,z1,x1,y1,z1,x0,y1,z1,c);
        face(p,v,x1,y0,z0,x0,y0,z0,x0,y1,z0,x1,y1,z0,c);
        face(p,v,x0,y0,z0,x0,y0,z1,x0,y1,z1,x0,y1,z0,c);
        face(p,v,x1,y0,z1,x1,y0,z0,x1,y1,z0,x1,y1,z1,c);
        face(p,v,x0,y1,z1,x1,y1,z1,x1,y1,z0,x0,y1,z0,c);
        face(p,v,x0,y0,z0,x1,y0,z0,x1,y0,z1,x0,y0,z1,c);
    }
    private static void face(PoseStack.Pose p,VertexConsumer v,float ax,float ay,float az,float bx,float by,float bz,float cx,float cy,float cz,float dx,float dy,float dz,int color){
        v.addVertex(p,ax,ay,az).setColor(color);v.addVertex(p,bx,by,bz).setColor(color);
        v.addVertex(p,cx,cy,cz).setColor(color);v.addVertex(p,dx,dy,dz).setColor(color);
    }
}

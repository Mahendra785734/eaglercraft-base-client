package com.isacofff.clientbase.modules.features;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
import net.lax1dude.eaglercraft.opengl.WorldRenderer;

/** Eaglercraft-compatible rendering helpers used by the Havook render-module ports. */
final class HavookRenderUtil {
    private HavookRenderUtil() {}

    static void drawEntities(List<? extends Entity> entities, float partialTicks, boolean tracers, int kind) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.player == null || entities == null || entities.isEmpty()) return;
        double rx = mc.getRenderManager().viewerPosX;
        double ry = mc.getRenderManager().viewerPosY;
        double rz = mc.getRenderManager().viewerPosZ;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        try {
            for (Entity entity : entities) {
                if (entity == null || entity.isDead) continue;
                double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - rx;
                double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - ry;
                double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - rz;
                float red = kind == 1 ? 0.0F : kind == 2 ? 0.5F : 0.0F;
                float green = kind == 1 ? 0.85F : kind == 2 ? 0.5F : 1.0F;
                float blue = kind == 1 ? 0.8F : kind == 2 ? 1.0F : 0.0F;
                AxisAlignedBB bb = entity.getEntityBoundingBox().offset(
                        x - entity.posX, y - entity.posY, z - entity.posZ);
                drawOutline(bb, red, green, blue, 0.9F);
                if (tracers) {
                    drawLine(mc.player.posX + mc.player.getLookVec().xCoord * 0.2D - rx,
                            mc.player.posY + mc.player.getEyeHeight() + mc.player.getLookVec().yCoord * 0.2D - ry,
                            mc.player.posZ + mc.player.getLookVec().zCoord * 0.2D - rz,
                            x, y + entity.height * 0.5D, z, red, green, blue, 0.85F);
                }
            }
        } finally {
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
    }

    static void drawTile(AxisAlignedBB bb, double rx, double ry, double rz, float red, float green, float blue) {
        AxisAlignedBB q = bb.offset(-rx, -ry, -rz);
        drawOutline(q, red, green, blue, 0.9F);
    }

    private static void drawOutline(AxisAlignedBB q, float r, float g, float b, float a) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getBuffer();
        w.begin(1, DefaultVertexFormats.POSITION_COLOR);
        edge(w,q.minX,q.minY,q.minZ,q.maxX,q.minY,q.minZ,r,g,b,a);
        edge(w,q.maxX,q.minY,q.minZ,q.maxX,q.minY,q.maxZ,r,g,b,a);
        edge(w,q.maxX,q.minY,q.maxZ,q.minX,q.minY,q.maxZ,r,g,b,a);
        edge(w,q.minX,q.minY,q.maxZ,q.minX,q.minY,q.minZ,r,g,b,a);
        edge(w,q.minX,q.maxY,q.minZ,q.maxX,q.maxY,q.minZ,r,g,b,a);
        edge(w,q.maxX,q.maxY,q.minZ,q.maxX,q.maxY,q.maxZ,r,g,b,a);
        edge(w,q.maxX,q.maxY,q.maxZ,q.minX,q.maxY,q.maxZ,r,g,b,a);
        edge(w,q.minX,q.maxY,q.maxZ,q.minX,q.maxY,q.minZ,r,g,b,a);
        edge(w,q.minX,q.minY,q.minZ,q.minX,q.maxY,q.minZ,r,g,b,a);
        edge(w,q.maxX,q.minY,q.minZ,q.maxX,q.maxY,q.minZ,r,g,b,a);
        edge(w,q.maxX,q.minY,q.maxZ,q.maxX,q.maxY,q.maxZ,r,g,b,a);
        edge(w,q.minX,q.minY,q.maxZ,q.minX,q.maxY,q.maxZ,r,g,b,a);
        t.draw();
    }

    private static void drawLine(double x1,double y1,double z1,double x2,double y2,double z2,float r,float g,float b,float a) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getBuffer();
        w.begin(1, DefaultVertexFormats.POSITION_COLOR);
        edge(w,x1,y1,z1,x2,y2,z2,r,g,b,a);
        t.draw();
    }

    private static void edge(WorldRenderer w,double x1,double y1,double z1,double x2,double y2,double z2,float r,float g,float b,float a) {
        w.pos(x1,y1,z1).color(r,g,b,a).endVertex();
        w.pos(x2,y2,z2).color(r,g,b,a).endVertex();
    }
    static void drawTracer(Entity target,float partialTicks,boolean toHead,int rgb){
        Minecraft mc=Minecraft.getMinecraft();if(mc==null||mc.player==null||mc.getRenderViewEntity()==null||target==null)return;
        double rx=mc.getRenderManager().viewerPosX,ry=mc.getRenderManager().viewerPosY,rz=mc.getRenderManager().viewerPosZ;
        net.minecraft.util.math.Vec3d eyes=mc.getRenderViewEntity().getPositionEyes(partialTicks);
        double tx=target.lastTickPosX+(target.posX-target.lastTickPosX)*partialTicks,ty=target.lastTickPosY+(target.posY-target.lastTickPosY)*partialTicks,tz=target.lastTickPosZ+(target.posZ-target.lastTickPosZ)*partialTicks;if(toHead)ty+=target.height;
        float r=((rgb>>16)&255)/255F,g=((rgb>>8)&255)/255F,b=(rgb&255)/255F;
        GlStateManager.pushMatrix();GlStateManager.enableBlend();GlStateManager.tryBlendFuncSeparate(770,771,1,0);GlStateManager.disableTexture2D();GlStateManager.disableLighting();GlStateManager.disableDepth();GlStateManager.depthMask(false);
        try{Tessellator t=Tessellator.getInstance();WorldRenderer w=t.getBuffer();w.begin(1,DefaultVertexFormats.POSITION_COLOR);w.pos(eyes.xCoord-rx,eyes.yCoord-ry,eyes.zCoord-rz).color(r,g,b,.95F).endVertex();w.pos(tx-rx,ty-ry,tz-rz).color(r,g,b,.95F).endVertex();t.draw();}
        finally{GlStateManager.depthMask(true);GlStateManager.enableDepth();GlStateManager.enableLighting();GlStateManager.enableTexture2D();GlStateManager.disableBlend();GlStateManager.color(1,1,1,1);GlStateManager.popMatrix();}
    }
}

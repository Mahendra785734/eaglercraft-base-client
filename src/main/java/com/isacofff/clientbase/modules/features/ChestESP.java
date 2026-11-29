package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
import net.lax1dude.eaglercraft.opengl.WorldRenderer;

public class ChestESP extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Setting.BooleanSetting tracers = new Setting.BooleanSetting("Tracers", true);
    private final Setting.BooleanSetting chests = new Setting.BooleanSetting("Chests", true);
    private final Setting.BooleanSetting enderChests = new Setting.BooleanSetting("EnderChests", true);
    private final Setting.BooleanSetting shulkers = new Setting.BooleanSetting("Shulkers", true);
    private final Setting.NumberSetting red = new Setting.NumberSetting("Red", 255, 0, 255, 1);
    private final Setting.NumberSetting green = new Setting.NumberSetting("Green", 170, 0, 255, 1);
    private final Setting.NumberSetting blue = new Setting.NumberSetting("Blue", 0, 0, 255, 1);
    private final Setting.NumberSetting alpha = new Setting.NumberSetting("Alpha", 100, 0, 255, 1);

    public ChestESP() {
        super("ChestESP", "Highlights loaded chests and shulker boxes", Category.Render);
        settings.add(tracers);
        settings.add(chests);
        settings.add(enderChests);
        settings.add(shulkers);
        settings.add(red);
        settings.add(green);
        settings.add(blue);
        settings.add(alpha);
    }

    public void onRender3D(float partialTicks) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;
        double rx = mc.getRenderManager().viewerPosX;
        double ry = mc.getRenderManager().viewerPosY;
        double rz = mc.getRenderManager().viewerPosZ;
        double px = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * partialTicks - rx;
        double py = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * partialTicks - ry + mc.player.getEyeHeight();
        double pz = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * partialTicks - rz;
        float r = red.getValue().floatValue() / 255.0F;
        float g = green.getValue().floatValue() / 255.0F;
        float b = blue.getValue().floatValue() / 255.0F;
        float a = alpha.getValue().floatValue() / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        try {
            for (TileEntity tile : mc.world.loadedTileEntityList) {
                if (tile == null || tile.isInvalid()) continue;
                boolean selected = (tile instanceof TileEntityChest && chests.getValue())
                        || (tile instanceof TileEntityEnderChest && enderChests.getValue())
                        || (tile instanceof TileEntityShulkerBox && shulkers.getValue());
                if (!selected) continue;
                BlockPos pos = tile.getPos();
                double x = pos.getX() - rx, y = pos.getY() - ry, z = pos.getZ() - rz;
                AxisAlignedBB box = new AxisAlignedBB(x + 0.0625D, y, z + 0.0625D,
                        x + 0.9375D, y + 0.9375D, z + 0.9375D);
                drawFill(box, r, g, b, a * 0.22F);
                drawOutline(box, r, g, b, Math.max(a, 0.35F));
                if (tracers.getValue()) drawLine(px, py, pz, x + 0.5D, y + 0.5D, z + 0.5D, r, g, b, Math.max(a, 0.65F));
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

    private void drawFill(AxisAlignedBB q, float r, float g, float b, float a) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getBuffer();
        w.begin(7, DefaultVertexFormats.POSITION_COLOR);
        face(w, q.minX,q.minY,q.minZ, q.maxX,q.minY,q.maxZ,r,g,b,a);
        face(w, q.minX,q.maxY,q.minZ, q.maxX,q.maxY,q.maxZ,r,g,b,a);
        faceX(w,q.minX,q.minY,q.minZ,q.maxY,q.maxZ,r,g,b,a);
        faceX(w,q.maxX,q.minY,q.minZ,q.maxY,q.maxZ,r,g,b,a);
        faceZ(w,q.minX,q.minY,q.minZ,q.maxX,q.maxY,r,g,b,a);
        faceZ(w,q.minX,q.minY,q.maxZ,q.maxX,q.maxY,r,g,b,a);
        t.draw();
    }

    private void face(WorldRenderer w,double x1,double y,double z1,double x2,double yy,double z2,float r,float g,float b,float a) {
        v(w,x1,y,z1,r,g,b,a); v(w,x2,y,z1,r,g,b,a); v(w,x2,y,z2,r,g,b,a); v(w,x1,y,z2,r,g,b,a);
    }
    private void faceX(WorldRenderer w,double x,double y1,double z1,double y2,double z2,float r,float g,float b,float a) {
        v(w,x,y1,z1,r,g,b,a); v(w,x,y2,z1,r,g,b,a); v(w,x,y2,z2,r,g,b,a); v(w,x,y1,z2,r,g,b,a);
    }
    private void faceZ(WorldRenderer w,double x1,double y1,double z,double x2,double y2,float r,float g,float b,float a) {
        v(w,x1,y1,z,r,g,b,a); v(w,x1,y2,z,r,g,b,a); v(w,x2,y2,z,r,g,b,a); v(w,x2,y1,z,r,g,b,a);
    }
    private void drawOutline(AxisAlignedBB q,float r,float g,float b,float a) {
        Tessellator t=Tessellator.getInstance(); WorldRenderer w=t.getBuffer();
        w.begin(1,DefaultVertexFormats.POSITION_COLOR);
        line(w,q.minX,q.minY,q.minZ,q.maxX,q.minY,q.minZ,r,g,b,a);
        line(w,q.maxX,q.minY,q.minZ,q.maxX,q.minY,q.maxZ,r,g,b,a);
        line(w,q.maxX,q.minY,q.maxZ,q.minX,q.minY,q.maxZ,r,g,b,a);
        line(w,q.minX,q.minY,q.maxZ,q.minX,q.minY,q.minZ,r,g,b,a);
        line(w,q.minX,q.maxY,q.minZ,q.maxX,q.maxY,q.minZ,r,g,b,a);
        line(w,q.maxX,q.maxY,q.minZ,q.maxX,q.maxY,q.maxZ,r,g,b,a);
        line(w,q.maxX,q.maxY,q.maxZ,q.minX,q.maxY,q.maxZ,r,g,b,a);
        line(w,q.minX,q.maxY,q.maxZ,q.minX,q.maxY,q.minZ,r,g,b,a);
        line(w,q.minX,q.minY,q.minZ,q.minX,q.maxY,q.minZ,r,g,b,a);
        line(w,q.maxX,q.minY,q.minZ,q.maxX,q.maxY,q.minZ,r,g,b,a);
        line(w,q.maxX,q.minY,q.maxZ,q.maxX,q.maxY,q.maxZ,r,g,b,a);
        line(w,q.minX,q.minY,q.maxZ,q.minX,q.maxY,q.maxZ,r,g,b,a);
        t.draw();
    }
    private void drawLine(double x1,double y1,double z1,double x2,double y2,double z2,float r,float g,float b,float a) {
        Tessellator t=Tessellator.getInstance(); WorldRenderer w=t.getBuffer();
        w.begin(1,DefaultVertexFormats.POSITION_COLOR); line(w,x1,y1,z1,x2,y2,z2,r,g,b,a); t.draw();
    }
    private void line(WorldRenderer w,double x1,double y1,double z1,double x2,double y2,double z2,float r,float g,float b,float a) {
        v(w,x1,y1,z1,r,g,b,a); v(w,x2,y2,z2,r,g,b,a);
    }
    private void v(WorldRenderer w,double x,double y,double z,float r,float g,float b,float a) {
        w.pos(x,y,z).color(r,g,b,a).endVertex();
    }
}
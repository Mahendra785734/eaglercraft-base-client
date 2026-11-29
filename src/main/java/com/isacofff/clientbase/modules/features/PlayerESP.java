package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import com.isacofff.clientbase.utils.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
import net.lax1dude.eaglercraft.opengl.WorldRenderer;

/** Player boxes and tracers rendered in the world pass. */
public class PlayerESP extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.BooleanSetting box = new Setting.BooleanSetting("Box", true);
    private final Setting.BooleanSetting tracers = new Setting.BooleanSetting("Tracers", true);
    private final Setting.BooleanSetting rainbow = new Setting.BooleanSetting("Rainbow", true);
    private final Setting.BooleanSetting ignoreInvisible = new Setting.BooleanSetting("Ignore Invisible", false);
    private final Setting.NumberSetting red = new Setting.NumberSetting("Red", 0, 0, 255, 1);
    private final Setting.NumberSetting green = new Setting.NumberSetting("Green", 255, 0, 255, 1);
    private final Setting.NumberSetting blue = new Setting.NumberSetting("Blue", 0, 0, 255, 1);
    private final Setting.NumberSetting alpha = new Setting.NumberSetting("Alpha", 255, 0, 255, 1);
    private final Setting.NumberSetting rainbowSpeed = new Setting.NumberSetting("Rainbow Speed", 4, 0.5, 10, 0.5);

    public PlayerESP() {
        super("PlayerESP", "Draws boxes and tracers around other players.", Category.Render);
        settings.add(box);
        settings.add(tracers);
        settings.add(rainbow);
        settings.add(ignoreInvisible);
        settings.add(red);
        settings.add(green);
        settings.add(blue);
        settings.add(alpha);
        settings.add(rainbowSpeed);
    }

    public void onRender3D(float partialTicks) {
        if (!isEnabled() || mc.world == null || mc.player == null || (!box.getValue() && !tracers.getValue())) {
            return;
        }

        int color = rainbow.getValue()
                ? ColorUtil.getRainbow(rainbowSpeed.getValue().floatValue(), 0.85F, 1.0F, 0L)
                : (((int) alpha.getValue().doubleValue() & 255) << 24)
                    | (((int) red.getValue().doubleValue() & 255) << 16)
                    | (((int) green.getValue().doubleValue() & 255) << 8)
                    | ((int) blue.getValue().doubleValue() & 255);
        float[] rgba = ColorUtil.getRGBA(color);

        double renderX = mc.getRenderManager().viewerPosX;
        double renderY = mc.getRenderManager().viewerPosY;
        double renderZ = mc.getRenderManager().viewerPosZ;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        try {
            for (EntityPlayer target : mc.world.playerEntities) {
                if (target == null || target == mc.player || target.isDead
                        || (ignoreInvisible.getValue() && target.isInvisible())) {
                    continue;
                }

                double x = target.lastTickPosX + (target.posX - target.lastTickPosX) * partialTicks - renderX;
                double y = target.lastTickPosY + (target.posY - target.lastTickPosY) * partialTicks - renderY;
                double z = target.lastTickPosZ + (target.posZ - target.lastTickPosZ) * partialTicks - renderZ;

                if (box.getValue()) {
                    AxisAlignedBB bounds = target.getEntityBoundingBox()
                            .offset(-target.posX, -target.posY, -target.posZ)
                            .offset(x, y, z);
                    drawBox(bounds, rgba);
                }

                if (tracers.getValue()) {
                    drawTracer(x, y + target.height * 0.5D, z, rgba);
                }
            }
        } finally {
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }

    private void drawBox(AxisAlignedBB bb, float[] c) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getBuffer();
        buffer.begin(1, DefaultVertexFormats.POSITION_COLOR);

        edge(buffer, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.minY, bb.minZ, c);
        edge(buffer, bb.maxX, bb.minY, bb.minZ, bb.maxX, bb.minY, bb.maxZ, c);
        edge(buffer, bb.maxX, bb.minY, bb.maxZ, bb.minX, bb.minY, bb.maxZ, c);
        edge(buffer, bb.minX, bb.minY, bb.maxZ, bb.minX, bb.minY, bb.minZ, c);

        edge(buffer, bb.minX, bb.maxY, bb.minZ, bb.maxX, bb.maxY, bb.minZ, c);
        edge(buffer, bb.maxX, bb.maxY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, c);
        edge(buffer, bb.maxX, bb.maxY, bb.maxZ, bb.minX, bb.maxY, bb.maxZ, c);
        edge(buffer, bb.minX, bb.maxY, bb.maxZ, bb.minX, bb.maxY, bb.minZ, c);

        edge(buffer, bb.minX, bb.minY, bb.minZ, bb.minX, bb.maxY, bb.minZ, c);
        edge(buffer, bb.maxX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.minZ, c);
        edge(buffer, bb.maxX, bb.minY, bb.maxZ, bb.maxX, bb.maxY, bb.maxZ, c);
        edge(buffer, bb.minX, bb.minY, bb.maxZ, bb.minX, bb.maxY, bb.maxZ, c);
        tessellator.draw();
    }

    private void drawTracer(double x, double y, double z, float[] c) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getBuffer();
        buffer.begin(1, DefaultVertexFormats.POSITION_COLOR);
        edge(buffer, 0.0D, 0.0D, 0.0D, x, y, z, c);
        tessellator.draw();
    }

    private void edge(WorldRenderer buffer, double x1, double y1, double z1,
            double x2, double y2, double z2, float[] c) {
        buffer.pos(x1, y1, z1).color(c[0], c[1], c[2], c[3]).endVertex();
        buffer.pos(x2, y2, z2).color(c[0], c[1], c[2], c[3]).endVertex();
    }
}

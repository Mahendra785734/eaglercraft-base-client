package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import com.isacofff.clientbase.utils.ColorUtil;
import net.minecraft.client.Minecraft;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
import net.lax1dude.eaglercraft.opengl.EaglercraftGPU;
import net.lax1dude.eaglercraft.opengl.WorldRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;

/**
 * Player ESP with configurable boxes, tracers, rainbow colors, and RGB colors.
 * Renders players currently tracked by the client world.
 */
public class PlayerESP extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.BooleanSetting boxSetting =
            new Setting.BooleanSetting("Box", true);
    private final Setting.BooleanSetting tracerSetting =
            new Setting.BooleanSetting("Tracers", true);
    private final Setting.BooleanSetting rainbowSetting =
            new Setting.BooleanSetting("Rainbow", true);
    private final Setting.NumberSetting lineWidthSetting =
            new Setting.NumberSetting("Line Width", 1.5D, 0.5D, 5.0D, 0.5D);
    private final Setting.NumberSetting redSetting =
            new Setting.NumberSetting("Red", 255.0D, 0.0D, 255.0D, 1.0D);
    private final Setting.NumberSetting greenSetting =
            new Setting.NumberSetting("Green", 50.0D, 0.0D, 255.0D, 1.0D);
    private final Setting.NumberSetting blueSetting =
            new Setting.NumberSetting("Blue", 50.0D, 0.0D, 255.0D, 1.0D);

    public PlayerESP() {
        super("PlayerESP", "Highlights players and draws tracers", Category.Render);
        settings.add(boxSetting);
        settings.add(tracerSetting);
        settings.add(rainbowSetting);
        settings.add(lineWidthSetting);
        settings.add(redSetting);
        settings.add(greenSetting);
        settings.add(blueSetting);
    }

    public void onRender3D(float partialTicks) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        double renderX = mc.getRenderManager().viewerPosX;
        double renderY = mc.getRenderManager().viewerPosY;
        double renderZ = mc.getRenderManager().viewerPosZ;

        double localX = mc.player.lastTickPosX
                + (mc.player.posX - mc.player.lastTickPosX) * partialTicks - renderX;
        double localY = mc.player.lastTickPosY
                + (mc.player.posY - mc.player.lastTickPosY) * partialTicks - renderY;
        double localZ = mc.player.lastTickPosZ
                + (mc.player.posZ - mc.player.lastTickPosZ) * partialTicks - renderZ;
        double eyeY = localY + mc.player.getEyeHeight();

        beginRender();
        try {
            for (EntityPlayer player : mc.world.playerEntities) {
                if (player == null || player == mc.player || player.isDead) continue;

                double x = player.lastTickPosX
                        + (player.posX - player.lastTickPosX) * partialTicks - renderX;
                double y = player.lastTickPosY
                        + (player.posY - player.lastTickPosY) * partialTicks - renderY;
                double z = player.lastTickPosZ
                        + (player.posZ - player.lastTickPosZ) * partialTicks - renderZ;

                float[] color = getRenderColor(player.getEntityId() * 150L);

                if (boxSetting.getValue()) {
                    AxisAlignedBB box = player.getEntityBoundingBox()
                            .offset(-player.posX, -player.posY, -player.posZ)
                            .offset(x, y, z);
                    drawOutlinedBoundingBox(box, color[0], color[1], color[2], 0.85F);
                }

                if (tracerSetting.getValue()) {
                    drawTracerLine(localX, eyeY, localZ,
                            x, y + player.height * 0.5D, z,
                            color[0], color[1], color[2], 0.85F);
                }
            }
        } finally {
            endRender();
        }
    }

    private float[] getRenderColor(long offset) {
        if (rainbowSetting.getValue()) {
            int rgb = ColorUtil.getRainbow(4.0F, 0.85F, 1.0F, offset);
            return new float[] {
                    ((rgb >> 16) & 255) / 255.0F,
                    ((rgb >> 8) & 255) / 255.0F,
                    (rgb & 255) / 255.0F
            };
        }

        return new float[] {
                redSetting.getValue().floatValue() / 255.0F,
                greenSetting.getValue().floatValue() / 255.0F,
                blueSetting.getValue().floatValue() / 255.0F
        };
    }

    private void beginRender() {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        EaglercraftGPU.glLineWidth((float) lineWidthSetting.getValue().doubleValue());
    }

    private void endRender() {
        EaglercraftGPU.glLineWidth(1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void drawOutlinedBoundingBox(AxisAlignedBB bb, float r, float g, float b, float a) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getBuffer();
        buffer.begin(1, DefaultVertexFormats.POSITION_COLOR);

        // Bottom face
        line(buffer, bb.minX, bb.minY, bb.minZ, bb.maxX, bb.minY, bb.minZ, r, g, b, a);
        line(buffer, bb.maxX, bb.minY, bb.minZ, bb.maxX, bb.minY, bb.maxZ, r, g, b, a);
        line(buffer, bb.maxX, bb.minY, bb.maxZ, bb.minX, bb.minY, bb.maxZ, r, g, b, a);
        line(buffer, bb.minX, bb.minY, bb.maxZ, bb.minX, bb.minY, bb.minZ, r, g, b, a);

        // Top face
        line(buffer, bb.minX, bb.maxY, bb.minZ, bb.maxX, bb.maxY, bb.minZ, r, g, b, a);
        line(buffer, bb.maxX, bb.maxY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, r, g, b, a);
        line(buffer, bb.maxX, bb.maxY, bb.maxZ, bb.minX, bb.maxY, bb.maxZ, r, g, b, a);
        line(buffer, bb.minX, bb.maxY, bb.maxZ, bb.minX, bb.maxY, bb.minZ, r, g, b, a);

        // Vertical edges
        line(buffer, bb.minX, bb.minY, bb.minZ, bb.minX, bb.maxY, bb.minZ, r, g, b, a);
        line(buffer, bb.maxX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.minZ, r, g, b, a);
        line(buffer, bb.maxX, bb.minY, bb.maxZ, bb.maxX, bb.maxY, bb.maxZ, r, g, b, a);
        line(buffer, bb.minX, bb.minY, bb.maxZ, bb.minX, bb.maxY, bb.maxZ, r, g, b, a);

        tessellator.draw();
    }

    private void drawTracerLine(double x1, double y1, double z1,
            double x2, double y2, double z2, float r, float g, float b, float a) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getBuffer();
        buffer.begin(1, DefaultVertexFormats.POSITION_COLOR);
        line(buffer, x1, y1, z1, x2, y2, z2, r, g, b, a);
        tessellator.draw();
    }

    private void line(WorldRenderer buffer, double x1, double y1, double z1,
            double x2, double y2, double z2, float r, float g, float b, float a) {
        buffer.pos(x1, y1, z1).color(r, g, b, a).endVertex();
        buffer.pos(x2, y2, z2).color(r, g, b, a).endVertex();
    }
}

package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;

/** Port of Havook ElytraBoostMod. */
public class ElytraBoost extends Module {
    public ElytraBoost() {
        super("ElytraBoost", Category.Movement);
        description = "Adds extra movement speed while flying with an elytra.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.currentScreen != null || !mc.player.isElytraFlying()) return;

        float yaw = mc.player.rotationYaw;
        float pitch = mc.player.rotationPitch;
        if (mc.gameSettings.keyBindForward.isKeyDown()) {
            mc.player.motionX -= Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)) * 0.05D;
            mc.player.motionZ += Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)) * 0.05D;
            mc.player.motionY += Math.sin(Math.toRadians(pitch)) * 0.05D;
        }
        if (mc.gameSettings.keyBindJump.isKeyDown()) mc.player.motionY += 0.05D;
        if (mc.gameSettings.keyBindSneak.isKeyDown()) mc.player.motionY -= 0.05D;
    }
}

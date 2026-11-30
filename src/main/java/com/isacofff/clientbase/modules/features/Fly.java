package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;

/** Port of Havook FlyMod to the Nesyx module API. */
public class Fly extends Module {
    public final Setting.NumberSetting speed =
            new Setting.NumberSetting("Speed", 1.0D, 0.1D, 5.0D, 0.1D);

    public Fly() {
        super("Fly", Category.Movement);
        description = "Allows you to fly using movement keys.";
        settings.add(speed);
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.currentScreen != null) return;

        float yaw = mc.player.rotationYaw;
        int dx = 0, dy = 0, dz = 0;
        if (mc.gameSettings.keyBindForward.isKeyDown()) dz--;
        if (mc.gameSettings.keyBindBack.isKeyDown()) dz++;
        if (mc.gameSettings.keyBindLeft.isKeyDown()) dx--;
        if (mc.gameSettings.keyBindRight.isKeyDown()) dx++;
        if (mc.gameSettings.keyBindJump.isKeyDown()) dy++;
        if (mc.gameSettings.keyBindSneak.isKeyDown()) dy--;

        double moveSpeed = speed.getValue().doubleValue() * 0.5D;
        mc.player.motionX = moveSpeed * dz * Math.sin(Math.toRadians(yaw));
        mc.player.motionZ = moveSpeed * dz * -Math.cos(Math.toRadians(yaw));
        mc.player.motionX += moveSpeed * dx * -Math.cos(Math.toRadians(yaw));
        mc.player.motionZ += moveSpeed * dx * -Math.sin(Math.toRadians(yaw));
        mc.player.motionY = moveSpeed * dy;
    }
}

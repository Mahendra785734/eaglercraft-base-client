package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;

/**
 * Eaglercraft 1.12.2 Mace practice assistant.
 *
 * Minecraft 1.12.2 has no native Mace item or Density/Wind Burst/Breach
 * attributes. This module therefore provides a fall-distance readiness
 * indicator and style selection only. It does not fabricate damage, attack
 * entities, spoof packets, or pretend that client-side settings add server
 * mechanics. A compatible server-side implementation is required for those.
 */
public final class AutoMace extends Module {

    private final Setting.NumberSetting minimumFallDistance =
            new Setting.NumberSetting("Minimum Fall Distance", 3.0D, 0.5D, 30.0D, 0.5D);
    private final Setting.ModeSetting style =
            new Setting.ModeSetting("Practice Style", "Density",
                    "Density", "Wind Burst", "Breach", "Attribute Swap");
    private final Setting.BooleanSetting shieldReminder =
            new Setting.BooleanSetting("Shield Reminder", false);
    private final Setting.NumberSetting rotationSmoothing =
            new Setting.NumberSetting("Rotation Smoothing", 5.0D, 1.0D, 20.0D, 1.0D);

    private float currentFallDistance;
    private boolean ready;

    public AutoMace() {
        super("AutoMace", "Mace fall-timing practice indicator (requires server support for real Mace mechanics).", Category.Combat);
        settings.add(minimumFallDistance);
        settings.add(style);
        settings.add(shieldReminder);
        settings.add(rotationSmoothing);
    }

    @Override
    public void onEnable() {
        currentFallDistance = 0.0F;
        ready = false;
    }

    @Override
    public void onDisable() {
        currentFallDistance = 0.0F;
        ready = false;
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.player == null || mc.world == null) {
            currentFallDistance = 0.0F;
            ready = false;
            return;
        }

        currentFallDistance = mc.player.fallDistance;
        ready = currentFallDistance >= minimumFallDistance.getValue().floatValue();
    }

    public boolean isReady() {
        return isEnabled() && ready;
    }

    public float getCurrentFallDistance() {
        return currentFallDistance;
    }

    public String getPracticeStyle() {
        return style.getValue();
    }

    public boolean isShieldReminderEnabled() {
        return shieldReminder.getValue();
    }

    public double getRotationSmoothing() {
        return rotationSmoothing.getValue();
    }
}

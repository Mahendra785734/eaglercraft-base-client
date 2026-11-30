package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGameOver;

/**
 * Automatically selects the normal respawn action after a configurable delay.
 * Hardcore worlds are intentionally left alone.
 */
public final class AutoRespawn extends Module {

    public final Setting.NumberSetting delaySeconds =
            new Setting.NumberSetting("Delay (Seconds)", 1.0D, 1.0D, 10.0D, 0.5D);

    private long deathScreenOpenedAt;

    public AutoRespawn() {
        super("AutoRespawn", Category.Misc);
        description = "Automatically respawns after the selected delay; does not act in hardcore worlds.";
        settings.add(delaySeconds);
    }

    @Override
    public void onEnable() {
        deathScreenOpenedAt = 0L;
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || !(mc.currentScreen instanceof GuiGameOver)) {
            deathScreenOpenedAt = 0L;
            return;
        }
        if (mc.world.getWorldInfo().isHardcoreModeEnabled()) return;

        long now = Minecraft.getSystemTime();
        if (deathScreenOpenedAt == 0L) {
            deathScreenOpenedAt = now;
            return;
        }

        long delayMillis = (long) (delaySeconds.getValue() * 1000.0D);
        if (now - deathScreenOpenedAt >= delayMillis) {
            mc.player.respawnPlayer();
            mc.displayGuiScreen(null);
            deathScreenOpenedAt = 0L;
        }
    }

    @Override
    public void onDisable() {
        deathScreenOpenedAt = 0L;
    }
}

package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;

/**
 * Reduces the local right-click placement delay while enabled.
 * The server still decides whether a placement is valid.
 */
public final class FastPlace extends Module {

    public FastPlace() {
        super("FastPlace", Category.Misc);
        description = "Removes the local right-click delay between block placements.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            mc.rightClickDelayTimer = 0;
        }
    }
}

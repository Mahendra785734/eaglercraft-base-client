package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;

/** Standalone port of Havook AutoSprintMod; existing Sprint module is left untouched. */
public class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("AutoSprint", Category.Movement);
        description = "Automatically sprints while moving forward.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.currentScreen != null) return;
        if (mc.player.isCollidedHorizontally || mc.player.isSneaking()) return;
        if (mc.player.moveForward > 0.0F) mc.player.setSprinting(true);
    }
}

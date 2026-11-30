package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

/** Port of Havook AutoSneakMod. */
public class AutoSneak extends Module {
    public AutoSneak() {
        super("AutoSneak", Category.Movement);
        description = "Makes you sneak automatically.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.currentScreen == null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(),
                mc.gameSettings.isKeyDown(mc.gameSettings.keyBindSneak));
    }
}

package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

/** Port of Havook SafeWalkMod using the Eaglercraft key-state API. */
public class SafeWalk extends Module {
    public SafeWalk() {
        super("SafeWalk", Category.Movement);
        description = "Automatically sneaks near block edges.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        boolean nearEdge = mc.player.onGround
                && !mc.gameSettings.keyBindJump.isPressed()
                && mc.world.getCollisionBoxes(mc.player,
                    mc.player.getEntityBoundingBox().offset(0.0D, -0.5D, 0.0D)
                        .expand(-0.001D, 0.0D, -0.001D)).isEmpty();

        if (nearEdge) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
        } else if (!mc.gameSettings.isKeyDown(mc.gameSettings.keyBindSneak)) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(),
                mc.gameSettings.isKeyDown(mc.gameSettings.keyBindSneak));
    }
}

package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;

/** Port of Havook ParkourMod. */
public class Parkour extends Module {
    public Parkour() {
        super("Parkour", Category.Movement);
        description = "Automatically jumps when reaching the edge of a block.";
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        if (mc.player.onGround && !mc.player.isSneaking()
                && !mc.gameSettings.keyBindJump.isPressed()
                && mc.world.getCollisionBoxes(mc.player,
                    mc.player.getEntityBoundingBox().offset(0.0D, -0.5D, 0.0D)
                        .expand(-0.001D, 0.0D, -0.001D)).isEmpty()) {
            mc.player.jump();
        }
    }
}

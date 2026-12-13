package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;

/**
 * Rotates the local player model and sends the matching rotation to the server.
 */
public class Spin extends Module {

    private float yaw;
    private final float spinSpeed = 25.0F;

    public Spin() {
        super("Spin", "Spins your player model around", Category.Player);
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null) {
            yaw = mc.player.rotationYaw;
        }
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.player.connection == null) return;

        yaw += spinSpeed;
        if (yaw >= 360.0F) {
            yaw -= 360.0F;
        } else if (yaw < 0.0F) {
            yaw += 360.0F;
        }

        mc.player.rotationYaw = yaw;
        mc.player.rotationYawHead = yaw;
        mc.player.renderYawOffset = yaw;

        mc.player.connection.sendPacket(
                new CPacketPlayer.Rotation(yaw, mc.player.rotationPitch, mc.player.onGround)
        );
    }
}

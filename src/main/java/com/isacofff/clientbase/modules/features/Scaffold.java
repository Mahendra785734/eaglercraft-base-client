package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;
import java.util.List;

/**
 * Nesyx Scaffold adapted to the client's 1.12.2 module lifecycle.
 * Keeps the supplied support-block search and placement flow, but deliberately
 * does not write to player.rotationYaw/rotationPitch so the camera stays put.
 */
public final class Scaffold extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.ModeSetting mode =
            new Setting.ModeSetting("Mode", "Fast", "Fast", "Godbridge", "Telly");
    private final Setting.BooleanSetting swing =
            new Setting.BooleanSetting("Swing", true);
    private final Setting.BooleanSetting silentSwitch =
            new Setting.BooleanSetting("Silent Switch", true);

    private final List<Block> blacklistedBlocks = Arrays.asList(
            Blocks.AIR, Blocks.WATER, Blocks.FLOWING_WATER, Blocks.LAVA, Blocks.FLOWING_LAVA,
            Blocks.CHEST, Blocks.ENDER_CHEST, Blocks.TRAPPED_CHEST, Blocks.ANVIL,
            Blocks.ENCHANTING_TABLE
    );

    private BlockData currentBlockData;

    public Scaffold() {
        super("Scaffold", "Places blocks beneath you without turning your camera.", Category.Movement);
        settings.add(mode);
        settings.add(swing);
        settings.add(silentSwitch);
    }

    @Override
    public void onEnable() {
        currentBlockData = null;
    }

    @Override
    public void onDisable() {
        currentBlockData = null;
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null
                || mc.playerController == null || mc.player.connection == null
                || mc.currentScreen != null) {
            return;
        }

        // Telly mode keeps the supplied sprint-jump behavior.
        if ("Telly".equals(mode.getValue())
                && mc.player.onGround
                && (mc.player.moveForward != 0.0F || mc.player.moveStrafing != 0.0F)) {
            mc.player.setSprinting(true);
            mc.player.jump();
        }

        BlockPos underPos = new BlockPos(mc.player.posX, mc.player.posY - 1.0D, mc.player.posZ);
        if (!mc.world.getBlockState(underPos).getMaterial().isReplaceable()) {
            currentBlockData = null;
            return;
        }

        currentBlockData = getBlockData(underPos);
        if (currentBlockData == null) {
            return;
        }

        int blockSlot = getBlockSlot();
        if (blockSlot == -1) {
            return;
        }

        placeBlock(currentBlockData, blockSlot);
    }

    private void placeBlock(BlockData data, int blockSlot) {
        int oldSlot = mc.player.inventory.currentItem;
        boolean switched = oldSlot != blockSlot;

        if (switched) {
            if (silentSwitch.getValue()) {
                mc.player.connection.sendPacket(new CPacketHeldItemChange(blockSlot));
            } else {
                mc.player.inventory.currentItem = blockSlot;
                mc.playerController.updateController();
            }
        }

        try {
            Vec3d hitVec = getHitVec(data);
            EnumActionResult result = mc.playerController.processRightClickBlock(
                    mc.player, mc.world, data.pos, data.face, hitVec, EnumHand.MAIN_HAND);

            if (result == EnumActionResult.SUCCESS) {
                if (swing.getValue()) {
                    mc.player.swingArm(EnumHand.MAIN_HAND);
                } else {
                    mc.player.connection.sendPacket(new CPacketAnimation(EnumHand.MAIN_HAND));
                }
            }
        } finally {
            if (switched) {
                if (silentSwitch.getValue()) {
                    mc.player.connection.sendPacket(new CPacketHeldItemChange(oldSlot));
                } else {
                    mc.player.inventory.currentItem = oldSlot;
                    mc.playerController.updateController();
                }
            }
        }
    }

    private BlockData getBlockData(BlockPos pos) {
        EnumFacing[] facings = {
                EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST,
                EnumFacing.WEST, EnumFacing.UP
        };

        for (EnumFacing face : facings) {
            BlockPos neighbor = pos.offset(face);
            if (!isBlacklisted(neighbor)) {
                return new BlockData(neighbor, face.getOpposite());
            }
        }

        for (EnumFacing face : facings) {
            BlockPos neighbor = pos.offset(face);
            for (EnumFacing subFace : facings) {
                BlockPos subNeighbor = neighbor.offset(subFace);
                if (!isBlacklisted(subNeighbor)) {
                    return new BlockData(subNeighbor, subFace.getOpposite());
                }
            }
        }
        return null;
    }

    private Vec3d getHitVec(BlockData data) {
        BlockPos pos = data.pos;
        EnumFacing face = data.face;
        return new Vec3d(
                pos.getX() + 0.5D + face.getFrontOffsetX() * 0.5D,
                pos.getY() + 0.5D + face.getFrontOffsetY() * 0.5D,
                pos.getZ() + 0.5D + face.getFrontOffsetZ() * 0.5D
        );
    }

    private int getBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(i);
            if (stack != null && stack.stackSize > 0 && stack.getItem() instanceof ItemBlock) {
                Block block = ((ItemBlock) stack.getItem()).getBlock();
                if (!blacklistedBlocks.contains(block)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private boolean isBlacklisted(BlockPos pos) {
        IBlockState state = mc.world.getBlockState(pos);
        return blacklistedBlocks.contains(state.getBlock())
                || state.getMaterial().isReplaceable();
    }

    private static final class BlockData {
        private final BlockPos pos;
        private final EnumFacing face;

        private BlockData(BlockPos pos, EnumFacing face) {
            this.pos = pos;
            this.face = face;
        }
    }
}
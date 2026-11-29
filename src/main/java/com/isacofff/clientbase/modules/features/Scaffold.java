package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;
import java.util.List;

/** Scaffold module adapted to this client's 1.12.2/Eaglercraft mappings. */
public class Scaffold extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.ModeSetting rotationMode =
            new Setting.ModeSetting("Rotations", "Basic", "Basic", "None");
    private final Setting.BooleanSetting swing =
            new Setting.BooleanSetting("Swing", true);
    private final Setting.BooleanSetting silentSwitch =
            new Setting.BooleanSetting("SilentSwitch", true);
    private final Setting.BooleanSetting tower =
            new Setting.BooleanSetting("Tower", true);
    private final Setting.NumberSetting delay =
            new Setting.NumberSetting("Delay", 0.0D, 0.0D, 10.0D, 1.0D);

    private final List<Block> invalidBlocks = Arrays.asList(
            Blocks.AIR, Blocks.WATER, Blocks.FLOWING_WATER, Blocks.LAVA, Blocks.FLOWING_LAVA,
            Blocks.ENCHANTING_TABLE, Blocks.CARPET, Blocks.GLASS_PANE, Blocks.STAINED_GLASS_PANE,
            Blocks.IRON_BARS, Blocks.SNOW_LAYER, Blocks.ICE, Blocks.PACKED_ICE, Blocks.COAL_ORE,
            Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE, Blocks.CHEST, Blocks.TRAPPED_CHEST,
            Blocks.TORCH, Blocks.ANVIL, Blocks.WEB, Blocks.BED, Blocks.TNT
    );

    private BlockData blockData;
    private int tickCounter;

    public Scaffold() {
        super("Scaffold", "Automatically places blocks beneath you.", Category.Movement);
        settings.add(rotationMode);
        settings.add(swing);
        settings.add(silentSwitch);
        settings.add(tower);
        settings.add(delay);
    }

    @Override
    public void onEnable() {
        tickCounter = 0;
    }

    @Override
    public void onDisable() {
        tickCounter = 0;
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null || mc.playerController == null) {
            return;
        }

        if (tickCounter < delay.getValue().intValue()) {
            tickCounter++;
            return;
        }

        BlockPos playerPos = new BlockPos(mc.player.posX, mc.player.posY - 1.0D, mc.player.posZ);
        if (!isValidAir(playerPos)) {
            return;
        }

        blockData = getBlockData(playerPos);
        if (blockData == null) {
            return;
        }

        int blockSlot = findBlockSlot();
        if (blockSlot < 0) {
            return;
        }

        int oldSlot = mc.player.inventory.currentItem;
        boolean changedLocalSlot = !silentSwitch.getValue() && oldSlot != blockSlot;

        if (silentSwitch.getValue()) {
            mc.player.connection.sendPacket(new CPacketHeldItemChange(blockSlot));
        } else if (changedLocalSlot) {
            mc.player.inventory.currentItem = blockSlot;
            mc.playerController.updateController();
        }

        try {
            Vec3d hitVec = getVec3d(blockData.pos, blockData.face);
            if ("Basic".equals(rotationMode.getValue())) {
                float[] rotations = getRotations(hitVec);
                mc.player.rotationYaw = rotations[0];
                mc.player.rotationPitch = rotations[1];
            }

            mc.playerController.processRightClickBlock(
                    mc.player, mc.world, blockData.pos, blockData.face, hitVec, EnumHand.MAIN_HAND);

            if (swing.getValue()) {
                mc.player.swingArm(EnumHand.MAIN_HAND);
            } else {
                mc.player.connection.sendPacket(new CPacketAnimation(EnumHand.MAIN_HAND));
            }

            if (tower.getValue() && mc.gameSettings.keyBindJump.isKeyDown() && !isMoving()) {
                mc.player.motionY = 0.42D;
            }

            tickCounter = 0;
        } finally {
            if (silentSwitch.getValue()) {
                mc.player.connection.sendPacket(new CPacketHeldItemChange(oldSlot));
            } else if (changedLocalSlot) {
                mc.player.inventory.currentItem = oldSlot;
                mc.playerController.updateController();
            }
        }
    }

    private int findBlockSlot() {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(slot);
            if (stack.func_190926_b() || !(stack.getItem() instanceof ItemBlock)) {
                continue;
            }

            Block block = ((ItemBlock) stack.getItem()).getBlock();
            if (!invalidBlocks.contains(block) && block.getDefaultState().isFullBlock()) {
                return slot;
            }
        }
        return -1;
    }

    private BlockData getBlockData(BlockPos pos) {
        EnumFacing[] faces = {
                EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST
        };

        for (EnumFacing face : faces) {
            BlockPos offset = pos.offset(face);
            if (!isValidAir(offset)) {
                return new BlockData(offset, face.getOpposite());
            }
        }

        for (EnumFacing face : faces) {
            BlockPos offset = pos.offset(face);
            if (isValidAir(offset)) {
                for (EnumFacing subFace : faces) {
                    BlockPos subOffset = offset.offset(subFace);
                    if (!isValidAir(subOffset)) {
                        return new BlockData(subOffset, subFace.getOpposite());
                    }
                }
            }
        }
        return null;
    }

    private boolean isValidAir(BlockPos pos) {
        Block block = mc.world.getBlockState(pos).getBlock();
        return block instanceof BlockAir || block instanceof BlockLiquid;
    }

    private Vec3d getVec3d(BlockPos pos, EnumFacing face) {
        double x = pos.getX() + 0.5D + face.getFrontOffsetX() * 0.5D;
        double y = pos.getY() + 0.5D + face.getFrontOffsetY() * 0.5D;
        double z = pos.getZ() + 0.5D + face.getFrontOffsetZ() * 0.5D;
        return new Vec3d(x, y, z);
    }

    private float[] getRotations(Vec3d vec) {
        double diffX = vec.xCoord - mc.player.posX;
        double diffY = vec.yCoord - (mc.player.posY + mc.player.getEyeHeight());
        double diffZ = vec.zCoord - mc.player.posZ;
        double dist = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(diffY, dist) * 180.0D / Math.PI);
        return new float[] { yaw, pitch };
    }

    private boolean isMoving() {
        return mc.player.moveForward != 0.0F || mc.player.moveStrafing != 0.0F;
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

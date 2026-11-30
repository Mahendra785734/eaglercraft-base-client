package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;
import java.util.List;

/**
 * Movement-aware 1.12.2 scaffold placement.
 * Uses normal client block interaction and only places full blocks from inventory.
 */
public final class Scaffold extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.BooleanSetting refill =
            new Setting.BooleanSetting("Refill", true);
    private final Setting.BooleanSetting rotate =
            new Setting.BooleanSetting("Rotate", true);
    private final Setting.BooleanSetting silentSwitch =
            new Setting.BooleanSetting("Silent Switch", true);
    private final Setting.BooleanSetting tower =
            new Setting.BooleanSetting("Tower", false);
    private final Setting.NumberSetting delay =
            new Setting.NumberSetting("Delay", 0.0D, 0.0D, 10.0D, 1.0D);

    private final List<Block> invalidBlocks = Arrays.asList(
            Blocks.AIR, Blocks.WATER, Blocks.FLOWING_WATER, Blocks.LAVA, Blocks.FLOWING_LAVA,
            Blocks.ENCHANTING_TABLE, Blocks.CARPET, Blocks.GLASS_PANE, Blocks.STAINED_GLASS_PANE,
            Blocks.IRON_BARS, Blocks.SNOW_LAYER, Blocks.ICE, Blocks.PACKED_ICE, Blocks.CHEST,
            Blocks.TRAPPED_CHEST, Blocks.TORCH, Blocks.ANVIL, Blocks.WEB, Blocks.BED, Blocks.TNT
    );

    private int tickCounter;
    private BlockData pendingBlock;

    public Scaffold() {
        super("Scaffold", "Places a block beneath or just ahead of your movement.", Category.Movement);
        settings.add(refill);
        settings.add(rotate);
        settings.add(silentSwitch);
        settings.add(tower);
        settings.add(delay);
    }

    @Override
    public void onEnable() {
        tickCounter = 0;
        pendingBlock = null;
    }

    @Override
    public void onDisable() {
        tickCounter = 0;
        pendingBlock = null;
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null
                || mc.playerController == null || mc.player.connection == null
                || mc.currentScreen != null || mc.player.noClip) {
            return;
        }

        if (tickCounter++ < delay.getValue().intValue()) {
            return;
        }
        tickCounter = 0;

        BlockPos target = findTargetPosition();
        if (target == null) {
            pendingBlock = null;
            return;
        }

        BlockData data = findSupport(target);
        if (data == null) {
            pendingBlock = null;
            return;
        }

        int blockSlot = findHotbarBlock();
        if (blockSlot < 0 && refill.getValue()) {
            refillHotbar();
            blockSlot = findHotbarBlock();
        }
        if (blockSlot < 0) {
            return;
        }

        pendingBlock = data;
        place(data, blockSlot);
        pendingBlock = null;
    }

    private BlockPos findTargetPosition() {
        BlockPos underPlayer = new BlockPos(mc.player.posX, mc.player.posY - 1.0D, mc.player.posZ);
        if (isReplaceable(underPlayer)) {
            return underPlayer;
        }

        double forward = mc.player.movementInput.moveForward;
        double strafe = mc.player.movementInput.moveStrafe;
        if (forward == 0.0D && strafe == 0.0D) {
            if (tower.getValue() && mc.gameSettings.keyBindJump.isKeyDown()) {
                BlockPos risingTarget = new BlockPos(mc.player.posX, mc.player.posY - 1.0D, mc.player.posZ);
                return isReplaceable(risingTarget) ? risingTarget : null;
            }
            return null;
        }

        double yaw = Math.toRadians(mc.player.rotationYaw);
        double length = Math.sqrt(forward * forward + strafe * strafe);
        forward /= length;
        strafe /= length;
        double dx = -Math.sin(yaw) * forward + Math.cos(yaw) * strafe;
        double dz = Math.cos(yaw) * forward + Math.sin(yaw) * strafe;

        BlockPos ahead = new BlockPos(mc.player.posX + dx * 0.72D,
                mc.player.posY - 1.0D, mc.player.posZ + dz * 0.72D);
        if (isReplaceable(ahead)) {
            return ahead;
        }

        BlockPos fartherAhead = new BlockPos(mc.player.posX + dx,
                mc.player.posY - 1.0D, mc.player.posZ + dz);
        return isReplaceable(fartherAhead) ? fartherAhead : null;
    }

    private BlockData findSupport(BlockPos target) {
        EnumFacing[] faces = {
                EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH,
                EnumFacing.WEST, EnumFacing.EAST
        };

        for (EnumFacing side : faces) {
            BlockPos neighbor = target.offset(side);
            if (!isReplaceable(neighbor)) {
                return new BlockData(neighbor, side.getOpposite());
            }
        }

        // Check one block farther out when the target is beside an edge.
        for (EnumFacing side : faces) {
            BlockPos neighbor = target.offset(side);
            if (!isReplaceable(neighbor)) {
                continue;
            }
            for (EnumFacing secondSide : faces) {
                BlockPos support = neighbor.offset(secondSide);
                if (!isReplaceable(support)) {
                    return new BlockData(support, secondSide.getOpposite());
                }
            }
        }
        return null;
    }

    private boolean isReplaceable(BlockPos pos) {
        Block block = mc.world.getBlockState(pos).getBlock();
        return block instanceof BlockAir || block instanceof BlockLiquid;
    }

    private int findHotbarBlock() {
        for (int slot = 0; slot < 9; slot++) {
            if (isUsableBlock(mc.player.inventory.getStackInSlot(slot))) {
                return slot;
            }
        }
        return -1;
    }

    private int findInventoryBlock() {
        for (int slot = 9; slot < 36; slot++) {
            if (isUsableBlock(mc.player.inventory.getStackInSlot(slot))) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isUsableBlock(ItemStack stack) {
        if (stack == null || stack.func_190926_b() || !(stack.getItem() instanceof ItemBlock)) {
            return false;
        }
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        return !invalidBlocks.contains(block) && block.getDefaultState().isFullBlock();
    }

    private void refillHotbar() {
        if (mc.player.openContainer == null || mc.player.openContainer.windowId != 0) {
            return;
        }
        int inventorySlot = findInventoryBlock();
        if (inventorySlot < 0) {
            return;
        }
        int hotbarSlot = mc.player.inventory.currentItem;
        mc.playerController.windowClick(0, 9 + inventorySlot, hotbarSlot, ClickType.SWAP, mc.player);
        mc.playerController.updateController();
    }

    private void place(BlockData data, int blockSlot) {
        int oldSlot = mc.player.inventory.currentItem;
        boolean localSwitch = !silentSwitch.getValue() && oldSlot != blockSlot;

        if (silentSwitch.getValue() && oldSlot != blockSlot) {
            mc.player.connection.sendPacket(new net.minecraft.network.play.client.CPacketHeldItemChange(blockSlot));
        } else if (localSwitch) {
            mc.player.inventory.currentItem = blockSlot;
            mc.playerController.updateController();
        }

        try {
            Vec3d hit = getHitVector(data.pos, data.face);
            if (rotate.getValue()) {
                float[] angles = getRotations(hit);
                mc.player.rotationYaw = angles[0];
                mc.player.rotationPitch = angles[1];
            }

            EnumActionResult result = mc.playerController.processRightClickBlock(
                    mc.player, mc.world, data.pos, data.face, hit, EnumHand.MAIN_HAND);
            if (result != EnumActionResult.FAIL) {
                mc.player.swingArm(EnumHand.MAIN_HAND);
            }

            if (tower.getValue() && mc.gameSettings.keyBindJump.isKeyDown() && !isMoving()) {
                mc.player.motionY = 0.42D;
            }
        } finally {
            if (silentSwitch.getValue() && oldSlot != blockSlot) {
                mc.player.connection.sendPacket(new net.minecraft.network.play.client.CPacketHeldItemChange(oldSlot));
            } else if (localSwitch) {
                mc.player.inventory.currentItem = oldSlot;
                mc.playerController.updateController();
            }
        }
    }

    private Vec3d getHitVector(BlockPos pos, EnumFacing face) {
        return new Vec3d(
                pos.getX() + 0.5D + face.getFrontOffsetX() * 0.5D,
                pos.getY() + 0.5D + face.getFrontOffsetY() * 0.5D,
                pos.getZ() + 0.5D + face.getFrontOffsetZ() * 0.5D
        );
    }

    private float[] getRotations(Vec3d hit) {
        double dx = hit.xCoord - mc.player.posX;
        double dy = hit.yCoord - (mc.player.posY + mc.player.getEyeHeight());
        double dz = hit.zCoord - mc.player.posZ;
        double horizontal = MathHelper.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, horizontal) * 180.0D / Math.PI);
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
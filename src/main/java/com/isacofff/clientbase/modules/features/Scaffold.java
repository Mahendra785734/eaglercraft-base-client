package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Scaffold helper for integrated singleplayer testing.
 * Uses normal local inventory selection and controller placement; no silent
 * slot packets or multiplayer automation.
 */
public class Scaffold extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.ModeSetting rotationMode =
            new Setting.ModeSetting("Rotations", "Basic", "Basic", "None");
    private final Setting.BooleanSetting swing =
            new Setting.BooleanSetting("Swing", true);
    private final Setting.BooleanSetting tower =
            new Setting.BooleanSetting("Tower", true);
    private final Setting.NumberSetting delay =
            new Setting.NumberSetting("Delay", 0.0D, 0.0D, 10.0D, 1.0D);

    private int tickCounter;

    public Scaffold() {
        super("Scaffold", "Places blocks beneath you in integrated singleplayer.", Category.Movement);
        settings.add(rotationMode);
        settings.add(swing);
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
        if (!isEnabled() || mc.player == null || mc.world == null
                || mc.playerController == null || !mc.isSingleplayer()
                || mc.currentScreen != null) {
            return;
        }

        if (tickCounter < delay.getValue().intValue()) {
            tickCounter++;
            return;
        }

        BlockPos target = new BlockPos(mc.player.posX, mc.player.posY - 1.0D, mc.player.posZ);
        if (!isReplaceable(target)) {
            return;
        }

        PlacementData placement = findBlockData(target);
        if (placement == null) {
            return;
        }

        int blockSlot = findBlockSlot();
        if (blockSlot < 0) {
            return;
        }

        int previousSlot = mc.player.inventory.currentItem;
        if (previousSlot != blockSlot) {
            mc.player.inventory.currentItem = blockSlot;
            mc.playerController.updateController();
        }

        Vec3d hitVec = getHitVector(placement.pos, placement.face);
        if ("Basic".equals(rotationMode.getValue())) {
            float[] rotations = getRotations(hitVec);
            mc.player.rotationYaw = rotations[0];
            mc.player.rotationPitch = rotations[1];
        }

        EnumActionResult result = mc.playerController.processRightClickBlock(
                mc.player, mc.world, placement.pos, placement.face,
                hitVec, EnumHand.MAIN_HAND);

        if (result == EnumActionResult.SUCCESS) {
            if (swing.getValue()) {
                mc.player.swingArm(EnumHand.MAIN_HAND);
            }
            if (tower.getValue() && mc.gameSettings.keyBindJump.isKeyDown() && !isMoving()) {
                mc.player.motionY = 0.42D;
            }
            tickCounter = 0;
        }

        if (previousSlot != blockSlot) {
            mc.player.inventory.currentItem = previousSlot;
            mc.playerController.updateController();
        }
    }

    private int findBlockSlot() {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(slot);
            if (stack.func_190926_b() || !(stack.getItem() instanceof ItemBlock)) {
                continue;
            }

            Block block = ((ItemBlock) stack.getItem()).getBlock();
            if (block == Blocks.AIR || block == Blocks.SAND || block == Blocks.GRAVEL
                    || block == Blocks.WEB || block == Blocks.TNT
                    || block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST
                    || block == Blocks.TORCH || block == Blocks.CARPET
                    || block == Blocks.ICE || block == Blocks.PACKED_ICE) {
                continue;
            }

            if (block.getDefaultState().isFullBlock()
                    && block.getDefaultState().getMaterial().isSolid()) {
                return slot;
            }
        }
        return -1;
    }

    private PlacementData findBlockData(BlockPos target) {
        EnumFacing[] faces = {
            EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH,
            EnumFacing.WEST, EnumFacing.EAST, EnumFacing.UP
        };

        for (EnumFacing face : faces) {
            BlockPos neighbor = target.offset(face);
            if (!isReplaceable(neighbor)) {
                return new PlacementData(neighbor, face.getOpposite());
            }
        }

        for (EnumFacing face : faces) {
            BlockPos adjacent = target.offset(face);
            if (!isReplaceable(adjacent)) {
                continue;
            }
            for (EnumFacing subFace : faces) {
                BlockPos diagonal = adjacent.offset(subFace);
                if (!isReplaceable(diagonal)) {
                    return new PlacementData(diagonal, subFace.getOpposite());
                }
            }
        }
        return null;
    }

    private boolean isReplaceable(BlockPos pos) {
        return mc.world.getBlockState(pos).getMaterial().isReplaceable();
    }

    private Vec3d getHitVector(BlockPos pos, EnumFacing face) {
        double x = pos.getX() + 0.5D + face.getFrontOffsetX() * 0.5D;
        double y = pos.getY() + 0.5D + face.getFrontOffsetY() * 0.5D;
        double z = pos.getZ() + 0.5D + face.getFrontOffsetZ() * 0.5D;
        return new Vec3d(x, y, z);
    }

    private float[] getRotations(Vec3d vec) {
        double diffX = vec.xCoord - mc.player.posX;
        double diffY = vec.yCoord - (mc.player.posY + mc.player.getEyeHeight());
        double diffZ = vec.zCoord - mc.player.posZ;
        double horizontal = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(diffY, horizontal) * 180.0D / Math.PI);
        return new float[]{yaw, pitch};
    }

    private boolean isMoving() {
        return mc.player.moveForward != 0.0F || mc.player.moveStrafing != 0.0F;
    }

    private static final class PlacementData {
        private final BlockPos pos;
        private final EnumFacing face;

        private PlacementData(BlockPos pos, EnumFacing face) {
            this.pos = pos;
            this.face = face;
        }
    }
}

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
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Nesyx Scaffold using the supplied Fast, Godbridge and Telly placement flow,
 * adapted to the client's 1.12.2 module and settings APIs.
 */
public final class Scaffold extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.ModeSetting mode =
            new Setting.ModeSetting("Mode", "Fast", "Fast", "Godbridge", "Telly");
    private final Setting.BooleanSetting swing =
            new Setting.BooleanSetting("Swing", true);
    private final Setting.BooleanSetting silentSwitch =
            new Setting.BooleanSetting("Silent Switch", true);

    private int tellyTicks;

    public Scaffold() {
        super("Scaffold", "Places blocks beneath you.", Category.Movement);
        settings.add(mode);
        settings.add(swing);
        settings.add(silentSwitch);
    }

    @Override
    public void onEnable() {
        tellyTicks = 0;
    }

    @Override
    public void onDisable() {
        tellyTicks = 0;
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null
                || mc.playerController == null || mc.player.connection == null
                || mc.currentScreen != null) {
            return;
        }

        int blockSlot = getBlockSlot();
        if (blockSlot == -1) {
            return;
        }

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
            handleModeLogic();

            BlockPos targetPos = new BlockPos(
                    mc.player.posX, mc.player.posY - 1.0D, mc.player.posZ);

            if ("Telly".equals(mode.getValue())
                    && !mc.player.onGround && mc.player.motionY > 0.0D) {
                targetPos = new BlockPos(
                        mc.player.posX, mc.player.posY - 2.0D, mc.player.posZ);
            }

            if (isReplaceable(targetPos)) {
                BlockData data = getBlockData(targetPos);
                if (data != null) {
                    placeBlock(data);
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

    private void handleModeLogic() {
        String selectedMode = mode.getValue();

        switch (selectedMode) {
            case "Fast":
                setRotations(mc.player.rotationYaw + 180.0F, 81.5F);
                break;

            case "Godbridge":
                float snappedYaw =
                        Math.round((mc.player.rotationYaw + 180.0F) / 45.0F) * 45.0F;
                setRotations(snappedYaw, 75.6F);

                if (mc.player.onGround && isMoving()) {
                    tellyTicks++;
                    if (tellyTicks >= 7) {
                        mc.player.jump();
                        tellyTicks = 0;
                    }
                }
                break;

            case "Telly":
                if (mc.player.onGround && isMoving()) {
                    mc.player.jump();
                }
                if (mc.player.motionY < 0.1D) {
                    setRotations(mc.player.rotationYaw + 180.0F, 82.0F);
                } else {
                    setRotations(mc.player.rotationYaw, 45.0F);
                }
                break;

            default:
                break;
        }
    }

    private void placeBlock(BlockData data) {
        Vec3d hitVec = new Vec3d(data.pos)
                .addVector(0.5D, 0.5D, 0.5D)
                .add(new Vec3d(data.face.getDirectionVec()).scale(0.5D));

        EnumActionResult result = mc.playerController.processRightClickBlock(
                mc.player, mc.world, data.pos, data.face, hitVec, EnumHand.MAIN_HAND);

        if (result == EnumActionResult.SUCCESS) {
            if (swing.getValue()) {
                mc.player.swingArm(EnumHand.MAIN_HAND);
            } else {
                mc.player.connection.sendPacket(new CPacketAnimation(EnumHand.MAIN_HAND));
            }
        }
    }

    private BlockData getBlockData(BlockPos pos) {
        EnumFacing[] faces = {
                EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH,
                EnumFacing.WEST, EnumFacing.EAST
        };

        for (EnumFacing face : faces) {
            BlockPos neighbor = pos.offset(face);
            if (!isReplaceable(neighbor)) {
                return new BlockData(neighbor, face.getOpposite());
            }
        }

        BlockPos down = pos.down();
        for (EnumFacing face : faces) {
            BlockPos neighbor = down.offset(face);
            if (!isReplaceable(neighbor)) {
                return new BlockData(neighbor, face.getOpposite());
            }
        }
        return null;
    }

    private boolean isReplaceable(BlockPos pos) {
        Block block = mc.world.getBlockState(pos).getBlock();
        return block instanceof BlockAir || block instanceof BlockLiquid;
    }

    private int getBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(i);
            if (stack != null && stack.getCount() > 0
                    && stack.getItem() instanceof ItemBlock) {
                Block block = ((ItemBlock) stack.getItem()).getBlock();
                if (block != Blocks.AIR && block.getDefaultState().isFullBlock()) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void setRotations(float yaw, float pitch) {
        // Keep the supplied head/body yaw behavior without changing camera yaw/pitch.
        mc.player.rotationYawHead = yaw;
        mc.player.renderYawOffset = yaw;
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

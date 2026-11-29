package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;

import java.util.Random;

/**
 * Local target-practice helper. It is deliberately restricted to integrated
 * singleplayer worlds and requires Private Test Mode to be enabled.
 */
public class KillAura extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();
    private long lastAttackTime = 0L;

    private final Setting.NumberSetting range =
            new Setting.NumberSetting("Range", 4.2D, 1.0D, 6.0D, 0.1D);
    private final Setting.NumberSetting minCPS =
            new Setting.NumberSetting("Min CPS", 8.0D, 1.0D, 20.0D, 1.0D);
    private final Setting.NumberSetting maxCPS =
            new Setting.NumberSetting("Max CPS", 12.0D, 1.0D, 20.0D, 1.0D);
    private final Setting.BooleanSetting targetPlayers =
            new Setting.BooleanSetting("Target Players", true);
    private final Setting.BooleanSetting targetMobs =
            new Setting.BooleanSetting("Target Mobs", true);
    private final Setting.BooleanSetting targetAnimals =
            new Setting.BooleanSetting("Target Animals", false);
    private final Setting.BooleanSetting swingArm =
            new Setting.BooleanSetting("Swing Arm", true);
    private final Setting.BooleanSetting throughWalls =
            new Setting.BooleanSetting("Through Walls", false);
    private final Setting.BooleanSetting privateTestMode =
            new Setting.BooleanSetting("Private Test Mode", false);

    public KillAura() {
        super("KillAura", "Singleplayer-only automated target practice", Category.Combat);
        settings.add(range);
        settings.add(minCPS);
        settings.add(maxCPS);
        settings.add(targetPlayers);
        settings.add(targetMobs);
        settings.add(targetAnimals);
        settings.add(swingArm);
        settings.add(throughWalls);
        settings.add(privateTestMode);
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || !privateTestMode.getValue() || !mc.isSingleplayer()
                || mc.player == null || mc.world == null || mc.currentScreen != null) {
            return;
        }

        EntityLivingBase target = findBestTarget();
        if (target == null) return;

        int minimum = Math.max(1, minCPS.getValue().intValue());
        int maximum = Math.max(minimum, maxCPS.getValue().intValue());
        int currentCPS = minimum + (maximum > minimum
                ? random.nextInt(maximum - minimum + 1) : 0);
        long attackDelay = 1000L / currentCPS;
        long now = System.currentTimeMillis();

        if (now - lastAttackTime < attackDelay) return;

        mc.playerController.attackEntity(mc.player, target);
        if (swingArm.getValue()) {
            mc.player.swingArm(EnumHand.MAIN_HAND);
        }
        lastAttackTime = now;
    }

    private EntityLivingBase findBestTarget() {
        EntityLivingBase closest = null;
        double maxDistanceSq = range.getValue() * range.getValue();
        double closestDistanceSq = maxDistanceSq;

        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) continue;
            EntityLivingBase living = (EntityLivingBase) entity;

            if (living == mc.player || living.isDead || living.getHealth() <= 0.0F) continue;
            if (!isSelectedType(living)) continue;
            if (!throughWalls.getValue() && !mc.player.canEntityBeSeen(living)) continue;

            double distanceSq = mc.player.getDistanceSqToEntity(living);
            if (distanceSq <= closestDistanceSq) {
                closestDistanceSq = distanceSq;
                closest = living;
            }
        }
        return closest;
    }

    private boolean isSelectedType(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) return targetPlayers.getValue();
        if (entity instanceof EntityMob) return targetMobs.getValue();
        if (entity instanceof EntityAnimal) return targetAnimals.getValue();
        return false;
    }
}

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
 * Nesyx adaptation of the supplied TP-Aura concept.
 * Uses this client's module/settings system instead of Wurst-only APIs.
 */
public class TpAura extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();
    private long lastAttackTime;

    private final Setting.NumberSetting speed =
            new Setting.NumberSetting("Speed", 12.0D, 0.1D, 20.0D, 0.1D);
    private final Setting.NumberSetting range =
            new Setting.NumberSetting("Range", 4.25D, 1.0D, 6.0D, 0.05D);
    private final Setting.BooleanSetting hitThroughWalls =
            new Setting.BooleanSetting("Hit through walls", false);
    private final Setting.BooleanSetting targetPlayers =
            new Setting.BooleanSetting("Target Players", true);
    private final Setting.BooleanSetting targetMobs =
            new Setting.BooleanSetting("Target Mobs", true);
    private final Setting.BooleanSetting targetAnimals =
            new Setting.BooleanSetting("Target Animals", false);
    private final Setting.BooleanSetting useCooldown =
            new Setting.BooleanSetting("Use Attack Cooldown", true);

    public TpAura() {
        super("TP-Aura", "Moves around the closest selected target and attacks when ready.", Category.Combat);
        settings.add(speed);
        settings.add(range);
        settings.add(hitThroughWalls);
        settings.add(targetPlayers);
        settings.add(targetMobs);
        settings.add(targetAnimals);
        settings.add(useCooldown);
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null || mc.playerController == null) return;

        EntityLivingBase target = findClosestTarget();
        if (target == null) return;

        long now = System.currentTimeMillis();
        if (useCooldown.getValue()) {
            if (mc.player.getCooledAttackStrength(0.0F) < 1.0F) return;
        } else {
            long delay = Math.max(1L, (long)(1000.0D / Math.max(0.1D, speed.getValue())));
            if (now - lastAttackTime < delay) return;
        }

        // Keep the original feature's short repositioning behavior.
        double offsetX = random.nextInt(3) * 2 - 2;
        double offsetZ = random.nextInt(3) * 2 - 2;
        mc.player.setPosition(target.posX + offsetX, target.posY, target.posZ + offsetZ);

        mc.playerController.attackEntity(mc.player, target);
        mc.player.swingArm(EnumHand.MAIN_HAND);
        lastAttackTime = now;
    }

    private EntityLivingBase findClosestTarget() {
        EntityLivingBase closest = null;
        double maxDistanceSq = range.getValue() * range.getValue();

        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) continue;
            EntityLivingBase living = (EntityLivingBase)entity;
            if (living == mc.player || living.isDead || living.getHealth() <= 0.0F) continue;
            if (!isTargetType(living)) continue;
            if (!hitThroughWalls.getValue() && !mc.player.canEntityBeSeen(living)) continue;

            double distanceSq = mc.player.getDistanceSqToEntity(living);
            if (distanceSq <= maxDistanceSq) {
                maxDistanceSq = distanceSq;
                closest = living;
            }
        }
        return closest;
    }

    private boolean isTargetType(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) return targetPlayers.getValue();
        if (entity instanceof EntityMob) return targetMobs.getValue();
        if (entity instanceof EntityAnimal) return targetAnimals.getValue();
        return false;
    }

    @Override
    public void onDisable() {
        lastAttackTime = 0L;
    }
}

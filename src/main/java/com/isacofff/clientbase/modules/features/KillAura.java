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

/** KillAura with selectable legacy CPS and native 1.12.2 cooldown timing. */
public class KillAura extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();
    private long lastAttackTime = 0L;

    private final Setting.ModeSetting combatMode =
            new Setting.ModeSetting("Combat Mode", "1.12.2", "1.12.2", "1.8");
    private final Setting.NumberSetting range =
            new Setting.NumberSetting("Range", 3.8D, 1.0D, 6.0D, 0.1D);
    private final Setting.NumberSetting cps =
            new Setting.NumberSetting("CPS", 11.0D, 1.0D, 20.0D, 1.0D);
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

    public KillAura() {
        super("KillAura", "Selectable 1.8 CPS or 1.12.2 cooldown combat timing", Category.Combat);
        settings.add(combatMode);
        settings.add(range);
        settings.add(cps);
        settings.add(targetPlayers);
        settings.add(targetMobs);
        settings.add(targetAnimals);
        settings.add(swingArm);
        settings.add(throughWalls);
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null) {
            return;
        }

        EntityLivingBase target = findBestTarget();
        if (target == null) {
            return;
        }

        if ("1.12.2".equals(combatMode.getValue())) {
            // Use Minecraft's native 1.12.2 attack-strength cooldown.
            if (mc.player.getCooledAttackStrength(0.0F) < 1.0F) {
                return;
            }
        } else {
            // Legacy 1.8-style CPS timing, available only when that mode is selected.
            int attacksPerSecond = Math.max(1, cps.getValue().intValue());
            long attackDelay = 1000L / attacksPerSecond;
            long now = System.currentTimeMillis();
            if (now - lastAttackTime < attackDelay) {
                return;
            }
            lastAttackTime = now;
        }

        mc.playerController.attackEntity(mc.player, target);
        if (swingArm.getValue()) {
            mc.player.swingArm(EnumHand.MAIN_HAND);
        }
    }

    private EntityLivingBase findBestTarget() {
        EntityLivingBase closest = null;
        double closestDistanceSq = range.getValue() * range.getValue();

        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }

            EntityLivingBase living = (EntityLivingBase) entity;
            if (living == mc.player || living.isDead || living.getHealth() <= 0.0F) {
                continue;
            }
            if (!isSelectedType(living)) {
                continue;
            }
            if (!throughWalls.getValue() && !mc.player.canEntityBeSeen(living)) {
                continue;
            }

            double distanceSq = mc.player.getDistanceSqToEntity(living);
            if (distanceSq <= closestDistanceSq) {
                closestDistanceSq = distanceSq;
                closest = living;
            }
        }
        return closest;
    }

    private boolean isSelectedType(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            return targetPlayers.getValue();
        }
        if (entity instanceof EntityMob) {
            return targetMobs.getValue();
        }
        if (entity instanceof EntityAnimal) {
            return targetAnimals.getValue();
        }
        return false;
    }

    @Override
    public void onDisable() {
        lastAttackTime = 0L;
    }
}

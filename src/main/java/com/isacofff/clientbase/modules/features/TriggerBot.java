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
import net.minecraft.util.math.RayTraceResult;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Crosshair-triggered attack helper. Kept restricted to integrated
 * singleplayer testing; it does not automate attacks on multiplayer servers.
 */
public class TriggerBot extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private final Setting.BooleanSetting useCooldown =
            new Setting.BooleanSetting("1.9+ Cooldown", true);
    private final Setting.NumberSetting minCPS =
            new Setting.NumberSetting("Min CPS", 8.0D, 1.0D, 20.0D, 0.5D);
    private final Setting.NumberSetting maxCPS =
            new Setting.NumberSetting("Max CPS", 12.0D, 1.0D, 20.0D, 0.5D);
    private final Setting.BooleanSetting targetPlayers =
            new Setting.BooleanSetting("Players", true);
    private final Setting.BooleanSetting targetMobs =
            new Setting.BooleanSetting("Mobs", false);
    private final Setting.BooleanSetting targetAnimals =
            new Setting.BooleanSetting("Animals", false);
    private final Setting.BooleanSetting ignoreInvisible =
            new Setting.BooleanSetting("Ignore Invisible", true);

    private long lastAttackTime;
    private long nextDelay;

    public TriggerBot() {
        super("TriggerBot", "Automatically attacks entities you look at.", Category.Combat);
        settings.add(useCooldown);
        settings.add(minCPS);
        settings.add(maxCPS);
        settings.add(targetPlayers);
        settings.add(targetMobs);
        settings.add(targetAnimals);
        settings.add(ignoreInvisible);
    }

    @Override
    public void onEnable() {
        lastAttackTime = 0L;
        updateDelay();
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null
                || mc.currentScreen != null || !mc.isSingleplayer()) {
            return;
        }

        RayTraceResult objectMouseOver = mc.objectMouseOver;
        if (objectMouseOver == null
                || objectMouseOver.typeOfHit != RayTraceResult.Type.ENTITY
                || objectMouseOver.entityHit == null) {
            return;
        }

        Entity target = objectMouseOver.entityHit;
        if (!isValidTarget(target)) {
            return;
        }

        if (useCooldown.getValue()) {
            if (mc.player.getCooledAttackStrength(0.0F) >= 1.0F) {
                attackEntity(target);
            }
        } else {
            long now = System.currentTimeMillis();
            if (now - lastAttackTime >= nextDelay) {
                attackEntity(target);
                lastAttackTime = now;
                updateDelay();
            }
        }
    }

    private void attackEntity(Entity target) {
        mc.playerController.attackEntity(mc.player, target);
        mc.player.swingArm(EnumHand.MAIN_HAND);
    }

    private boolean isValidTarget(Entity entity) {
        if (!(entity instanceof EntityLivingBase) || entity == mc.player) {
            return false;
        }

        EntityLivingBase living = (EntityLivingBase) entity;
        if (living.isDead || living.getHealth() <= 0.0F) {
            return false;
        }
        if (ignoreInvisible.getValue() && living.isInvisible()) {
            return false;
        }
        if (living instanceof EntityPlayer) {
            return targetPlayers.getValue();
        }
        if (living instanceof EntityMob) {
            return targetMobs.getValue();
        }
        if (living instanceof EntityAnimal) {
            return targetAnimals.getValue();
        }
        return false;
    }

    private void updateDelay() {
        double min = Math.min(minCPS.getValue(), maxCPS.getValue());
        double max = Math.max(minCPS.getValue(), maxCPS.getValue());
        double cps = min == max ? min : ThreadLocalRandom.current().nextDouble(min, max);
        nextDelay = (long) (1000.0D / cps);
    }

    @Override
    public void onDisable() {
        lastAttackTime = 0L;
        nextDelay = 0L;
    }
}

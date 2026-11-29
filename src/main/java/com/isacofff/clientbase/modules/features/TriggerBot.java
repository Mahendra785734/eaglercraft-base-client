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
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;

import java.util.Random;

/**
 * Crosshair-triggered attack helper for integrated singleplayer testing only.
 * It intentionally does not automate attacks on multiplayer servers.
 */
public class TriggerBot extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();
    private long lastClickTime = 0L;
    private long nextDelay = 0L;

    private final Setting.NumberSetting minCPS =
            new Setting.NumberSetting("Min CPS", 8.0D, 1.0D, 20.0D, 0.5D);
    private final Setting.NumberSetting maxCPS =
            new Setting.NumberSetting("Max CPS", 12.0D, 1.0D, 20.0D, 0.5D);
    private final Setting.BooleanSetting useCooldown =
            new Setting.BooleanSetting("1.12 Cooldown", true);
    private final Setting.BooleanSetting weaponOnly =
            new Setting.BooleanSetting("Weapon Only", false);
    private final Setting.BooleanSetting targetPlayers =
            new Setting.BooleanSetting("Players", true);
    private final Setting.BooleanSetting targetMobs =
            new Setting.BooleanSetting("Mobs", false);
    private final Setting.BooleanSetting targetAnimals =
            new Setting.BooleanSetting("Animals", false);

    public TriggerBot() {
        super("TriggerBot", "Crosshair-triggered attacks for integrated singleplayer testing", Category.Combat);
        settings.add(minCPS);
        settings.add(maxCPS);
        settings.add(useCooldown);
        settings.add(weaponOnly);
        settings.add(targetPlayers);
        settings.add(targetMobs);
        settings.add(targetAnimals);
    }

    @Override
    public void onUpdate() {
        if (!isEnabled() || mc.player == null || mc.world == null
                || mc.currentScreen != null || !mc.isSingleplayer()) {
            return;
        }

        if (weaponOnly.getValue() && !isHoldingWeapon()) {
            return;
        }

        RayTraceResult hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.ENTITY || hit.entityHit == null) {
            return;
        }

        Entity target = hit.entityHit;
        if (!isValidTarget(target)) {
            return;
        }

        if (useCooldown.getValue()) {
            if (mc.player.getCooledAttackStrength(0.0F) >= 1.0F) {
                executeSwing(target);
            }
        } else {
            long now = System.currentTimeMillis();
            if (now - lastClickTime >= nextDelay) {
                executeSwing(target);
                lastClickTime = now;
                updateNextDelay();
            }
        }
    }

    private void executeSwing(Entity target) {
        mc.playerController.attackEntity(mc.player, target);
        mc.player.swingArm(EnumHand.MAIN_HAND);
    }

    private void updateNextDelay() {
        double minimum = Math.min(minCPS.getValue(), maxCPS.getValue());
        double maximum = Math.max(minCPS.getValue(), maxCPS.getValue());
        double cps = minimum + (maximum - minimum) * random.nextDouble();
        nextDelay = (long) (1000.0D / Math.max(1.0D, cps));
    }

    private boolean isHoldingWeapon() {
        if (mc.player.getHeldItemMainhand().isEmpty()) {
            return false;
        }
        return mc.player.getHeldItemMainhand().getItem() instanceof ItemSword
                || mc.player.getHeldItemMainhand().getItem() instanceof ItemAxe;
    }

    private boolean isValidTarget(Entity entity) {
        if (!(entity instanceof EntityLivingBase) || entity == mc.player || !entity.isEntityAlive()) {
            return false;
        }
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
        lastClickTime = 0L;
        nextDelay = 0L;
    }
}

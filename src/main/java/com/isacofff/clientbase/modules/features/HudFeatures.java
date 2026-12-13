package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;

/**
 * Small, real HUD readouts. GuiIngame owns their rendering so all values are
 * read from the active 1.12.2 client/world rather than simulated placeholders.
 */
public final class HudFeatures {
    private HudFeatures() {}

    public static class DirectionHUD extends Module {
        public final Setting.ModeSetting format =
                new Setting.ModeSetting("Format", "Cardinal", "Cardinal", "Degrees", "Both");

        public DirectionHUD() {
            super("DirectionHUD", Category.HUD);
            description = "Shows your facing direction, yaw angle, or both.";
            settings.add(format);
        }
    }
    public static class PotionHUD extends Module {
        public final Setting.BooleanSetting showDuration = new Setting.BooleanSetting("Show Duration", true);
        public final Setting.BooleanSetting showAmplifier = new Setting.BooleanSetting("Show Amplifier", true);
        public final Setting.BooleanSetting sortByDuration = new Setting.BooleanSetting("Sort by Duration", false);
        public final Setting.NumberSetting maxEffects = new Setting.NumberSetting("Max Effects", 10.0D, 1.0D, 20.0D, 1.0D);

        public PotionHUD() {
            super("PotionHUD", Category.HUD);
            description = "Lists active effects with configurable labels, sorting, and a display limit.";
            settings.add(showDuration);
            settings.add(showAmplifier);
            settings.add(sortByDuration);
            settings.add(maxEffects);
        }
    }
    public static class ItemCounter extends Module {
        public final Setting.ModeSetting format =
                new Setting.ModeSetting("Format", "Count", "Count", "Name + Count", "Name");

        public ItemCounter() {
            super("ItemCounter", Category.HUD);
            description = "Shows the selected hotbar item name and/or stack count.";
            settings.add(format);
        }
    }
    public static class ClockHUD extends Module {
        public final Setting.ModeSetting format =
                new Setting.ModeSetting("Format", "24-hour", "24-hour", "12-hour");
        public final Setting.BooleanSetting showSeconds =
                new Setting.BooleanSetting("Show Seconds", true);

        public ClockHUD() {
            super("ClockHUD", Category.HUD);
            description = "Shows your local clock with a selectable 12/24-hour format and optional seconds.";
            settings.add(format);
            settings.add(showSeconds);
        }
    }
    public static class BiomeHUD extends Module { public BiomeHUD(){super("BiomeHUD",Category.HUD);description="Shows the biome at your current position.";}}
    public static class SpeedHUD extends Module {
        public final Setting.ModeSetting units = new Setting.ModeSetting("Units", "m/s", "m/s", "km/h", "Blocks/tick");
        public SpeedHUD() {
            super("SpeedHUD", Category.HUD);
            description = "Shows horizontal movement speed with selectable units.";
            settings.add(units);
        }
    }
    public static class HeldDurability extends Module {
        public final Setting.ModeSetting format = new Setting.ModeSetting("Format", "Value", "Value", "Percent", "Both");
        public HeldDurability() {
            super("HeldDurability", Category.HUD);
            description = "Shows held-item durability as a value, percentage, or both.";
            settings.add(format);
        }
    }
    public static class TotemCounter extends Module { public TotemCounter(){super("TotemCounter",Category.HUD);description="Counts totems in your inventory.";}}
    public static class ArrowCounter extends Module { public ArrowCounter(){super("ArrowCounter",Category.HUD);description="Counts arrows in your inventory.";}}
    public static class DayCounter extends Module {
        public final Setting.ModeSetting format = new Setting.ModeSetting("Format", "Day", "Day", "Day + Time");
        public DayCounter() {
            super("DayCounter", Category.HUD);
            description = "Shows the current world day with optional in-game time.";
            settings.add(format);
        }
    }
    public static class PingHUD extends Module { public PingHUD(){super("PingHUD",Category.HUD);description="Shows your connection ping when available.";}}
    public static class FoodHUD extends Module {
        public final Setting.ModeSetting format = new Setting.ModeSetting("Format", "Points", "Points", "Percent", "Both");
        public FoodHUD() {
            super("FoodHUD", Category.HUD);
            description = "Shows hunger as points, percentage, or both.";
            settings.add(format);
        }
    }
    public static class XPDisplay extends Module {
        public final Setting.ModeSetting format = new Setting.ModeSetting("Format", "Both", "Both", "Level", "Progress");
        public XPDisplay() {
            super("XPDisplay", Category.HUD);
            description = "Shows experience level and/or progress toward the next level.";
            settings.add(format);
        }
    }
    public static class HealthHUD extends Module {
        public final Setting.ModeSetting format = new Setting.ModeSetting("Format", "Points", "Points", "Hearts", "Both");
        public HealthHUD() {
            super("HealthHUD", Category.HUD);
            description = "Shows health in points, hearts, or both.";
            settings.add(format);
        }
    }
    public static class WorldTime extends Module { public WorldTime(){super("WorldTime",Category.HUD);description="Shows the in-game time.";}}
    public static class RotationHUD extends Module { public RotationHUD(){super("RotationHUD",Category.HUD);description="Shows yaw and pitch.";}}
    public static class ChunkHUD extends Module { public ChunkHUD(){super("ChunkHUD",Category.HUD);description="Shows your current chunk coordinates.";}}
    public static class LightLevel extends Module { public LightLevel(){super("LightLevel",Category.HUD);description="Shows the block light level at your position.";}}
    public static class InventoryCount extends Module {
        public final Setting.BooleanSetting includeHotbar = new Setting.BooleanSetting("Include Hotbar", true);
        public final Setting.BooleanSetting includeOffhand = new Setting.BooleanSetting("Include Offhand", false);
        public final Setting.BooleanSetting showCapacity = new Setting.BooleanSetting("Show Capacity", true);

        public InventoryCount() {
            super("InventoryCount", Category.HUD);
            description = "Counts occupied inventory slots with optional hotbar and offhand slots.";
            settings.add(includeHotbar);
            settings.add(includeOffhand);
            settings.add(showCapacity);
        }
    }
    public static class ArmorValue extends Module {
        public final Setting.ModeSetting format = new Setting.ModeSetting("Format", "Points", "Points", "Percent", "Both");
        public ArmorValue() {
            super("ArmorValue", Category.HUD);
            description = "Shows armor points, percentage of the 20-point scale, or both.";
            settings.add(format);
        }
    }
    public static class TargetHUD extends Module { public TargetHUD(){super("TargetHUD",Category.HUD);description="Shows the name of the entity under your crosshair.";}}
    public static class EntityCount extends Module { public EntityCount(){super("EntityCount",Category.HUD);description="Shows the number of loaded entities.";}}
    public static class DimensionHUD extends Module { public DimensionHUD(){super("DimensionHUD",Category.HUD);description="Shows the current dimension ID.";}}
    public static class PlayerNameHUD extends Module { public PlayerNameHUD(){super("PlayerNameHUD",Category.HUD);description="Shows your in-game player name.";}}
    public static class SaturationHUD extends Module { public SaturationHUD(){super("SaturationHUD",Category.HUD);description="Shows your current food saturation.";}}
    public static class AirHUD extends Module { public AirHUD(){super("AirHUD",Category.HUD);description="Shows your remaining air supply.";}}
    public static class ArmorCount extends Module { public ArmorCount(){super("ArmorCount",Category.HUD);description="Counts equipped armor pieces.";}}
    public static class HeldItemHUD extends Module { public HeldItemHUD(){super("HeldItemHUD",Category.HUD);description="Shows the selected item name.";}}
    public static class SelectedSlotHUD extends Module { public SelectedSlotHUD(){super("SelectedSlotHUD",Category.HUD);description="Shows the selected hotbar slot.";}}
    public static class WorldNameHUD extends Module { public WorldNameHUD(){super("WorldNameHUD",Category.HUD);description="Shows the current world name.";}}
    public static class LocalDifficultyHUD extends Module { public LocalDifficultyHUD(){super("LocalDifficultyHUD",Category.HUD);description="Shows the local difficulty value.";}}
    
    public static class HideScoreboard extends Module { public HideScoreboard(){super("HideScoreboard",Category.HUD);description="Hides the vanilla scoreboard.";}}
    public static class HideBossBar extends Module { public HideBossBar(){super("HideBossBar",Category.HUD);description="Hides the vanilla boss bar.";}}
    public static class HidePotionEffects extends Module { public HidePotionEffects(){super("HidePotionEffects",Category.HUD);description="Hides the vanilla potion effect list.";}}
    public static class HideHotbar extends Module { public HideHotbar(){super("HideHotbar",Category.HUD);description="Hides the vanilla hotbar.";}}
    public static class HideCrosshair extends Module { public HideCrosshair(){super("HideCrosshair",Category.HUD);description="Hides the vanilla crosshair and attack indicator.";}}
    public static class HidePlayerList extends Module { public HidePlayerList(){super("HidePlayerList",Category.HUD);description="Hides the player list overlay.";}}
    public static class HideTitles extends Module { public HideTitles(){super("HideTitles",Category.HUD);description="Hides titles and subtitles.";}}
    public static class HideSubtitles extends Module { public HideSubtitles(){super("HideSubtitles",Category.HUD);description="Hides sound subtitles.";}}
    public static class HidePumpkin extends Module { public HidePumpkin(){super("HidePumpkin",Category.HUD);description="Hides the pumpkin overlay.";}}
    public static class HidePortal extends Module { public HidePortal(){super("HidePortal",Category.HUD);description="Hides the portal overlay.";}}
    public static class HideVignette extends Module { public HideVignette(){super("HideVignette",Category.HUD);description="Hides the screen vignette.";}}
    /** Tracks local combat-session clicks and elapsed time without automating gameplay. */
    public static class CombatSessionHUD extends Module {
        private int leftClicks;
        private int rightClicks;
        private long startedAt;
        private boolean leftDown;
        private boolean rightDown;

        public CombatSessionHUD() {
            super("CombatSessionHUD", Category.Combat);
            description = "Local session timer and click totals; no automated actions.";
        }

        @Override
        public void onEnable() {
            leftClicks = 0;
            rightClicks = 0;
            startedAt = net.minecraft.client.Minecraft.getSystemTime();
            leftDown = false;
            rightDown = false;
        }

        @Override
        public void onUpdate() {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            if (mc.currentScreen != null || mc.player == null) {
                leftDown = net.lax1dude.eaglercraft.Mouse.isButtonDown(0);
                rightDown = net.lax1dude.eaglercraft.Mouse.isButtonDown(1);
                return;
            }
            boolean l = net.lax1dude.eaglercraft.Mouse.isButtonDown(0);
            boolean r = net.lax1dude.eaglercraft.Mouse.isButtonDown(1);
            if (l && !leftDown) leftClicks++;
            if (r && !rightDown) rightClicks++;
            leftDown = l;
            rightDown = r;
        }

        public int getLeftClicks() { return leftClicks; }
        public int getRightClicks() { return rightClicks; }
        public long getElapsedSeconds() {
            return Math.max(0L, (net.minecraft.client.Minecraft.getSystemTime() - startedAt) / 1000L);
        }
    }

    /** Displays the block currently under the crosshair and its local coordinates. */
    public static class BlockInfoHUD extends Module {
        public BlockInfoHUD() {
            super("BlockInfoHUD", Category.World);
            description = "Shows crosshair block name, coordinates, and distance.";
        }
    }

}

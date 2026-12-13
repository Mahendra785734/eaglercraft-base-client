package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import java.util.HashSet;
import java.util.Set;

/** Optional keyboard and mouse sound feedback using built-in game sounds. */
public final class KeySounds extends Module {
    private static final String[] PROFILES = new String[] {
            "Blue ABS", "Blue ABS 2", "Black ABS", "Black PBT",
            "Brown ABS", "Brown PBT", "Red ABS"
    };

    public final Setting.NumberSetting volume = new Setting.NumberSetting("Volume", 0.35D, 0.0D, 1.0D, 0.05D);
    public final Setting.NumberSetting amplify = new Setting.NumberSetting("Amplify", 1.0D, 1.0D, 8.0D, 1.0D);
    public final Setting.BooleanSetting allKeys = new Setting.BooleanSetting("All Keys", true);
    public final Setting.BooleanSetting mouseKeys = new Setting.BooleanSetting("Mouse Keys", true);
    public final Setting.ModeSetting keyboardPack = new Setting.ModeSetting("Keyboard Pack", PROFILES[0], PROFILES);
    public final Setting.ModeSetting mousePack = new Setting.ModeSetting("Mouse Pack", PROFILES[1], PROFILES);

    private final Set<Integer> pressedKeys = new HashSet<Integer>();

    public KeySounds() {
        super("KeySounds", "Plays keyboard and mouse sounds with selectable profiles.", Category.Client);
        settings.add(allKeys);
        settings.add(keyboardPack);
        settings.add(mouseKeys);
        settings.add(mousePack);
        settings.add(volume);
        settings.add(amplify);
    }

    @Override
    public void onEnable() {
        pressedKeys.clear();
    }

    @Override
    public void onDisable() {
        pressedKeys.clear();
    }

    public void release(int keyCode) {
        pressedKeys.remove(keyCode);
    }

    public void play(int keyCode, boolean mouseInput) {
        if (mouseInput) {
            if (!mouseKeys.getValue()) return;
        } else if (!allKeys.getValue()) {
            return;
        }
        if (!pressedKeys.add(keyCode)) return;
        playProfile(mouseInput ? mousePack.getValue() : keyboardPack.getValue(), keyCode);
    }

    public void playMouse(int button) {
        if (!mouseKeys.getValue() || (button != 0 && button != 1)) return;
        playProfile(mousePack.getValue(), button == 0 ? 1 : 2);
    }

    private void playProfile(String profile, int inputCode) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getSoundHandler() == null) return;

        float vol = Math.max(0.0F, Math.min(1.0F, volume.getValue().floatValue()));
        if (vol <= 0.0F) return;

        float pitch = 0.96F + ((inputCode & 3) * 0.025F);
        SoundEvent sound;
        if ("Blue ABS".equals(profile)) {
            sound = SoundEvents.BLOCK_NOTE_HAT;
        } else if ("Blue ABS 2".equals(profile)) {
            sound = SoundEvents.BLOCK_NOTE_BELL;
        } else if ("Black ABS".equals(profile)) {
            sound = SoundEvents.BLOCK_NOTE_HARP;
        } else if ("Black PBT".equals(profile)) {
            sound = SoundEvents.BLOCK_NOTE_PLING;
        } else if ("Brown ABS".equals(profile)) {
            sound = SoundEvents.BLOCK_NOTE_FLUTE;
        } else if ("Brown PBT".equals(profile)) {
            sound = SoundEvents.BLOCK_NOTE_GUITAR;
        } else {
            sound = SoundEvents.UI_BUTTON_CLICK;
        }

        int layers = Math.max(1, Math.min(8, amplify.getValue().intValue()));
        for (int layer = 0; layer < layers; layer++) {
            mc.getSoundHandler().playSound(new PositionedSoundRecord(
                    sound, SoundCategory.MASTER, vol, pitch, 0.0F, 0.0F, 0.0F));
        }
    }
}
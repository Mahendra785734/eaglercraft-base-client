package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;

/**
 * Automatically moves a Totem of Undying into the player's offhand.
 * Uses the normal 1.12.2 inventory click API, so the game sends the required
 * container transactions to the server.
 */
public final class AutoTotem extends Module {

    private final Setting.NumberSetting delay =
            new Setting.NumberSetting("Delay Ticks", 2, 0, 20, 1);
    private final Setting.ModeSetting swapStyle =
            new Setting.ModeSetting("Swap Style", "PACKET", "PACKET", "LEGIT", "HOTBAR");
    private final Setting.BooleanSetting forceInGui =
            new Setting.BooleanSetting("Force In GUI", false);

    private int tickTimer;

    public AutoTotem() {
        super("AutoTotem", "Automatically equips a Totem of Undying in your offhand.", Category.Combat);
        settings.add(delay);
        settings.add(swapStyle);
        settings.add(forceInGui);
    }

    @Override
    public void onEnable() {
        tickTimer = 0;
    }

    @Override
    public void onDisable() {
        tickTimer = 0;
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.playerController == null) return;

        // Never send player-inventory clicks while a chest or another container is open.
        if (mc.player.openContainer != mc.player.inventoryContainer) return;

        ItemStack offhand = mc.player.getHeldItemOffhand();
        if (offhand.func_190916_E() > 0 && offhand.getItem() == Items.TOTEM_OF_UNDYING) {
            tickTimer = 0;
            return;
        }

        boolean inventoryOpen = mc.currentScreen instanceof GuiInventory;
        if ("LEGIT".equals(swapStyle.getValue()) && !inventoryOpen) return;
        if (!forceInGui.getValue() && mc.currentScreen != null && !inventoryOpen) return;

        int requiredDelay = delay.getValue().intValue();
        if (tickTimer < requiredDelay) {
            tickTimer++;
            return;
        }

        int slot = findTotemSlot(mc);
        if (slot == -1) return;

        swapTotem(mc, slot);
        tickTimer = 0;
    }

    private int findTotemSlot(Minecraft mc) {
        // Player-container slots 9-35 are the main inventory; 36-44 are hotbar.
        for (int slot = 9; slot <= 44; slot++) {
            ItemStack stack = mc.player.inventoryContainer.getSlot(slot).getStack();
            if (stack.func_190916_E() > 0 && stack.getItem() == Items.TOTEM_OF_UNDYING) {
                return slot;
            }
        }
        return -1;
    }

    private void swapTotem(Minecraft mc, int sourceSlot) {
        int windowId = mc.player.inventoryContainer.windowId;

        if ("HOTBAR".equals(swapStyle.getValue()) && sourceSlot < 36) {
            // Move it to hotbar slot 8, then move it from there to the offhand.
            mc.playerController.windowClick(windowId, sourceSlot, 8, ClickType.SWAP, mc.player);
            sourceSlot = 44;
        }

        // PICKUP swaps the offhand item back into the original source slot on the third click.
        mc.playerController.windowClick(windowId, sourceSlot, 0, ClickType.PICKUP, mc.player);
        mc.playerController.windowClick(windowId, 45, 0, ClickType.PICKUP, mc.player);
        mc.playerController.windowClick(windowId, sourceSlot, 0, ClickType.PICKUP, mc.player);
    }
}

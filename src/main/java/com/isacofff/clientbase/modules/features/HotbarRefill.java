package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;import net.minecraft.client.Minecraft;import net.minecraft.inventory.ClickType;import net.minecraft.item.ItemStack;
/** Replenishes low hotbar stacks from matching main-inventory stacks. */
public final class HotbarRefill extends Module{
 private final Setting.NumberSetting threshold=new Setting.NumberSetting("Refill At",4,1,16,1);private int lastTick=-1;
 public HotbarRefill(){super("HotbarRefill","Refills low hotbar stacks from matching inventory items.",Category.Misc);settings.add(threshold);}
 @Override public void onEnable(){lastTick=-1;}
 @Override public void onUpdate(){Minecraft mc=Minecraft.getMinecraft();if(mc.player==null||mc.world==null||mc.currentScreen!=null||mc.player.openContainer==null||mc.player.openContainer.windowId!=0||lastTick==mc.player.ticksExisted)return;
 for(int h=0;h<9;h++){ItemStack target=mc.player.inventory.getStackInSlot(h);if(target==null||target.func_190926_b()||target.func_190916_E()>threshold.getValue()||!target.isStackable())continue;
 for(int i=9;i<36;i++){ItemStack source=mc.player.inventory.getStackInSlot(i);if(source==null||source.func_190926_b())continue;
 if(ItemStack.areItemsEqual(target,source)&&ItemStack.areItemStackTagsEqual(target,source)){mc.playerController.windowClick(0,9+i,h,ClickType.SWAP,mc.player);lastTick=mc.player.ticksExisted;return;}}}}
}
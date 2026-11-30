package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import net.minecraft.client.Minecraft;import net.minecraft.util.math.RayTraceResult;
/** Selects the strongest hotbar tool for the block under the crosshair. */
public final class AutoTool extends Module{
 public AutoTool(){super("AutoTool","Selects the best hotbar tool for the targeted block.",Category.Misc);}
 @Override public void onUpdate(){Minecraft mc=Minecraft.getMinecraft();if(mc.player==null||mc.world==null||mc.currentScreen!=null||mc.objectMouseOver==null||mc.objectMouseOver.typeOfHit!=RayTraceResult.Type.BLOCK)return;
 float best=mc.player.getHeldItemMainhand().getDestroySpeed(mc.world.getBlockState(mc.objectMouseOver.getBlockPos()));int slotBest=mc.player.inventory.currentItem;
 for(int i=0;i<9;i++){net.minecraft.item.ItemStack s=mc.player.inventory.getStackInSlot(i);if(s==null||s.func_190926_b())continue;float v=s.getDestroySpeed(mc.world.getBlockState(mc.objectMouseOver.getBlockPos()));if(v>best){best=v;slotBest=i;}}
 if(slotBest!=mc.player.inventory.currentItem)mc.player.inventory.currentItem=slotBest;}
}
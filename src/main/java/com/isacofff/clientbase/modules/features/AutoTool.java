package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import net.minecraft.client.Minecraft;import net.minecraft.util.math.RayTraceResult;
/** Selects the strongest hotbar tool for the block under the crosshair. */
public final class AutoTool extends Module{
 public AutoTool(){super("AutoTool","Selects the best hotbar tool for the targeted block.",Category.Misc);}
 @Override public void onUpdate(){Minecraft mc=Minecraft.getMinecraft();if(mc.player==null||mc.world==null||mc.currentScreen!=null||mc.objectMouseOver==null||mc.objectMouseOver.typeOfHit!=RayTraceResult.Type.BLOCK)return;
 net.minecraft.block.state.IBlockState state=mc.world.getBlockState(mc.objectMouseOver.getBlockPos());
 float best=toolSpeed(mc.player.getHeldItemMainhand(),state);int slotBest=mc.player.inventory.currentItem;
 for(int i=0;i<9;i++){net.minecraft.item.ItemStack s=mc.player.inventory.getStackInSlot(i);if(s==null||s.func_190926_b())continue;float v=toolSpeed(s,state);if(v>best){best=v;slotBest=i;}}
 if(slotBest!=mc.player.inventory.currentItem)mc.player.inventory.currentItem=slotBest;}
 private float toolSpeed(net.minecraft.item.ItemStack stack,net.minecraft.block.state.IBlockState state){return stack.getItem() instanceof net.minecraft.item.ItemTool?((net.minecraft.item.ItemTool)stack.getItem()).getStrVsBlock(stack,state):1.0F;}
}
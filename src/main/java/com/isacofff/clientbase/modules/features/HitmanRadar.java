package com.isacofff.clientbase.modules.features;
import java.util.ArrayList;import java.util.List;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;import net.minecraft.entity.Entity;import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;import net.minecraft.item.ItemStack;
/** Eaglercraft port of Havook Hitman Radar. */
public class HitmanRadar extends Module{
 private final Setting.BooleanSetting tracers=new Setting.BooleanSetting("Tracers",true);
 private final Setting.BooleanSetting showInvisible=new Setting.BooleanSetting("Show Invisible Entities",false);
 private final Setting.BooleanSetting cacheNames=new Setting.BooleanSetting("Cache Names",true);
 private final List<String> cachedNames=new ArrayList<String>();
 public HitmanRadar(){super("HitmanRadar","Highlights players carrying swords.",Category.Render);settings.add(tracers);settings.add(showInvisible);settings.add(cacheNames);}
 @Override public void onEnable(){cachedNames.clear();}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;List<Entity> targets=new ArrayList<Entity>();
  for(EntityPlayer p:mc.world.playerEntities){
   if(p==null||p==mc.player||p.isDead||p.getHealth()<0.0F||(p.isInvisible()&&!showInvisible.getValue()))continue;
   boolean sword=p.inventory.hasItemStack(new ItemStack(Items.WOODEN_SWORD))||p.inventory.hasItemStack(new ItemStack(Items.STONE_SWORD))||p.inventory.hasItemStack(new ItemStack(Items.IRON_SWORD))||p.inventory.hasItemStack(new ItemStack(Items.GOLDEN_SWORD))||p.inventory.hasItemStack(new ItemStack(Items.DIAMOND_SWORD));
   if(!sword&&!cachedNames.contains(p.getName()))continue;targets.add(p);if(cacheNames.getValue()&&!cachedNames.contains(p.getName()))cachedNames.add(p.getName());
  }
  HavookRenderUtil.drawEntities(targets,partialTicks,tracers.getValue(),1);
 }
}
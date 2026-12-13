package com.isacofff.clientbase.modules.features;
import java.util.ArrayList;import java.util.List;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;import net.minecraft.entity.Entity;import net.minecraft.entity.item.EntityItem;
/** Eaglercraft port of Havook Item ESP. */
public class ItemESP extends Module{
 private final Setting.BooleanSetting tracers=new Setting.BooleanSetting("Tracers",false);
 private final Setting.BooleanSetting showItemNames=new Setting.BooleanSetting("Show Item Names",true);
 public ItemESP(){super("ItemESP","Highlights nearby items.",Category.Render);settings.add(tracers);settings.add(showItemNames);}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;List<Entity> items=new ArrayList<Entity>();
  for(Entity e:mc.world.loadedEntityList)if(e instanceof EntityItem)items.add(e);
  HavookRenderUtil.drawEntities(items,partialTicks,tracers.getValue(),2);
  if(showItemNames.getValue())for(Entity e:items){EntityItem item=(EntityItem)e;
   double x=e.lastTickPosX+(e.posX-e.lastTickPosX)*partialTicks-mc.getRenderManager().viewerPosX;
   double y=e.lastTickPosY+(e.posY-e.lastTickPosY)*partialTicks-mc.getRenderManager().viewerPosY;
   double z=e.lastTickPosZ+(e.posZ-e.lastTickPosZ)*partialTicks-mc.getRenderManager().viewerPosZ;
   net.minecraft.client.renderer.EntityRenderer.drawNameplate(mc.fontRendererObj,item.getEntityItem().func_190916_E()+"x "+item.getEntityItem().getDisplayName(),(float)x,(float)(y+0.8D),(float)z,0,mc.getRenderManager().playerViewY,mc.getRenderManager().playerViewX,mc.gameSettings.thirdPersonView==2,false);
  }
 }
}
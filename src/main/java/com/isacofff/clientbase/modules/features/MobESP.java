package com.isacofff.clientbase.modules.features;
import java.util.ArrayList;import java.util.List;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;import net.minecraft.entity.Entity;import net.minecraft.entity.EntityLiving;import net.minecraft.entity.passive.EntityAnimal;
/** Eaglercraft port of Havook Mob ESP. */
public class MobESP extends Module{
 private final Setting.BooleanSetting tracers=new Setting.BooleanSetting("Tracers",false);
 private final Setting.BooleanSetting showAnimals=new Setting.BooleanSetting("Show Animals",true);
 private final Setting.BooleanSetting showInvisible=new Setting.BooleanSetting("Show Invisible",true);
 public MobESP(){super("MobESP","Highlights nearby mobs.",Category.Render);settings.add(tracers);settings.add(showAnimals);settings.add(showInvisible);}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;List<Entity> mobs=new ArrayList<Entity>();
  for(Entity e:mc.world.loadedEntityList){if(!(e instanceof EntityLiving)||e.isDead||((EntityLiving)e).getHealth()<0.0F)continue;if(e instanceof EntityAnimal&&!showAnimals.getValue())continue;if(e.isInvisible()&&!showInvisible.getValue())continue;mobs.add(e);}
  HavookRenderUtil.drawEntities(mobs,partialTicks,tracers.getValue(),0);
 }
}
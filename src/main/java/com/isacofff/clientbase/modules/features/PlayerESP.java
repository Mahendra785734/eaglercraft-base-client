package com.isacofff.clientbase.modules.features;
import java.util.ArrayList;
import java.util.List;
import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
/** Eaglercraft port of Havook Player ESP. */
public class PlayerESP extends Module {
 private final Setting.BooleanSetting tracers=new Setting.BooleanSetting("Tracers",true);
 private final Setting.BooleanSetting showInvisible=new Setting.BooleanSetting("Show Invisible",true);
 public PlayerESP(){super("PlayerESP","Highlights nearby players.",Category.Render);settings.add(tracers);settings.add(showInvisible);}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft(); if(mc.world==null||mc.player==null)return;
  List<Entity> targets=new ArrayList<Entity>();
  for(EntityPlayer p:mc.world.playerEntities){if(p==null||p==mc.player||p.isDead||p.getHealth()<0.0F)continue;if(p.isInvisible()&&!showInvisible.getValue())continue;targets.add(p);}
  HavookRenderUtil.drawEntities(targets,partialTicks,tracers.getValue(),1);
 }
}
package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;
import net.minecraft.client.Minecraft;import net.minecraft.client.renderer.EntityRenderer;import net.minecraft.entity.player.EntityPlayer;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
/** Eaglercraft port of Havook Health Tags. */
public class HealthTags extends Module{
 private final Setting.BooleanSetting showSneaking=new Setting.BooleanSetting("Show Sneaking Players",true);
 private final Setting.BooleanSetting upscale=new Setting.BooleanSetting("Upscale Distant Tags",true);
 public HealthTags(){super("HealthTags","Shows player health in name tags.",Category.Render);settings.add(showSneaking);settings.add(upscale);}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;
  for(EntityPlayer p:mc.world.playerEntities){
   if(p==null||p==mc.player||p.isDead||p.getHealth()<0.0F||p.isInvisible())continue;
   double x=p.lastTickPosX+(p.posX-p.lastTickPosX)*partialTicks-mc.getRenderManager().viewerPosX;
   double y=p.lastTickPosY+(p.posY-p.lastTickPosY)*partialTicks-mc.getRenderManager().viewerPosY;
   double z=p.lastTickPosZ+(p.posZ-p.lastTickPosZ)*partialTicks-mc.getRenderManager().viewerPosZ;
   GlStateManager.pushMatrix();GlStateManager.translate(x,y+p.height/1.5D+1.0D,z);
   if(upscale.getValue()){double d=mc.player.getDistance(p.posX,p.posY,p.posZ);double s=Math.max(1.0D,d/6.0D);GlStateManager.scale(s,s,s);}
   int hp=(int)Math.ceil(p.getHealth());String color=hp>12?"§a":hp>6?"§e":"§c";
   EntityRenderer.drawNameplate(mc.fontRendererObj,"§7"+p.getDisplayName().getFormattedText()+" "+color+hp,0,0,0,0,mc.getRenderManager().playerViewY,mc.getRenderManager().playerViewX,mc.gameSettings.thirdPersonView==2,showSneaking.getValue()?false:p.isSneaking());
   GlStateManager.popMatrix();
  }
 }
}
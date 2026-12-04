package com.isacofff.clientbase.modules.features;
import java.util.ArrayList;import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;import net.minecraft.client.Minecraft;import net.minecraft.entity.player.EntityPlayer;
/** Eaglercraft player tracers with head/feet endpoints and distance colors. */
public final class Tracers extends Module{
 private final Setting.NumberSetting distance=new Setting.NumberSetting("Distance",100,10,260,5);
 private final Setting.ModeSetting drawTo=new Setting.ModeSetting("Draw To","Feet","Head","Feet");
 private final Setting.BooleanSetting sync=new Setting.BooleanSetting("Color Sync",true);
 private final Setting.NumberSetting nearR=new Setting.NumberSetting("Near R",255,0,255,1),nearG=new Setting.NumberSetting("Near G",0,0,255,1),nearB=new Setting.NumberSetting("Near B",0,0,255,1);
 private final Setting.NumberSetting midR=new Setting.NumberSetting("Middle R",255,0,255,1),midG=new Setting.NumberSetting("Middle G",255,0,255,1),midB=new Setting.NumberSetting("Middle B",0,0,255,1);
 private final Setting.NumberSetting farR=new Setting.NumberSetting("Far R",0,0,255,1),farG=new Setting.NumberSetting("Far G",255,0,255,1),farB=new Setting.NumberSetting("Far B",0,0,255,1);
 public Tracers(){super("Tracers","Draws lines from the camera to nearby players.",Category.Render);settings.add(distance);settings.add(drawTo);settings.add(sync);settings.add(nearR);settings.add(nearG);settings.add(nearB);settings.add(midR);settings.add(midG);settings.add(midB);settings.add(farR);settings.add(farG);settings.add(farB);}
 @Override public void onRender3D(float pt){Minecraft mc=Minecraft.getMinecraft();if(mc.player==null||mc.world==null||mc.getRenderViewEntity()==null)return;
 for(EntityPlayer p:new ArrayList<EntityPlayer>(mc.world.playerEntities)){if(p==null||p==mc.player||p.isDead)continue;double d=p.getDistance(mc.player.posX,mc.player.posY,mc.player.posZ);if(d>distance.getValue())continue;int rgb;
 if(sync.getValue()){int r=Math.max(0,Math.min(255,(int)(255-Math.min(50,d)*5.1)));rgb=(r<<16)|((255-r)<<8);}
 else if(d<20)rgb=rgb(nearR,nearG,nearB);else if(d<50)rgb=rgb(midR,midG,midB);else rgb=rgb(farR,farG,farB);
 HavookRenderUtil.drawTracer(p,pt,"Head".equals(drawTo.getValue()),rgb);}}
 private int rgb(Setting.NumberSetting r,Setting.NumberSetting g,Setting.NumberSetting b){return (r.getValue().intValue()<<16)|(g.getValue().intValue()<<8)|b.getValue().intValue();}
}
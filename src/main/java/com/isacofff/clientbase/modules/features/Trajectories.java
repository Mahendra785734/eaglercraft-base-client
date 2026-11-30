package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;import net.minecraft.client.renderer.Tessellator;import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;import net.minecraft.entity.EntityLiving;import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;import net.minecraft.util.math.BlockPos;import net.minecraft.util.math.Vec3d;
import net.lax1dude.eaglercraft.opengl.GlStateManager;import net.lax1dude.eaglercraft.opengl.WorldRenderer;
/** Eaglercraft port of Havook projectile trajectory prediction. */
public class Trajectories extends Module{
 public Trajectories(){super("Trajectories","Predicts the flight path of arrows and throwable items.",Category.Render);}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;
  EntityPlayer p=mc.player;ItemStack stack=p.inventory.getCurrentItem();if(stack==null)return;Item item=stack.getItem();
  if(!(item instanceof ItemBow||item instanceof ItemSnowball||item instanceof ItemEgg||item instanceof ItemEnderPearl||item instanceof ItemSplashPotion||item instanceof ItemLingeringPotion||item instanceof ItemFishingRod))return;
  boolean bow=item instanceof ItemBow;double yaw=Math.toRadians(p.rotationYaw),pitch=Math.toRadians(p.rotationPitch);
  double x=p.lastTickPosX+(p.posX-p.lastTickPosX)*partialTicks-Math.cos(yaw)*0.08D;
  double y=p.lastTickPosY+(p.posY-p.lastTickPosY)*partialTicks+p.getEyeHeight()-0.04D;
  double z=p.lastTickPosZ+(p.posZ-p.lastTickPosZ)*partialTicks-Math.sin(yaw)*0.08D;
  double factor=bow?1.0D:0.4D;double mx=-Math.sin(yaw)*Math.cos(pitch)*factor,my=-Math.sin(pitch)*factor,mz=Math.cos(yaw)*Math.cos(pitch)*factor;
  double mag=Math.sqrt(mx*mx+my*my+mz*mz);mx/=mag;my/=mag;mz/=mag;
  if(bow){float power=(72000-p.getItemInUseCount())/20.0F;power=(power*power+power*2.0F)/3.0F;if(power>1.0F||power<=0.1F)power=1.0F;power*=3.0F;mx*=power;my*=power;mz*=power;}else{mx*=1.5D;my*=1.5D;mz*=1.5D;}
  double gravity=bow?0.005D:item instanceof ItemPotion?0.04D:item instanceof ItemFishingRod?0.015D:0.003D;
  double rx=mc.getRenderManager().viewerPosX,ry=mc.getRenderManager().viewerPosY,rz=mc.getRenderManager().viewerPosZ;
  GlStateManager.pushMatrix();GlStateManager.enableBlend();GlStateManager.tryBlendFuncSeparate(770,771,1,0);GlStateManager.disableTexture2D();GlStateManager.disableLighting();GlStateManager.disableDepth();GlStateManager.depthMask(false);
  Tessellator t=Tessellator.getInstance();WorldRenderer w=t.getBuffer();w.begin(3,DefaultVertexFormats.POSITION_COLOR);
  boolean hit=false;
  for(int i=0;i<1000;i++){
   w.pos(x-rx,y-ry,z-rz).color(0.0F,0.9F,0.8F,0.8F).endVertex();
   x+=mx*0.1D;y+=my*0.1D;z+=mz*0.1D;mx*=0.999D;my=my*0.999D-gravity;mz*=0.999D;
   Vec3d pos=new Vec3d(x,y,z);
   if(mc.world.rayTraceBlocks(new Vec3d(p.posX,p.posY+p.getEyeHeight(),p.posZ),pos)!=null){hit=true;break;}
   for(Entity e:mc.world.loadedEntityList)if(e instanceof EntityLiving&&e.getEntityBoundingBox().expand(0.35D,0.35D,0.35D).isVecInside(pos)){hit=true;break;}
   if(hit)break;
   for(EntityPlayer target:mc.world.playerEntities)if(target!=p&&target.getEntityBoundingBox().expand(0.35D,0.35D,0.35D).isVecInside(pos)){hit=true;break;}
   if(hit)break;
  }
  t.draw();GlStateManager.depthMask(true);GlStateManager.enableDepth();GlStateManager.enableLighting();GlStateManager.enableTexture2D();GlStateManager.disableBlend();GlStateManager.color(1,1,1,1);GlStateManager.popMatrix();
 }
}
package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.math.AxisAlignedBB;
/** Eaglercraft port of Havook Chest ESP. */
public class ChestESP extends Module {
 public ChestESP(){super("ChestESP","Highlights nearby chests.",Category.Render);}
 @Override public void onRender3D(float partialTicks){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;
  double rx=mc.getRenderManager().viewerPosX,ry=mc.getRenderManager().viewerPosY,rz=mc.getRenderManager().viewerPosZ;
  for(TileEntity tile:mc.world.loadedTileEntityList){
   if(tile==null||tile.isInvalid())continue;
   if(!(tile instanceof TileEntityChest)&&!(tile instanceof TileEntityEnderChest))continue;
   AxisAlignedBB bb=mc.world.getBlockState(tile.getPos()).getBoundingBox(mc.world,tile.getPos());if(bb==null)continue;bb=bb.offset(tile.getPos());
   if(tile instanceof TileEntityEnderChest)HavookRenderUtil.drawTile(bb,rx,ry,rz,0.0F,1.0F,1.0F);
   else HavookRenderUtil.drawTile(bb,rx,ry,rz,0.0F,1.0F,0.0F);
  }
 }
}
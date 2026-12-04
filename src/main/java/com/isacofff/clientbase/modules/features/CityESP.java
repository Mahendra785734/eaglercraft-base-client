package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;import net.minecraft.client.Minecraft;import net.minecraft.entity.player.EntityPlayer;import net.minecraft.init.Blocks;import net.minecraft.util.math.AxisAlignedBB;import net.minecraft.util.math.BlockPos;
/** Render-only CityESP approximation; no mining, world mutation or packet actions. */
public final class CityESP extends Module{
 private final Setting.NumberSetting range=new Setting.NumberSetting("Range",20,1,30,1);
 public CityESP(){super("CityESP","Highlights obsidian/bedrock beside nearby players (render only).",Category.Render);settings.add(range);}
 @Override public void onRender3D(float pt){Minecraft mc=Minecraft.getMinecraft();if(mc.player==null||mc.world==null)return;double x=mc.getRenderManager().viewerPosX,y=mc.getRenderManager().viewerPosY,z=mc.getRenderManager().viewerPosZ;
 for(EntityPlayer p:mc.world.playerEntities){if(p==null||p==mc.player||p.isDead||p.getDistance(mc.player.posX,mc.player.posY,mc.player.posZ)>range.getValue())continue;BlockPos base=new BlockPos(p.posX,p.posY,p.posZ);BlockPos[] sides={base.north(),base.south(),base.east(),base.west()};
 for(BlockPos pos:sides){if(mc.world.getBlockState(pos).getBlock()!=Blocks.OBSIDIAN&&mc.world.getBlockState(pos).getBlock()!=Blocks.BEDROCK)continue;AxisAlignedBB bb=mc.world.getBlockState(pos).getSelectedBoundingBox(mc.world,pos);if(bb!=null)HavookRenderUtil.drawTile(bb,x,y,z,.65F,.2F,.95F);}}}
}
package com.isacofff.clientbase.modules.features;
import java.util.UUID;
import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.mojang.authlib.GameProfile;
import net.lax1dude.eaglercraft.EaglercraftUUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
/** Spawns a local-only player model for visual testing; it is not sent to the server. */
public final class FakePlayer extends Module {
 private static final int FAKE_ENTITY_ID=-29017;
 private WorldClient spawnedWorld;
 public FakePlayer(){super("FakePlayer","Creates a local-only dummy player for visual testing.",Category.Misc);}
 @Override public void onEnable(){spawnDummy();}
 @Override public void onUpdate(){Minecraft mc=Minecraft.getMinecraft();if(mc.world!=null&&mc.player!=null&&spawnedWorld!=mc.world)spawnDummy();}
 private void spawnDummy(){
  Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null)return;
  removeDummy();
  EntityOtherPlayerMP dummy=new EntityOtherPlayerMP(mc.world,new GameProfile(new EaglercraftUUID(UUID.randomUUID().toString()),"NesyxDummy"));
  dummy.copyLocationAndAnglesFrom(mc.player);dummy.rotationYawHead=mc.player.rotationYawHead;dummy.rotationPitch=mc.player.rotationPitch;
  mc.world.addEntityToWorld(FAKE_ENTITY_ID,dummy);spawnedWorld=mc.world;
 }
 private void removeDummy(){if(spawnedWorld!=null){spawnedWorld.removeEntityFromWorld(FAKE_ENTITY_ID);spawnedWorld=null;}}
 @Override public void onDisable(){removeDummy();}
}
package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;
/** Overrides world fog color and optionally disables fog. */
public final class SkyColor extends Module{
 private final Setting.BooleanSetting fog=new Setting.BooleanSetting("Fog",true);
 private final Setting.NumberSetting red=new Setting.NumberSetting("Red",0,0,255,1),green=new Setting.NumberSetting("Green",255,0,255,1),blue=new Setting.NumberSetting("Blue",0,0,255,1);
 public SkyColor(){super("SkyColor","Changes rendered fog color and can disable fog.",Category.Render);settings.add(fog);settings.add(red);settings.add(green);settings.add(blue);}
 public boolean isFogEnabled(){return fog.getValue();}public float getRed(){return (float)(red.getValue()/255.0D);}public float getGreen(){return (float)(green.getValue()/255.0D);}public float getBlue(){return (float)(blue.getValue()/255.0D);}
}
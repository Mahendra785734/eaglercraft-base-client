package com.isacofff.clientbase.modules.features;
import com.isacofff.clientbase.Category;import com.isacofff.clientbase.modules.Module;import com.isacofff.clientbase.settings.Setting;
/** Local chat presentation only; never alters or resends packets. */
public final class ChatModifier extends Module{
 public final Setting.BooleanSetting timestamps=new Setting.BooleanSetting("Timestamps",true);
 public ChatModifier(){super("ChatModifier","Adds local timestamps to displayed chat messages.",Category.Misc);settings.add(timestamps);}
}
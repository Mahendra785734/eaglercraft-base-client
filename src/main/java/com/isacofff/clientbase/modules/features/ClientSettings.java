package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;

/** Global appearance options used by the Nesyx ClickGUI. */
public class ClientSettings extends Module {
    public static final Setting.ModeSetting THEME =
            new Setting.ModeSetting("Color Theme", "Glass", "Glass", "Midnight", "Ocean", "Sunset", "Black", "White", "Transparent Black", "Transparent White", "Custom", "Red", "Green", "Blue", "Purple", "Rainbow", "Chroma");
    public static final Setting.NumberSetting CUSTOM_RED = new Setting.NumberSetting("Custom Red", 112, 0, 255, 1);
    public static final Setting.NumberSetting CUSTOM_GREEN = new Setting.NumberSetting("Custom Green", 225, 0, 255, 1);
    public static final Setting.NumberSetting CUSTOM_BLUE = new Setting.NumberSetting("Custom Blue", 209, 0, 255, 1);
    public static final Setting.NumberSetting PANEL_OPACITY = new Setting.NumberSetting("Panel Opacity", 88, 20, 100, 1);
    public static final Setting.NumberSetting CHROMA_SPEED = new Setting.NumberSetting("Chroma Speed", 50, 5, 200, 5);

    public static final Setting.ModeSetting GUI_STYLE =
            new Setting.ModeSetting("GUI Style", "ClickGUI", "ClickGUI", "Vanilla", "Search", "Split", "Tabs", "List");
    public static final Setting.ModeSetting LAYOUT =
            new Setting.ModeSetting("Module Row Style", "Lines", "Lines", "Cards", "Compact");

    public ClientSettings() {
        super("Client Settings", "Change the Nesyx GUI theme and module layout.", Category.Client);
        settings.add(THEME);
        settings.add(CUSTOM_RED);
        settings.add(CUSTOM_GREEN);
        settings.add(CUSTOM_BLUE);
        settings.add(PANEL_OPACITY);
        settings.add(CHROMA_SPEED);
        settings.add(GUI_STYLE);
        settings.add(LAYOUT);
    }
}

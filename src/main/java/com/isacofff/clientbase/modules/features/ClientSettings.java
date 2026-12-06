package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;

/** Global appearance options used by the Nesyx ClickGUI. */
public class ClientSettings extends Module {
    public static final Setting.ModeSetting THEME =
            new Setting.ModeSetting("Color Theme", "Glass", "Glass", "Midnight", "Ocean", "Sunset", "Black", "White", "Red", "Green", "Blue", "Purple", "Rainbow");
    public static final Setting.ModeSetting GUI_STYLE =
            new Setting.ModeSetting("GUI Style", "ClickGUI", "ClickGUI", "Vanilla", "Search", "Split", "Tabs", "List");
    public static final Setting.ModeSetting LAYOUT =
            new Setting.ModeSetting("Module Row Style", "Lines", "Lines", "Cards", "Compact");

    public ClientSettings() {
        super("Client Settings", "Change the Nesyx GUI theme and module layout.", Category.Client);
        settings.add(THEME);
        settings.add(GUI_STYLE);
        settings.add(LAYOUT);
    }
}

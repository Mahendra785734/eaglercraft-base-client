package com.isacofff.clientbase.modules.features;

import com.isacofff.clientbase.Category;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.settings.Setting;

/** Global appearance options used by the Nesyx ClickGUI. */
public class ClientSettings extends Module {
    public static final Setting.ModeSetting THEME =
            new Setting.ModeSetting("Color Theme", "Glass", "Glass", "Midnight", "Ocean", "Sunset");
    public static final Setting.ModeSetting LAYOUT =
            new Setting.ModeSetting("GUI Layout", "Lines", "Lines", "Cards", "Compact");

    public ClientSettings() {
        super("Client Settings", "Change the Nesyx GUI theme and module layout.", Category.Client);
        settings.add(THEME);
        settings.add(LAYOUT);
    }
}

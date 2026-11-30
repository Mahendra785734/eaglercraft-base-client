package com.isacofff.clientbase.modules;

import com.isacofff.clientbase.settings.Setting;
import com.isacofff.clientbase.Category;

import java.util.ArrayList;

public abstract class Module {

    private String name;
    private Category category;
    private boolean enabled;
    private int keybind = 0;
    private boolean favorite = false;

    public boolean open = false;

    public ArrayList<Setting<?>> settings = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public String getName() {return this.name;
    }

    public Category getCategory() { return category; }

    public boolean isEnabled() { return enabled; }

    public int getKeybind() { return keybind; }

    public boolean isFavorite() { return favorite; }

    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public void setKeybind(int keybind) { this.keybind = keybind; }

    public void toggle() {
        this.enabled = !this.enabled;
        if (this.enabled) onEnable();
        else onDisable();

    }



    public ArrayList<Setting<?>> getSettings() {
        return settings;
    }

    public String description = "";



    public String getDescription() {
        return this.description;
    }

    public Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onUpdate() {}
    public void onRender3D(float partialTicks) {}

}

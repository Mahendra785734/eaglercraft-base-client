package net.minecraft.client.gui;

import com.isacofff.clientbase.Client;
import com.isacofff.clientbase.modules.Module;
import com.isacofff.clientbase.modules.features.ClientSettings;
import com.isacofff.clientbase.settings.Setting;
import com.isacofff.clientbase.settings.Setting.BooleanSetting;
import com.isacofff.clientbase.settings.Setting.ModeSetting;
import com.isacofff.clientbase.settings.Setting.NumberSetting;
import com.isacofff.clientbase.Category;
import net.lax1dude.eaglercraft.Keyboard;
import net.lax1dude.eaglercraft.KeyboardConstants;
import net.lax1dude.eaglercraft.Mouse;
import java.io.IOException;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;
import net.minecraft.client.gui.HudEditorScreen;
import net.lax1dude.eaglercraft.profile.GuiScreenEditProfile;
import java.util.ArrayList;

public class ClickGuiScreen extends GuiScreen {

    private static final int PANEL_BG = 0xE6121722;
    private static final int PANEL_OUTLINE = 0xFF5B8DEF;
    private static final int MODULE_ENABLED = 0xFF254D67;
    private static final int MODULE_DISABLED = 0xD91C2638;
    private static final int TEXT_COLOR = 0xFFF2F5FF;
    private static final int ACCENT_COLOR = 0xFF70E1D1;
    private static final int PURPLE_ACCENT = 0xFFB78CFF;
    private static final int PINK_ACCENT = 0xFFFF7AA8;
    private static final int PANEL_MOVE_SPEED = 15;
    private static final int SLIDER_BG = 0xFF414B59;
    private static final int SLIDER_FILL = 0xFF70E1D1;
    private static final int SLIDER_KNOB = -1;

    private final ArrayList<Panel> panels = new ArrayList<>();
    private Module listeningForKeybind = null;
    private String searchText = "";
    private boolean searchFocused = false;
    private Category selectedCategory = null;
    private boolean favoritesOnly = false;
    private static final String[] SIDEBAR_ITEMS = {"Home", "Favorites", "Combat", "Movement", "Player", "Render", "World", "Misc"};
    private static final String[] QUICK_ACTION_ICONS = {"⚒", "♟", "☑"};

    private ArrayList<Module> getVisibleModules(Category category) {
        ArrayList<Module> visible = new ArrayList<>();
        String query = searchText.trim().toLowerCase();
        for (Module module : Client.INSTANCE.manager.getModules()) {
            if (favoritesOnly && !module.isFavorite()) continue;
            if (category != null && module.getCategory() != category) continue;
            if (query.isEmpty() || module.getName().toLowerCase().contains(query)
                    || module.getDescription().toLowerCase().contains(query)) {
                visible.add(module);
            }
        }
        return visible;
    }


    private String getGuiStyle() {
        return ClientSettings.GUI_STYLE.getValue();
    }

    private boolean usesTopTabs() {
        return "Tabs".equals(getGuiStyle()) || "Vanilla".equals(getGuiStyle()) || "List".equals(getGuiStyle());
    }

    private boolean isSplitStyle() {
        return "Split".equals(getGuiStyle());
    }

    private boolean isListStyle() {
        return "List".equals(getGuiStyle());
    }

    private int getPrimaryTextColor() {
        return "White".equals(ClientSettings.THEME.getValue()) ? 0xFF20242A : TEXT_COLOR;
    }

    private int getMutedTextColor() {
        return "White".equals(ClientSettings.THEME.getValue()) ? 0xFF59616B : 0xFFD1D7E0;
    }

    private int getPanelX() {
        return usesTopTabs() || isListStyle() ? 14 : 124;
    }

    private int getPanelY() {
        return usesTopTabs() ? 66 : 38;
    }

    private int getPanelWidth() {
        int available = ClickGuiScreen.this.width - getPanelX() - 14;
        if (isSplitStyle()) available = (available - 12) / 2;
        return Math.max(108, available);
    }

    private int getClientColor() {
        String theme = ClientSettings.THEME.getValue();
        double t = System.currentTimeMillis() / (double)Math.max(5, ClientSettings.CHROMA_SPEED.getValue().intValue() * 17);
        if ("Red".equals(theme)) return 0xFFFF5364;
        if ("Green".equals(theme)) return 0xFF55E39A;
        if ("Blue".equals(theme)) return 0xFF55B8FF;
        if ("Purple".equals(theme)) return 0xFFB68CFF;
        if ("Custom".equals(theme)) return 0xFF000000 | (ClientSettings.CUSTOM_RED.getValue().intValue() << 16) | (ClientSettings.CUSTOM_GREEN.getValue().intValue() << 8) | ClientSettings.CUSTOM_BLUE.getValue().intValue();
        if ("Rainbow".equals(theme) || "Chroma".equals(theme)) {
            int r = (int)(128 + 127 * Math.sin(t));
            int g = (int)(128 + 127 * Math.sin(t + 2.094));
            int b = (int)(128 + 127 * Math.sin(t + 4.188));
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        return getAccentColor();
    }

    private int getAccentColor() {
        if ("Vanilla".equals(getGuiStyle())) return 0xFFE8E8E8;
        String theme = ClientSettings.THEME.getValue();
        if ("Red".equals(theme)) return getClientColor();
        if ("Green".equals(theme)) return getClientColor();
        if ("Blue".equals(theme)) return getClientColor();
        if ("Purple".equals(theme)) return getClientColor();
        if ("Rainbow".equals(theme)) return getClientColor();
        if ("Black".equals(theme) || "Transparent Black".equals(theme)) return 0xFFF4F4F4;
        if ("White".equals(theme) || "Transparent White".equals(theme)) return 0xFF252A31;
        double phase = System.currentTimeMillis() / 900.0D;
        int pulse = (int)(Math.sin(phase) * 18.0D);
        if ("Ocean".equals(theme)) return 0xFF000000 | (Math.min(255, 60 + pulse) << 16) | (Math.min(255, 190 + pulse) << 8) | Math.min(255, 232 + pulse / 2);
        if ("Sunset".equals(theme)) return 0xFF000000 | (Math.min(255, 255 + pulse / 3) << 16) | (Math.min(255, 106 + pulse) << 8) | Math.min(255, 32 + pulse / 2);
        if ("Midnight".equals(theme)) {
            int shift = (int)((Math.sin(phase * 0.7D) + 1.0D) * 18.0D);
            return 0xFF000000 | (181 + shift << 16) | (156 + shift / 2 << 8) | 0xFF;
        }
        int wave = (int)((Math.sin(phase * 0.8D) + 1.0D) * 0.5D * 255.0D);
        int red = 80 + wave / 7;
        int green = 205 - wave / 5;
        int blue = 220 + wave / 7;
        return 0xFF000000 | (red << 16) | (green << 8) | Math.min(255, blue);
    }

    private int getOutlineColor() {
        if ("Vanilla".equals(getGuiStyle())) return 0xFFBDBDBD;
        if ("Black".equals(ClientSettings.THEME.getValue())) return 0xFFE7E7E7;
        if ("White".equals(ClientSettings.THEME.getValue())) return 0xFF343A42;
        if ("Glass".equals(ClientSettings.THEME.getValue())) {
            int alpha = 150 + (int)((Math.sin(System.currentTimeMillis() / 420.0D) + 1.0D) * 42.0D);
            return (alpha << 24) | 0x00FFFFFF;
        }
        return getAccentColor();
    }

    private int getShimmerOffset(int width) {
        if (width <= 0) return 0;
        return (int)((System.currentTimeMillis() / 12L) % (width + 32)) - 32;
    }

    private int getPanelColor() {
        if ("Vanilla".equals(getGuiStyle())) return 0xFF3B3B3B;
        if ("Black".equals(ClientSettings.THEME.getValue()) || "Transparent Black".equals(ClientSettings.THEME.getValue())) return withOpacity(0x000000, 0.90D);
        if ("White".equals(ClientSettings.THEME.getValue()) || "Transparent White".equals(ClientSettings.THEME.getValue())) return withOpacity(0xFFFFFF, 0.90D);
        if ("Glass".equals(ClientSettings.THEME.getValue())) return withOpacity(0x1B2635, 0.66D);
        if ("Custom".equals(ClientSettings.THEME.getValue()) || "Chroma".equals(ClientSettings.THEME.getValue())) return withOpacity(getClientColor() & 0x00FFFFFF, 0.22D);
        if ("Ocean".equals(ClientSettings.THEME.getValue())) return 0xE6102635;
        if ("Sunset".equals(ClientSettings.THEME.getValue())) return 0xE9281C2B;
        return withOpacity(0x121722, 0.88D);
    }

    private int withOpacity(int rgb, double base) {
        double setting = ClientSettings.PANEL_OPACITY.getValue() / 100.0D;
        int alpha = (int)(255.0D * Math.max(0.05D, Math.min(1.0D, base * setting)));
        return (alpha << 24) | (rgb & 0x00FFFFFF);
    }

    private int getEnabledColor() {
        if ("Vanilla".equals(getGuiStyle())) return 0xFF686868;
        if ("Black".equals(ClientSettings.THEME.getValue()) || "Transparent Black".equals(ClientSettings.THEME.getValue())) return 0xFF343434;
        if ("White".equals(ClientSettings.THEME.getValue()) || "Transparent White".equals(ClientSettings.THEME.getValue())) return 0xFFD1D4D8;
        if ("Ocean".equals(ClientSettings.THEME.getValue())) return 0xC52A6577;
        if ("Sunset".equals(ClientSettings.THEME.getValue())) return 0xC56B3C55;
        if ("Midnight".equals(ClientSettings.THEME.getValue())) return 0xC5423B68;
        return 0xB52A5960;
    }

    private int getRowColor() {
        if ("Vanilla".equals(getGuiStyle())) return 0xFF505050;
        if ("Black".equals(ClientSettings.THEME.getValue()) || "Transparent Black".equals(ClientSettings.THEME.getValue())) return 0xFF19191C;
        if ("White".equals(ClientSettings.THEME.getValue()) || "Transparent White".equals(ClientSettings.THEME.getValue())) return 0xFFE4E6E9;
        return "Glass".equals(ClientSettings.THEME.getValue()) ? 0x704D6174 : ("Custom".equals(ClientSettings.THEME.getValue()) || "Chroma".equals(ClientSettings.THEME.getValue())) ? withOpacity(getClientColor() & 0x00FFFFFF, 0.20D) : 0xD91C2638;
    }

    private int getSliderBgColor() {
        if ("Black".equals(ClientSettings.THEME.getValue())) return 0xFF55555A;
        if ("White".equals(ClientSettings.THEME.getValue())) return 0xFFB9BEC5;
        return "Glass".equals(ClientSettings.THEME.getValue()) ? 0x806B7D8E : 0xFF414B59;
    }

    public ClickGuiScreen() {
        panels.add(new Panel(selectedCategory, getPanelX(), getPanelY()));
    }



    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        for (Panel panel : panels) {
            panel.mouseDragged(mouseX, mouseY, clickedMouseButton);
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }


    @Override
    public void updateScreen() {

        int movex = 0;
        int movey = 0;

        if (Keyboard.isKeyDown(KeyboardConstants.KEY_UP))
            movey = - PANEL_MOVE_SPEED;
        if (Keyboard.isKeyDown(KeyboardConstants.KEY_DOWN))
            movey =  PANEL_MOVE_SPEED;
        if (Keyboard.isKeyDown(KeyboardConstants.KEY_LEFT))
            movex = - PANEL_MOVE_SPEED;
        if (Keyboard.isKeyDown(KeyboardConstants.KEY_RIGHT))
            movex =  PANEL_MOVE_SPEED;

        if (movex != 0 || movey != 0) {
            for (Panel panel : panels) {
                panel.x += movex;
                panel.y += movey;
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            int mouseX = Mouse.getX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getY() * this.height / this.mc.displayHeight - 1;
            for (Panel panel : panels) {
                if (mouseX >= panel.x && mouseX <= panel.x + panel.width
                        && mouseY >= panel.y + panel.height && mouseY <= this.height - 24) {
                    panel.scroll(wheel);
                }
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {

        this.drawDefaultBackground();
        boolean topTabs = usesTopTabs();
        if (topTabs) {
            int barColor = "White".equals(ClientSettings.THEME.getValue()) ? 0xFFE2E4E7 : 0xE90D121B;
            drawRect(0, 0, this.width, 63, barColor);
            drawRect(0, 62, this.width, 64, getAccentColor());
            fontRendererObj.drawString("NESYX", 12, 10, getClientColor());
            fontRendererObj.drawString("CLICKGUI", 58, 10, getMutedTextColor());
            String[] tabLabels = {"Home", "Fav", "Combat", "Move", "Player", "Render", "World", "Misc"};
            int quickStartX = this.width - 88;
            int tabWidth = Math.max(40, (quickStartX - 12) / tabLabels.length);
            for (int i = 0; i < tabLabels.length; i++) {
                int tx = 12 + i * tabWidth;
                boolean active = (i == 0 && selectedCategory == null && !favoritesOnly)
                        || (i == 1 && favoritesOnly)
                        || (i == 2 && selectedCategory == Category.Combat)
                        || (i == 3 && selectedCategory == Category.Movement)
                        || (i == 4 && selectedCategory == Category.Player)
                        || (i == 5 && selectedCategory == Category.Render)
                        || (i == 6 && selectedCategory == Category.World)
                        || (i == 7 && selectedCategory == Category.Misc);
                if (active) drawRect(tx - 3, 31, tx + tabWidth - 4, 57, "Vanilla".equals(getGuiStyle()) ? 0xFF666666 : 0xFF263448);
                fontRendererObj.drawString(fontRendererObj.trimStringToWidth(tabLabels[i], tabWidth - 7), tx, 40,
                        active ? getAccentColor() : getMutedTextColor());
            }
            drawQuickActionButtons(quickStartX, 31, 24, 26);
        } else {
            int sideColor = "White".equals(ClientSettings.THEME.getValue()) ? 0xFFF0F1F3 : 0xD90D121B;
            drawRect(0, 0, 112, this.height, sideColor);
            drawRect(110, 0, 112, this.height, getAccentColor());
            if ("Glass".equals(ClientSettings.THEME.getValue())) {
                int glowY = (int)((System.currentTimeMillis() / 9L) % (this.height + 48)) - 48;
                drawRect(6, glowY, 105, glowY + 18, 0x20FFFFFF);
            }
            fontRendererObj.drawString("NESYX", 12, 12, getClientColor());
            fontRendererObj.drawString("GLASS EDITION", 12, 23, getMutedTextColor());
            for (int i = 0; i < SIDEBAR_ITEMS.length; i++) {
                int sy = 42 + i * 21;
                boolean active = (i == 0 && selectedCategory == null && !favoritesOnly)
                        || (i == 1 && favoritesOnly)
                        || (i == 2 && selectedCategory == Category.Combat)
                        || (i == 3 && selectedCategory == Category.Movement)
                        || (i == 4 && selectedCategory == Category.Player)
                        || (i == 5 && selectedCategory == Category.Render)
                        || (i == 6 && selectedCategory == Category.HUD)
                        || (i == 7 && selectedCategory == Category.World)
                        || (i == 8 && selectedCategory == Category.Misc)
                        || (i == 9 && selectedCategory == Category.Client);
                if (active) drawRect(6, sy - 3, 105, sy + 16, "White".equals(ClientSettings.THEME.getValue()) ? 0xFFD4D7DC : 0xFF263448);
                fontRendererObj.drawString(SIDEBAR_ITEMS[i], 13, sy, active ? getAccentColor() : (i == 1 ? PURPLE_ACCENT : getMutedTextColor()));
            }
            drawQuickActionButtons(7, this.height - 34, 30, 24);
        }
        drawRect(this.width - 78, 8, this.width - 8, 27, 0xFFB88A3B);
        drawRect(this.width - 77, 9, this.width - 9, 26, 0xF0121722);
        fontRendererObj.drawString("COSMETICS", this.width - 72, 14, 0xFFFFC45C);

        int searchBaseX = topTabs ? 14 : 124;
        int desiredSearchWidth = "Search".equals(getGuiStyle()) ? 390 : 260;
        int searchWidth = Math.min(desiredSearchWidth, this.width - searchBaseX - 28);
        int searchX = searchBaseX + Math.max(0, (this.width - searchBaseX - searchWidth) / 2);
        drawRect(searchX - 1, 8, searchX + searchWidth + 1, 27, getOutlineColor());
        drawRect(searchX, 9, searchX + searchWidth, 26, "White".equals(ClientSettings.THEME.getValue()) ? 0xFFF8F9FA : 0xF0121722);
        String searchLabel = searchText.isEmpty() ? "Search modules..." : searchText;
        fontRendererObj.drawString((searchFocused ? "> " : "") + searchLabel + (searchFocused ? "_" : ""), searchX + 7, 14,
                searchText.isEmpty() ? getMutedTextColor() : getAccentColor());

        for (Panel panel : panels) {
            panel.draw(mouseX, mouseY);
        }
        if (isSplitStyle()) drawSplitOverview();

        super.drawScreen(mouseX, mouseY, partialTicks);

        if (listeningForKeybind != null) {
            drawRect(6, 6, this.width - 6, 20, 0xD910141C);
            fontRendererObj.drawString("PRESS A KEY FOR " + listeningForKeybind.getName() + "  |  ESC CANCEL  |  BACKSPACE CLEAR", 12, 10, ACCENT_COLOR);
        }

        String descriptionn = null;

        for (int panelSize = panels.size() - 1; panelSize >= 0; panelSize--) {
            String description = panels.get(panelSize).getHoveredDescription(mouseX, mouseY);
            if (description != null) {
                descriptionn = description;
                break;
            }
        }

        if (descriptionn != null) {
            drawDescription(descriptionn, mouseX, mouseY);
        }
    }

    private void drawSplitOverview() {
        if (panels.isEmpty()) return;
        Panel panel = panels.get(0);
        int x = panel.x + panel.width + 12;
        int y = panel.y;
        int w = Math.max(108, this.width - x - 14);
        int h = Math.min(this.height - y - 8, 220);
        drawRect(x, y, x + w, y + h, getPanelColor());
        drawOutline(x, y, x + w, y + h, getOutlineColor());
        fontRendererObj.drawString("CATEGORY OVERVIEW", x + 8, y + 8, getPrimaryTextColor());
        String categoryName = selectedCategory == null ? (favoritesOnly ? "Favorites" : "All modules") : selectedCategory.name();
        fontRendererObj.drawString("View: " + categoryName, x + 8, y + 28, getMutedTextColor());
        ArrayList<Module> visible = getVisibleModules(selectedCategory);
        int enabled = 0;
        int favorite = 0;
        for (Module module : visible) {
            if (module.isEnabled()) enabled++;
            if (module.isFavorite()) favorite++;
        }
        fontRendererObj.drawString("Modules: " + visible.size(), x + 8, y + 50, getPrimaryTextColor());
        fontRendererObj.drawString("Enabled: " + enabled, x + 8, y + 68, getMutedTextColor());
        fontRendererObj.drawString("Favorites: " + favorite, x + 8, y + 86, getMutedTextColor());
        drawRect(x + 8, y + 108, x + w - 8, y + 109, getOutlineColor());
        fontRendererObj.drawString("Click a module row to toggle it.", x + 8, y + 122, getMutedTextColor());
        fontRendererObj.drawString("Use the + icon for settings.", x + 8, y + 140, getMutedTextColor());
        fontRendererObj.drawString("Right-click panel title to collapse.", x + 8, y + 158, getMutedTextColor());
    }

    private void drawQuickActionButtons(int x, int y, int buttonWidth, int buttonHeight) {
        for (int i = 0; i < QUICK_ACTION_ICONS.length; i++) {
            int bx = x + i * (buttonWidth + 3);
            boolean hovered = mouseXWithin(bx, y, buttonWidth, buttonHeight);
            drawRect(bx, y, bx + buttonWidth, y + buttonHeight, hovered ? getEnabledColor() : getRowColor());
            drawOutline(bx, y, bx + buttonWidth, y + buttonHeight, getOutlineColor());
            String icon = QUICK_ACTION_ICONS[i];
            int textWidth = fontRendererObj.getStringWidth(icon);
            fontRendererObj.drawString(icon, bx + (buttonWidth - textWidth) / 2, y + (buttonHeight - 8) / 2, getPrimaryTextColor());
        }
    }

    private boolean mouseXWithin(int x, int y, int w, int h) {
        int mx = Mouse.getX() * this.width / this.mc.displayWidth;
        int my = this.height - Mouse.getY() * this.height / this.mc.displayHeight - 1;
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private void handleQuickAction(int index) {
        searchFocused = false;
        if (index == 0) {
            favoritesOnly = false;
            selectedCategory = Category.Client;
        } else if (index == 1) {
            mc.displayGuiScreen(new HudEditorScreen());
            return;
        } else {
            favoritesOnly = false;
            selectedCategory = Category.HUD;
        }
        panels.get(0).category = selectedCategory;
        panels.get(0).x = getPanelX();
        panels.get(0).y = getPanelY();
        panels.get(0).scrollOffset = 0;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {

        boolean topTabs = usesTopTabs();
        int searchBaseX = topTabs ? 14 : 124;
        int desiredSearchWidth = "Search".equals(getGuiStyle()) ? 390 : 260;
        int searchWidth = Math.min(desiredSearchWidth, this.width - searchBaseX - 28);
        int searchX = searchBaseX + Math.max(0, (this.width - searchBaseX - searchWidth) / 2);
        if (mouseButton == 0 && topTabs && mouseY >= 31 && mouseY <= 59) {
            int quickStartX = this.width - 88;
            if (mouseX >= quickStartX && mouseX <= this.width - 12) {
                int action = (mouseX - quickStartX) / 27;
                if (action >= 0 && action < 3) handleQuickAction(action);
                return;
            }
            int tabWidth = Math.max(40, (quickStartX - 12) / SIDEBAR_ITEMS.length);
            int item = (mouseX - 12) / tabWidth;
            if (item >= 0 && item < SIDEBAR_ITEMS.length) {
                favoritesOnly = item == 1;
                selectedCategory = item <= 1 ? null : item == 2 ? Category.Combat : item == 3 ? Category.Movement
                        : item == 4 ? Category.Player : item == 5 ? Category.Render
                        : item == 6 ? Category.World : Category.Misc;
                panels.get(0).category = selectedCategory;
                panels.get(0).x = getPanelX();
                panels.get(0).y = getPanelY();
                panels.get(0).scrollOffset = 0;
            }
            return;
        }
        if (mouseButton == 0 && !topTabs && mouseX >= 7 && mouseX <= 105 && mouseY >= this.height - 34 && mouseY <= this.height - 10) {
            int action = (mouseX - 7) / 33;
            if (action >= 0 && action < 3) handleQuickAction(action);
            return;
        }
        if (mouseButton == 0 && !topTabs && mouseX >= 0 && mouseX <= 112 && mouseY >= 39 && mouseY <= 42 + SIDEBAR_ITEMS.length * 21) {
            int item = (mouseY - 39) / 21;
            if (item >= 0 && item < SIDEBAR_ITEMS.length) {
                favoritesOnly = item == 1;
                selectedCategory = item <= 1 ? null : item == 2 ? Category.Combat : item == 3 ? Category.Movement
                        : item == 4 ? Category.Player : item == 5 ? Category.Render
                        : item == 6 ? Category.World : Category.Misc;
                panels.get(0).category = selectedCategory;
                panels.get(0).x = getPanelX();
                panels.get(0).y = getPanelY();
                panels.get(0).scrollOffset = 0;
            }
            return;
        }
        if (mouseButton == 0 && mouseY >= 8 && mouseY <= 27 && mouseX >= searchX && mouseX <= searchX + searchWidth) {
            searchFocused = true;
            return;
        }
        if (mouseButton == 0 && mouseY >= 8 && mouseY <= 27 && mouseX >= this.width - 78 && mouseX <= this.width - 8) {
            searchFocused = false;
            mc.displayGuiScreen(new GuiScreenEditProfile(this));
            return;
        }
        searchFocused = false;

        if (mouseButton == 0 || mouseButton == 1) {
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 0.65F));
        }

for (Panel panel : panels) {
            panel.mouseClicked(mouseX, mouseY, mouseButton);
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (listeningForKeybind != null) {
            if (keyCode == KeyboardConstants.KEY_ESCAPE) {
                listeningForKeybind = null;
            } else {
                listeningForKeybind.setKeybind((keyCode == 14 || keyCode == 211) ? 0 : keyCode);
                listeningForKeybind = null;
            }
            return;
        }
        if (searchFocused) {
            if (keyCode == KeyboardConstants.KEY_ESCAPE) { searchFocused = false; return; }
            if (keyCode == 14) {
                if (!searchText.isEmpty()) searchText = searchText.substring(0, searchText.length() - 1);
                return;
            }
            if (typedChar >= 32 && typedChar <= 126 && searchText.length() < 32) searchText += typedChar;
            return;
        }
        if (keyCode == KeyboardConstants.KEY_ESCAPE || keyCode == 54) {
            Module clickGui = Client.INSTANCE.manager.getModuleByName("ClickGUI");
            if (clickGui != null && clickGui.isEnabled()) {
                clickGui.toggle();
            } else {
                mc.displayGuiScreen(null);
            }
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    public void drawDescription(String text, int mouseX, int mouseY) {

        int padding = 5;
        int textWidth = fontRendererObj.getStringWidth(text);
        int boxX = mouseX + 8;
        int boxY = mouseY + 8;

        drawRect(boxX, boxY, boxX + textWidth + padding * 2, boxY + 12 + padding, 0x90000000);
        fontRendererObj.drawString(text, boxX + padding, boxY + padding, getPrimaryTextColor());
    }

    private void drawOutline(int x1, int y1, int x2, int y2, int color) {
        drawRect(x1, y1, x2, y1 + 1, color);
        drawRect(x1, y2 - 1, x2, y2, color);
        drawRect(x1, y1, x1 + 1, y2, color);
        drawRect(x2 - 1, y1, x2, y2, color);
    }


    public class Panel {
        public Category category;
        public int x, y, width = 108, height = 18;
        public boolean dragging = false;
        public int dragX, dragY;
        public boolean open = true;
        private NumberSetting draggingSlider = null;
        private int sliderX = 0;
        private int sliderWidth = 0;
        private int scrollOffset = 0;
        private String hoveredAnimationKey = "";
        private float hoverAmount = 0.0F;
        private long lastClickTime = 0L;
        private int lastClickY = -1;
        private String lastGuiStyle = getGuiStyle();
        public Panel(Category category, int x, int y) {
            this.category = category;
            this.x = x;
            this.y = y;
            if (!lastGuiStyle.equals(getGuiStyle())) {
                this.x = getPanelX();
                this.y = getPanelY();
                lastGuiStyle = getGuiStyle();
            }
            this.width = getPanelWidth();
        }

        private boolean hasSettings(Module module) {
            return module.getSettings() != null && !module.getSettings().isEmpty();
        }

        public String getHoveredDescription(int mouseX, int mouseY) {
            if (!open || mouseY > ClickGuiScreen.this.height - 8) return null;
            clampScrollOffset();

            int offset = height - scrollOffset;

            for (Module module : getVisibleModules(category)) {

                if (isHover(mouseX, mouseY, x, y + offset, width, 14)) {
                    return module.getDescription();
                }
                offset += 14;

                if (module.open) {
                    if (isHover(mouseX, mouseY, x, y + offset, width, 14)) return "Keybind - click to change";
                    offset += 14;
                    if (hasSettings(module)) {
                        for (Setting<?> setting : module.getSettings()) {
                            if (isHover(mouseX, mouseY, x, y + offset, width, 14)) return setting.getName();
                            offset += 14;
                        }
                    }
                }
            }

            return null;
        }

        public void draw(int mouseX, int mouseY) {
            clampScrollOffset();
            long now = System.currentTimeMillis();
            String nextHoveredKey = "";
            int hoverScanOffset = height - scrollOffset;
            for (Module candidate : getVisibleModules(category)) {
                if (isHover(mouseX, mouseY, x, y + hoverScanOffset, width, 14)) {
                    nextHoveredKey = candidate.getName();
                    break;
                }
                hoverScanOffset += 14;
                if (candidate.open) {
                    hoverScanOffset += 14;
                    if (hasSettings(candidate)) hoverScanOffset += candidate.getSettings().size() * 14;
                }
            }
            if (!nextHoveredKey.equals(hoveredAnimationKey)) hoveredAnimationKey = nextHoveredKey;
            float hoverTarget = hoveredAnimationKey.isEmpty() ? 0.0F : 1.0F;
            hoverAmount += (hoverTarget - hoverAmount) * 0.28F;
            if (Math.abs(hoverTarget - hoverAmount) < 0.015F) hoverAmount = hoverTarget;
            this.width = Math.max(108, ClickGuiScreen.this.width - 138);

            if (!Mouse.isButtonDown(0)) {
                dragging = false;
                draggingSlider = null;
            }
            if (dragging) {
                this.x = mouseX - dragX;
                this.y = mouseY - dragY;
            }

            if (open) {
                drawOutline(x, y, x + width, y + getTotalHeight(), getOutlineColor());
            } else {
                drawOutline(x, y, x + width, y + height, getOutlineColor());
            }

            drawRect(x, y, x + width, y + height, getPanelColor());
            if ("Glass".equals(ClientSettings.THEME.getValue())) {
                int shimmerX = x + getShimmerOffset(width);
                drawRect(shimmerX, y + 1, shimmerX + 18, y + height - 1, 0x24FFFFFF);
                drawRect(x + 1, y + height - 2, x + width - 1, y + height - 1, getOutlineColor());
            }

            fontRendererObj.drawString(category == null ? (favoritesOnly ? "FAVORITES" : "HOME") : category.name(), x + 4, y + 4, getPrimaryTextColor());

            if (open) {

                int offset = height - scrollOffset;
                int visibleBottom = ClickGuiScreen.this.height - 8;

                for (Module module : getVisibleModules(category)) {
                    int rowY = y + offset;
                    if (rowY + 14 >= y + height && rowY + 14 <= visibleBottom) {
                        drawRect(x, rowY, x + width, rowY + 14, module.isEnabled() ? getEnabledColor() : getRowColor());
                        if (module.getName().equals(hoveredAnimationKey) && hoverAmount > 0.01F) {
                            int alpha = Math.min(105, (int)(hoverAmount * 105.0F));
                            drawRect(x, rowY, x + width, rowY + 14, (alpha << 24) | (getAccentColor() & 0x00FFFFFF));
                            int slide = (int)((1.0F - hoverAmount) * 8.0F);
                            drawRect(x + slide, rowY + 1, x + slide + 2, rowY + 13, getAccentColor());
                        }
                        if (now - lastClickTime < 260L && lastClickY == rowY) {
                            int alpha = (int)(150.0F * (1.0F - (now - lastClickTime) / 260.0F));
                            drawOutline(x + 1, rowY + 1, x + width - 1, rowY + 13,
                                    (Math.max(0, alpha) << 24) | (getAccentColor() & 0x00FFFFFF));
                        }
                        if ("Cards".equals(ClientSettings.LAYOUT.getValue())) drawRect(x + 2, rowY + 1, x + width - 2, rowY + 13, module.isEnabled() ? getEnabledColor() : getRowColor());
                        drawRect(x + width - 31, rowY + 2, x + width - 17, rowY + 12, module.isFavorite() ? 0xFF493B68 : getRowColor());
                        fontRendererObj.drawString(module.isFavorite() ? "★" : "☆", x + width - 29, rowY + 3, module.isFavorite() ? PINK_ACCENT : 0xFF9AA8BD);
                        drawRect(x + width - 14, rowY + 2, x + width - 3, rowY + 12, getRowColor());
                        String symbol = module.open ? "-" : "+";
                        fontRendererObj.drawString(symbol, x + width - 11, rowY + 3, ACCENT_COLOR);
                        fontRendererObj.drawString(module.getName(), x + 5, rowY + 4, getPrimaryTextColor());
                        if (module.isEnabled()) {
                            if ("Lines".equals(ClientSettings.LAYOUT.getValue())) drawRect(x, rowY + 13, x + width, rowY + 14, getAccentColor());
                            else if ("Cards".equals(ClientSettings.LAYOUT.getValue())) drawOutline(x + 1, rowY + 1, x + width - 1, rowY + 13, getAccentColor());
                            else drawRect(x, rowY, x + 2, rowY + 14, getAccentColor());
                        }
                    }
                    offset += 14;

                    if (module.open) {
                        int bindY = y + offset;
                        if (bindY + 14 >= y + height && bindY + 14 <= visibleBottom) {
                            drawRect(x, bindY, x + width, bindY + 14, getRowColor());
                            String bindText = listeningForKeybind == module ? "Press a key..." :
                                "Keybind: " + (module.getKeybind() == 0 ? "None" : Keyboard.getKeyName(module.getKeybind()));
                            fontRendererObj.drawString(fontRendererObj.trimStringToWidth(bindText, width - 8), x + 4, bindY + 4,
                                listeningForKeybind == module ? getAccentColor() : getMutedTextColor());
                        }
                        offset += 14;
                    }

                    if (module.open && hasSettings(module)) {
                        for (Setting<?> setting : module.getSettings()) {
                            int settingY = y + offset;
                            if (settingY + 14 >= y + height && settingY + 14 <= visibleBottom) {
                                drawRect(x, settingY, x + width, settingY + 14, getRowColor());
                                drawSetting(setting, x, settingY);
                            }
                            offset += 14;
                        }
                    }
                }
            }
        }

        private void drawSetting(Setting<?> s, int x, int y) {

            if (s instanceof BooleanSetting bs) {
                String label = bs.getName();
                fontRendererObj.drawString(fontRendererObj.trimStringToWidth(label, width - 48), x + 7, y + 4, getPrimaryTextColor());
                drawRect(x + width - 39, y + 3, x + width - 8, y + 11, bs.getValue() ? 0xFF247D70 : 0xFF465268);
                fontRendererObj.drawString(bs.getValue() ? "ON" : "OFF", x + width - 33, y + 4, bs.getValue() ? getAccentColor() : getMutedTextColor());
                return;
            }

            if (s instanceof ModeSetting ms) {
                fontRendererObj.drawString(fontRendererObj.trimStringToWidth(ms.getName(), width / 2), x + 7, y + 4, getPrimaryTextColor());
                String value = "‹ " + ms.getValue() + " ›";
                fontRendererObj.drawString(fontRendererObj.trimStringToWidth(value, width / 2 - 10), x + width - fontRendererObj.getStringWidth(value) - 7, y + 4, PURPLE_ACCENT);
                return;
            }

            if (s instanceof NumberSetting number) {
                drawRect(x, y, x + width, y + 14, MODULE_DISABLED);
                String label = number.getName() + "  " + number.getValue();
                fontRendererObj.drawString(fontRendererObj.trimStringToWidth(label, width - 14), x + 7, y + 3, getPrimaryTextColor());
                int barX = x + 4;
                int barY = y + 12;
                int barW = width - 8;
                int barH = 2;
                drawRect(barX, barY, barX + barW, barY + barH, getSliderBgColor());
                double percent = (number.getValue() - number.getMin()) / (number.getMax() - number.getMin());
                int fillW = (int)(percent * barW);
                drawRect(barX, barY, barX + fillW, barY + barH, getAccentColor());
                int knobX = barX + fillW;
                drawRect(knobX - 1, barY, knobX + 1, barY + barH, SLIDER_KNOB);
            }
        }

        public void mouseDragged(int mouseX, int mouseY, int mouseButton) {
            if (draggingSlider != null && mouseButton == 0) {
                double percent = (mouseX - sliderX) / (double) sliderWidth;
                percent = Math.max(0.0, Math.min(1.0, percent));
                double rawValue = draggingSlider.getMin() + percent * (draggingSlider.getMax() - draggingSlider.getMin());
                double increment = draggingSlider.getIncrement();
                if (increment > 0) {
                    double steps = (rawValue - draggingSlider.getMin()) / increment;
                    double snapped = draggingSlider.getMin() + Math.round(steps) * increment;
                    snapped = Math.round(snapped * 10000.0) / 10000.0;
                    snapped = Math.max(draggingSlider.getMin(), Math.min(draggingSlider.getMax(), snapped));
                    draggingSlider.setValue(snapped);
                } else {
                    draggingSlider.setValue(Math.max(draggingSlider.getMin(), Math.min(draggingSlider.getMax(), rawValue)));
                }
            }

            if (dragging && mouseButton == 0) {
                this.x = mouseX - dragX;
                this.y = mouseY - dragY;
            }
        }

        public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
            if (isHover(mouseX, mouseY, x, y, width, height)) {

                if (mouseButton == 0) {
                    dragging = true;
                    dragX = mouseX - x;
                    dragY = mouseY - y;
                }

                if (mouseButton == 1) {
                    dragging = false;
                    open = !open;
                }

                return;
            }

            if (mouseY > ClickGuiScreen.this.height - 8) return;

            if (open) {

                int offset = height - scrollOffset;

                for (Module module : getVisibleModules(category)) {

                    if (isHover(mouseX, mouseY, x, y + offset, width, 14)) {

                        if (mouseButton == 0 && mouseX >= x + width - 33 && mouseX <= x + width - 15) {
                            lastClickTime = System.currentTimeMillis(); lastClickY = y + offset;
                            module.setFavorite(!module.isFavorite());
                            return;
                        }
                        if (mouseButton == 0 && mouseX >= x + width - 14) {
                            lastClickTime = System.currentTimeMillis(); lastClickY = y + offset;
                            module.open = !module.open;
                            return;
                        }
                        if (mouseButton == 0) { lastClickTime = System.currentTimeMillis(); lastClickY = y + offset; module.toggle(); }

                        return;
                    }

                    offset += 14;

                    if (module.open) {
                        if (isHover(mouseX, mouseY, x, y + offset, width, 14)) {
                            if (mouseButton == 0) listeningForKeybind = module;
                            return;
                        }
                        offset += 14;
                    }

                    if (module.open && hasSettings(module)) {
                        for (Setting<?> setting : module.getSettings()) {

                            if (isHover(mouseX, mouseY, x, y + offset, width, 14)) {

                                if (setting instanceof BooleanSetting && mouseButton == 0) {
                                    lastClickTime = System.currentTimeMillis(); lastClickY = y + offset;
                                    ((BooleanSetting) setting).toggle();
                                }

                                if (setting instanceof ModeSetting && mouseButton == 0) {
                                    lastClickTime = System.currentTimeMillis(); lastClickY = y + offset;
                                    ((ModeSetting) setting).cycle();
                                }

                                if (setting instanceof NumberSetting && mouseButton == 0) {
                                    draggingSlider = (NumberSetting) setting;
                                    sliderX = x;
                                    sliderWidth = width;
                                    double snapped = getSnapped(mouseX);
                                    draggingSlider.setValue(snapped);
                                }

                                return;
                            }

                            offset += 14;
                        }
                    }
                }
            }
        }

        private double getSnapped(int mouseX) {
            double percent = (mouseX - x) / (double) width;
            percent = Math.max(0.0, Math.min(1.0, percent));
            double rawValue = draggingSlider.getMin() + percent * (draggingSlider.getMax() - draggingSlider.getMin());
            double increment = draggingSlider.getIncrement();
            double steps = (rawValue - draggingSlider.getMin()) / increment;
            double snapped = draggingSlider.getMin() + Math.round(steps) * increment;
            snapped = Math.round(snapped * 10000.0) / 10000.0;
            snapped = Math.max(draggingSlider.getMin(), Math.min(draggingSlider.getMax(), snapped));
            return snapped;
        }

        private boolean isHover(int mx, int my, int x, int y, int w, int h) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }

        private int getContentHeight() {
            int total = height;
            for (Module module : getVisibleModules(category)) {
                total += 14;
                if (module.open) total += 14 + (hasSettings(module) ? module.getSettings().size() * 14 : 0);
            }
            return total;
        }

        private int getMaxScroll() {
            int available = Math.max(0, ClickGuiScreen.this.height - 8 - y);
            return Math.max(0, getContentHeight() - available);
        }

        private void clampScrollOffset() {
            scrollOffset = Math.max(0, Math.min(getMaxScroll(), scrollOffset));
        }

        public void scroll(int wheel) {
            if (!open || wheel == 0) return;
            scrollOffset = Math.max(0, Math.min(getMaxScroll(), scrollOffset + (wheel > 0 ? -28 : 28)));
        }

        private int getTotalHeight() {
            clampScrollOffset();
            return Math.min(getContentHeight(), Math.max(height, ClickGuiScreen.this.height - 8 - y));
        }
    }

}


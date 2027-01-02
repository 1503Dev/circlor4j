package dev1503.circlor4j.ui.clickgui;

import com.mojang.blaze3d.platform.InputConstants;
import dev1503.circlor4j.ModStatic;
import dev1503.circlor4j.client.config.ClientSettings;
import dev1503.circlor4j.client.config.ModStorage;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.client.module.modules.ClickGuiModule;
import dev1503.circlor4j.client.update.UpdateChecker;
import dev1503.circlor4j.i18n.I18n;
import dev1503.circlor4j.ui.StatusManager;
import dev1503.circlor4j.ui.component.BlockList;
import dev1503.circlor4j.ui.component.Button;
import dev1503.circlor4j.ui.component.CategoryWindow;
import dev1503.circlor4j.ui.component.ColorList;
import dev1503.circlor4j.ui.component.ColorPicker;
import dev1503.circlor4j.ui.component.ContextMenu;
import dev1503.circlor4j.ui.component.Dropdown;
import dev1503.circlor4j.ui.component.KeyBindPanel;
import dev1503.circlor4j.ui.component.Slider;
import dev1503.circlor4j.ui.component.TextButton;
import dev1503.circlor4j.ui.component.UiText;
import dev1503.circlor4j.ui.font.UiFont;
import dev1503.circlor4j.ui.hud.HudEditorScreen;
import dev1503.circlor4j.ui.hud.HudManager;
import dev1503.circlor4j.ui.screen.SystemFilePicker;
import java.awt.Desktop;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ClickGuiScreen extends Screen {
	private static final int TAB_TOP = 0;
	private static final int TAB_HEIGHT = 14;
	private static final int TAB_GAP = 0;
	private static final int TAB_PAD_X = 12;
	private static final int TAB_LINE_HEIGHT = 1;
	private static final int LIST_TOP = TAB_TOP + TAB_HEIGHT + 8;
	private static final ModuleCategory[] DEFAULT_CATEGORY_ORDER = {
		ModuleCategory.MOVEMENT,
		ModuleCategory.PLAYER,
		ModuleCategory.RENDER,
		ModuleCategory.COMBAT,
		ModuleCategory.MISC,
		ModuleCategory.HUD
	};

	private static final int TAB_HIGHLIGHT = 0xFF2697F3;
	private static final int TAB_TEXT_IDLE = 0xFFAAAAAA;
	private static final int TAB_TEXT_HOVER = 0xFFDDDDDD;

	private final List<CategoryWindow> windows = new ArrayList<>();
	private KeyBindPanel keyBindPanel = new KeyBindPanel(this);
	private final Button loadConfig = new TextButton("", 0, 0, 64, 12, () -> this.chooseConfig(false));
	private final Button saveConfig = new TextButton("", 0, 0, 64, 12, () -> this.chooseConfig(true));
	private final ContextMenu languageMenu = new ContextMenu();
	private final Button languageButton = new TextButton("", 0, 0, 64, 12, this::openLanguageMenu);
	private final ContextMenu fontMenu = new ContextMenu();
	private final Button fontButton = new TextButton("", 0, 0, 64, 12, this::openFontMenu);
	private final Button editHudButton = new TextButton("", 0, 0, 64, 12, () -> this.minecraft.gui.setScreen(new HudEditorScreen()));
	private ColorPicker backgroundPicker;
	private Tab activeTab = Tab.MODULES;
	private Dropdown activeMenu;
	private ColorPicker activePicker;
	private BlockList activeBlockList;
	private ColorList activeColorList;
	private String renderedLang;
	private int lastMouseX;
	private int lastMouseY;
	private Button updateButton;

	public ClickGuiScreen() {
		super(Component.literal("Circlor4J ClickGUI"));
	}

	@Override
	protected void init() {
		super.init();
		this.buildWindows(ModStorage.loadLayout());
		this.createSettingsPicker();
		this.updateButton = new TextButton(
			I18n.t("clickgui.update_available", "New version is ready"),
			0,
			0,
			10,
			10,
			this::openUpdateUrl
		);
	}

	/** Rebuilds all category windows (re-resolving localisation) when the language changes. */
	private void rebuildWindows() {
		Map<String, ModStorage.WindowLayout> current = new HashMap<>();
		for (CategoryWindow window : this.windows) {
			current.put(
				window.getCategory().name(),
				new ModStorage.WindowLayout(
					window.getX(),
					window.getY(),
					window.getWidth(),
					window.getContentHeight(),
					window.isCollapsed(),
					window.getExpandedPaths()
				)
			);
		}
		StatusManager.getInstance().clearWidgets();
		this.activeMenu = null;
		this.activePicker = null;
		this.activeBlockList = null;
		this.activeColorList = null;
		this.buildWindows(current);
	}

	private void buildWindows(Map<String, ModStorage.WindowLayout> layout) {
		this.windows.clear();
		ModuleCategory[] categories = DEFAULT_CATEGORY_ORDER;
		int startX = 10;
		int startY = TAB_TOP + TAB_HEIGHT + 6;
		for (int i = 0; i < categories.length; i++) {
			ModuleCategory category = categories[i];
			ModStorage.WindowLayout saved = layout != null ? layout.get(category.name()) : null;
			int windowX = saved != null ? saved.x() : startX + i * (CategoryWindow.WIDTH + 6);
			int windowY = saved != null ? saved.y() : startY;
			CategoryWindow window = new CategoryWindow(StatusManager.getInstance(), category, windowX, windowY);
			if (saved != null) {
				window.setSize(saved.width(), saved.height());
				window.setCollapsed(saved.collapsed());
				window.setExpandedPaths(saved.expanded());
			}
			window.setScreenSize(this.width, this.height);
			window.setMinY(TAB_TOP + TAB_HEIGHT);
			window.clampToScreen();
			this.windows.add(window);
		}
	}

	@Override
	protected void repositionElements() {
		// Keep window positions when the window is resized.
	}

	@Override
	public void removed() {
		super.removed();
		ClickGuiModule.setClosing(true);
		try {
			StatusManager.getInstance().setValue(ClickGuiModule.ID + "/enabled", 0.0);
		} finally {
			ClickGuiModule.setClosing(false);
		}
		StatusManager.getInstance().clearWidgets();
		this.saveLayout();
		StatusManager.getInstance().save();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		graphics.fill(0, 0, this.width, this.height, ClientSettings.backgroundColor());
	}

	private enum Tab {
		MODULES("clickgui.tab.modules", "Modules"),
		SETTINGS("clickgui.tab.settings", "Settings"),
		KEYBINDS("ui.keybinds.name", "Keybinds");

		private final String key;
		private final String fallback;

		Tab(String key, String fallback) {
			this.key = key;
			this.fallback = fallback;
		}

		String label() {
			return I18n.t(this.key, this.fallback);
		}
	}

	private static final Tab[] TABS = Tab.values();

	private int tabWidth() {
		int longest = 0;
		for (Tab tab : TABS) {
			longest = Math.max(longest, UiText.scaledWidth(this.font, tab.label()));
		}
		return longest + TAB_PAD_X * 2;
	}

	private int tabX(Tab tab, int width) {
		int total = width * TABS.length + TAB_GAP * (TABS.length - 1);
		return (this.width - total) / 2 + tab.ordinal() * (width + TAB_GAP);
	}

	private void renderTabbar(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int width = this.tabWidth();
		for (Tab tab : TABS) {
			this.renderTab(graphics, tab.label(), this.tabX(tab, width), width, mouseX, mouseY, this.activeTab == tab);
		}
	}

	private void renderTab(GuiGraphicsExtractor graphics, String label, int x, int w, int mouseX, int mouseY, boolean active) {
		boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= TAB_TOP && mouseY < TAB_TOP + TAB_HEIGHT;
		int textColor = active ? TAB_HIGHLIGHT : (hovered ? TAB_TEXT_HOVER : TAB_TEXT_IDLE);
		int textX = x + w / 2 - UiText.scaledWidth(this.font, label) / 2;
		UiText.scaledText(graphics, this.font, label, textX, UiText.centerY(TAB_TOP, TAB_HEIGHT), textColor);
		if (active) {
			graphics.fill(x, TAB_TOP + TAB_HEIGHT - TAB_LINE_HEIGHT, x + w, TAB_TOP + TAB_HEIGHT, TAB_HIGHLIGHT);
		}
	}

	private void setTab(Tab tab) {
		if (this.activeTab == tab) {
			return;
		}
		if (this.activeTab == Tab.MODULES) {
			for (CategoryWindow window : this.windows) {
				window.mouseReleased();
				window.closeMenus();
			}
			this.activeMenu = null;
			this.activePicker = null;
			this.activeBlockList = null;
			this.activeColorList = null;
		}
		this.keyBindPanel.closeMenu();
		this.languageMenu.close();
		this.fontMenu.close();
		this.backgroundPicker.closeWindow();
		this.activeTab = tab;
	}

	private void saveLayout() {
		Map<String, ModStorage.WindowLayout> layout = new HashMap<>();
		for (CategoryWindow window : this.windows) {
			layout.put(
				window.getCategory().name(),
				new ModStorage.WindowLayout(
					window.getX(),
					window.getY(),
					window.getWidth(),
					window.getContentHeight(),
					window.isCollapsed(),
					window.getExpandedPaths()
				)
			);
		}
		ModStorage.saveLayout(layout);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		this.lastMouseX = mouseX;
		this.lastMouseY = mouseY;
		if (this.renderedLang != null && !this.renderedLang.equals(I18n.lang)) {
			this.rebuildWindows();
			this.createSettingsPicker();
			this.keyBindPanel = new KeyBindPanel(this);
		}
		this.renderedLang = I18n.lang;

		switch (this.activeTab) {
			case MODULES -> this.renderModulesTab(graphics, mouseX, mouseY);
			case SETTINGS -> this.renderSettings(graphics, mouseX, mouseY);
			case KEYBINDS -> this.keyBindPanel.render(graphics, this.font, this.width, this.height, LIST_TOP, mouseX, mouseY);
		}

		this.renderTabbar(graphics, mouseX, mouseY);

		String version = ModStatic.VERSION;
		String versionText = "Circlor4J v" + version;
		int versionWidth = UiText.scaledWidth(this.font, versionText);
		UiText.scaledText(graphics, this.font, versionText, this.width / 2 - versionWidth / 2, this.height - 16, 0xFFAAAAAA);

		String updateText = I18n.t("clickgui.update_available", "New version is ready");
		int textW = UiFont.width(updateText);
		int textH = UiFont.lineHeight();
		int padding = 2;
		int boxW = textW + padding * 2;
		int boxH = textH + padding * 2;
		int boxX = this.width - boxW - 4;
		int boxY = this.height - boxH - 6;
		this.updateButton.setPosition(boxX, boxY);
		this.updateButton.setSize(boxW, boxH);
		if (UpdateChecker.hasUpdate()) {
			this.updateButton.render(graphics, this.font, mouseX, mouseY);
		}
	}

	private void chooseConfig(boolean save) {
		StatusManager status = StatusManager.getInstance();
		SystemFilePicker.show(status.activeFile(), save, file -> {
			if (save) {
				return status.saveAs(file);
			}
			if (!status.loadFrom(file)) {
				return false;
			}
			ClientSettings.rememberProfile(file);
			HudManager.syncAll(status);
			this.rebuildWindows();
			this.renderedLang = I18n.lang;
			this.keyBindPanel = new KeyBindPanel(this);
			return true;
		});
	}

	private int settingsLeft() {
		return Math.max(10, (this.width - 340) / 2);
	}

	private void createSettingsPicker() {
		this.backgroundPicker = new ColorPicker("clickgui/background/color",
			I18n.t("module.clickgui.background.color.name", "Background"), ClientSettings::backgroundColor,
			ClientSettings::setBackgroundColor, 0, 0, 0, 18);
	}

	private void openLanguageMenu() {
		for (String language : ClientSettings.LANGUAGES) {
			this.languageMenu.add(I18n.tIn(language, "language.name"), () -> ClientSettings.setLanguage(language));
		}
		this.languageMenu.open(this.languageButton.getX(), this.languageButton.getY() + this.languageButton.getHeight(),
			ClientSettings.LANGUAGES.indexOf(I18n.lang));
	}

	private void openFontMenu() {
		this.fontMenu.close();
		for (String font : ClientSettings.FONTS) {
			this.fontMenu.add(I18n.t("font." + font, font), () -> ClientSettings.setFont(font));
		}
		this.fontMenu.open(this.fontButton.getX(), this.fontButton.getY() + this.fontButton.getHeight(),
			ClientSettings.FONTS.indexOf(ClientSettings.font()));
	}

	private String fontLabel(String font) {
		return I18n.t("font." + font, font);
	}

	private void layoutConfigButtons() {
		int x = this.width - this.settingsLeft() - this.loadConfig.getWidth() - 5;
		this.loadConfig.setPosition(x, LIST_TOP + 4);
		this.saveConfig.setPosition(x, LIST_TOP + 18);
		this.languageButton.setPosition(x, LIST_TOP + 41);
		this.fontButton.setPosition(x, LIST_TOP + 85);
		this.editHudButton.setPosition(x, LIST_TOP + 106);
		int left = this.settingsLeft();
		this.backgroundPicker.setPosition(left, LIST_TOP + 61);
		this.backgroundPicker.setWidth(this.width - 2 * left);
	}

	private void renderSettings(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		this.layoutConfigButtons();
		int left = this.settingsLeft();
		graphics.fill(left, LIST_TOP, this.width - left, LIST_TOP + 34, 0x8B101010);
		int available = this.loadConfig.getX() - left - 12;
		String title = I18n.t("clickgui.settings.module_config", "Module configuration file");
		String filename = StatusManager.getInstance().activeFile().getFileName().toString();
		UiText.scaledText(graphics, this.font, UiText.fit(this.font, title, available), left + 6, LIST_TOP + 8, 0xFFFFFFFF);
		UiText.scaledText(graphics, this.font, UiText.fit(this.font, filename, available), left + 6, LIST_TOP + 20, 0xFFAAAAAA);
		this.loadConfig.setLabel(I18n.t("ui.keybinds.load", "Load"));
		this.saveConfig.setLabel(I18n.t("ui.keybinds.save_as", "Save As"));
		this.loadConfig.render(graphics, this.font, mouseX, mouseY);
		this.saveConfig.render(graphics, this.font, mouseX, mouseY);
		graphics.fill(left, LIST_TOP + 38, this.width - left, LIST_TOP + 56, 0x8B101010);
		UiText.scaledText(graphics, this.font, I18n.t("module.language.name", "Language"), left + 6,
			UiText.centerY(LIST_TOP + 38, 18), 0xFFFFFFFF);
		this.languageButton.setLabel(I18n.tIn(I18n.lang, "language.name"));
		this.languageButton.render(graphics, this.font, mouseX, mouseY);
		graphics.fill(left, LIST_TOP + 61, this.width - left, LIST_TOP + 79, 0x8B101010);
		this.backgroundPicker.renderRow(graphics, this.font, mouseX, mouseY, 6, 0xFFFFFFFF);
		this.backgroundPicker.renderWindow(graphics, this.font, mouseX, mouseY);
		graphics.fill(left, LIST_TOP + 82, this.width - left, LIST_TOP + 100, 0x8B101010);
		UiText.scaledText(graphics, this.font, I18n.t("clickgui.settings.font", "Font"), left + 6,
			UiText.centerY(LIST_TOP + 82, 18), 0xFFFFFFFF);
		this.fontButton.setLabel(this.fontLabel(ClientSettings.font()));
		this.fontButton.render(graphics, this.font, mouseX, mouseY);
		graphics.fill(left, LIST_TOP + 103, this.width - left, LIST_TOP + 121, 0x8B101010);
		UiText.scaledText(graphics, this.font, I18n.t("clickgui.settings.edit_hud", "Edit HUD"), left + 6,
			UiText.centerY(LIST_TOP + 103, 18), 0xFFFFFFFF);
		this.editHudButton.setLabel(I18n.t("clickgui.settings.edit_hud", "Edit HUD"));
		this.editHudButton.render(graphics, this.font, mouseX, mouseY);
		this.languageMenu.render(graphics, this.font, mouseX, mouseY);
		this.fontMenu.render(graphics, this.font, mouseX, mouseY);
	}

	private void renderModulesTab(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		this.activeMenu = this.findOpenDropdown();
		this.activePicker = this.findOpenColorPicker();
		this.activeBlockList = this.findOpenBlockList();
		this.activeColorList = this.findOpenColorList();
		boolean menuCovers = this.activeMenu != null && this.activeMenu.containsMenu(this.font, mouseX, mouseY);
		boolean pickerCovers = this.activePicker != null && this.activePicker.containsWindow(mouseX, mouseY);
		boolean blockListCovers = this.activeBlockList != null && this.activeBlockList.containsWindow(mouseX, mouseY);
		boolean colorListCovers = this.activeColorList != null && this.activeColorList.containsWindow(mouseX, mouseY);
		boolean popupCovers = menuCovers || pickerCovers || blockListCovers || colorListCovers;
		for (CategoryWindow window : this.windows) {
			window.setScreenSize(this.width, this.height);
			window.clampToScreen();
			window.setSuppressHover(popupCovers);
			window.render(graphics, this.font, mouseX, mouseY);
		}
		if (this.activeMenu != null) {
			this.activeMenu.renderMenu(graphics, this.font, mouseX, mouseY);
		}
		if (this.activePicker != null) {
			this.activePicker.renderWindow(graphics, this.font, mouseX, mouseY);
		}
		if (this.activeBlockList != null) {
			this.activeBlockList.renderWindow(graphics, this.font, mouseX, mouseY);
		}
		if (this.activeColorList != null) {
			this.activeColorList.renderWindow(graphics, this.font, mouseX, mouseY);
		}

		if (!popupCovers) {
			for (int i = this.windows.size() - 1; i >= 0; i--) {
				String description = this.windows.get(i).getHoveredDescription(mouseX, mouseY);
				if (description != null) {
					UiText.scaledText(graphics, this.font, description, 2, this.height - 10, 0xFFAAAAAA);
					break;
				}
			}
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int mx = (int) event.x();
		int my = (int) event.y();
		if (this.updateButton != null && UpdateChecker.hasUpdate() && this.updateButton.mouseClicked(event)) {
			return true;
		}
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && my >= TAB_TOP && my < TAB_TOP + TAB_HEIGHT) {
			int width = this.tabWidth();
			for (Tab tab : TABS) {
				int x = this.tabX(tab, width);
				if (mx >= x && mx < x + width) {
					this.setTab(tab);
					return true;
				}
			}
		}
		if (this.activeTab == Tab.SETTINGS) {
			this.layoutConfigButtons();
			if (this.languageMenu.isOpen()) {
				this.languageMenu.mouseClicked(event);
				this.languageMenu.close();
				return true;
			}
			if (this.fontMenu.isOpen()) {
				this.fontMenu.mouseClicked(event);
				this.fontMenu.close();
				return true;
			}
			if (this.backgroundPicker.isWindowOpen()) {
				if (this.backgroundPicker.mouseClickedWindow(event, this.font)) {
					return true;
				}
				this.backgroundPicker.closeWindow();
				if (this.backgroundPicker.isRow(mx, my)) {
					return true;
				}
			}
			return this.loadConfig.mouseClicked(event) || this.saveConfig.mouseClicked(event)
				|| this.languageButton.mouseClicked(event) || this.backgroundPicker.mouseClickedRow(event)
				|| this.fontButton.mouseClicked(event) || this.editHudButton.mouseClicked(event);
		}
		if (this.activeTab == Tab.KEYBINDS) {
			return this.keyBindPanel.mouseClicked(event, this.width, this.height, LIST_TOP);
		}
		if (this.activePicker != null) {
			if (this.activePicker.mouseClickedWindow(event, this.font)) {
				this.activePicker = this.activePicker.isWindowOpen() ? this.activePicker : null;
				return true;
			}
			if (this.activePicker.isRow(mx, my)) {
				this.activePicker.closeWindow();
				this.activePicker = null;
				return true;
			}
			this.activePicker.closeWindow();
			this.activePicker = null;
		}
		if (this.activeMenu != null) {
			if (this.activeMenu.mouseClickedMenu(event, this.font)) {
				this.activeMenu = null;
				return true;
			}
			if (this.activeMenu.isRow(mx, my)) {
				this.activeMenu.closeMenu();
				this.activeMenu = null;
				return true;
			}
			this.activeMenu.closeMenu();
			this.activeMenu = null;
		}
		if (this.activeBlockList != null) {
			if (this.activeBlockList.isContextMenuOpen()) {
				this.activeBlockList.contextMenuClicked(event);
				return true;
			}
			if (this.activeBlockList.mouseClickedWindow(event, this.font)) {
				this.activeBlockList = this.activeBlockList.isWindowOpen() ? this.activeBlockList : null;
				return true;
			}
			if (this.activeBlockList.isRow(mx, my)) {
				this.activeBlockList.closeWindow();
				this.activeBlockList = null;
				return true;
			}
			this.activeBlockList.closeWindow();
			this.activeBlockList = null;
		}
		if (this.activeColorList != null) {
			if (this.activeColorList.isContextMenuOpen()) {
				this.activeColorList.contextMenuClicked(event);
				return true;
			}
			if (this.activeColorList.mouseClickedWindow(event, this.font)) {
				this.activeColorList = this.activeColorList.isWindowOpen() ? this.activeColorList : null;
				return true;
			}
			if (this.activeColorList.isRow(mx, my)) {
				this.activeColorList.closeWindow();
				this.activeColorList = null;
				return true;
			}
			this.activeColorList.closeWindow();
			this.activeColorList = null;
		}
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			if (this.windows.get(i).mouseClicked(event)) {
				this.activeMenu = this.findOpenDropdown();
				this.activePicker = this.findOpenColorPicker();
				this.activeBlockList = this.findOpenBlockList();
				this.activeColorList = this.findOpenColorList();
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	private Dropdown findOpenDropdown() {
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			Dropdown dropdown = this.windows.get(i).findOpenDropdown();
			if (dropdown != null) {
				return dropdown;
			}
		}
		return null;
	}

	private ColorPicker findOpenColorPicker() {
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			ColorPicker picker = this.windows.get(i).findOpenColorPicker();
			if (picker != null) {
				return picker;
			}
		}
		return null;
	}

	/**
	 * Whether the block-list add-id field is focused right now. While it is, raw key input belongs
	 * to the field, so module keybinds must not fire (the default Y bind would close this screen).
	 */
	public static boolean isBlockListInputFocused() {
		if (Minecraft.getInstance().gui.screen() instanceof ClickGuiScreen screen) {
			return screen.activeBlockList != null && screen.activeBlockList.isInputActive();
		}
		return false;
	}

	private BlockList findOpenBlockList() {
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			BlockList blockList = this.windows.get(i).findOpenBlockList();
			if (blockList != null) {
				return blockList;
			}
		}
		return null;
	}

	private ColorList findOpenColorList() {
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			ColorList colorList = this.windows.get(i).findOpenColorList();
			if (colorList != null) {
				return colorList;
			}
		}
		return null;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (this.activeTab == Tab.SETTINGS) {
			return this.backgroundPicker.mouseDraggedWindow((int) event.x(), (int) event.y());
		}
		if (this.activeTab != Tab.MODULES) {
			return false;
		}
		if (this.activePicker != null && this.activePicker.mouseDraggedWindow((int) event.x(), (int) event.y())) {
			return true;
		}
		if (this.activeColorList != null && this.activeColorList.mouseDraggedWindow((int) event.x(), (int) event.y())) {
			return true;
		}
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			if (this.windows.get(i).mouseDragged(event)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.activeTab == Tab.SETTINGS) {
			return this.backgroundPicker.mouseReleasedWindow();
		}
		if (this.activeTab != Tab.MODULES) {
			return false;
		}
		if (this.activePicker != null) {
			this.activePicker.mouseReleasedWindow();
		}
		if (this.activeColorList != null) {
			this.activeColorList.mouseReleasedWindow();
		}
		for (CategoryWindow window : this.windows) {
			window.mouseReleased();
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		int mx = (int) x;
		int my = (int) y;
		if (this.activeTab == Tab.SETTINGS) {
			return false;
		}
		if (this.activeTab == Tab.KEYBINDS) {
			this.keyBindPanel.mouseScrolled(scrollY, this.width, this.height, LIST_TOP);
			return true;
		}
		if (this.activeBlockList != null && this.activeBlockList.containsWindow(mx, my)) {
			this.activeBlockList.mouseScrolled(mx, my, scrollY);
			return true;
		}
		if (this.activeColorList != null && this.activeColorList.containsWindow(mx, my)) {
			this.activeColorList.mouseScrolled(mx, my, scrollY);
			return true;
		}
		for (int i = this.windows.size() - 1; i >= 0; i--) {
			if (this.windows.get(i).mouseScrolled(mx, my, scrollY)) {
				return true;
			}
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.activeTab == Tab.SETTINGS) {
			if (event.isEscape() && (this.languageMenu.isOpen() || this.fontMenu.isOpen() || this.backgroundPicker.isWindowOpen())) {
				this.languageMenu.close();
				this.fontMenu.close();
				this.backgroundPicker.closeWindow();
				return true;
			}
			return super.keyPressed(event);
		}
		if (this.activeTab == Tab.KEYBINDS) {
			return this.keyBindPanel.keyPressed(event) || super.keyPressed(event);
		}
		if (this.activeBlockList != null && this.activeBlockList.isInputActive()) {
			return this.activeBlockList.keyPressed(event);
		}
		if (event.isLeft() || event.isRight()) {
			for (int i = this.windows.size() - 1; i >= 0; i--) {
				Slider slider = this.windows.get(i).getHoveredSlider(this.lastMouseX, this.lastMouseY);
				if (slider != null) {
					slider.stepBy(event.isRight());
					return true;
				}
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (this.activeBlockList != null && this.activeBlockList.isInputActive()) {
			return this.activeBlockList.charTyped(event);
		}
		return super.charTyped(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	private void openUpdateUrl() {
		System.out.println("[Circlor4J] openUpdateUrl() called");
		if (!UpdateChecker.hasUpdate()) {
			System.out.println("[Circlor4J] No update, returning");
			return;
		}
		String url = UpdateChecker.getUpdateUrl();
		System.out.println("[Circlor4J] Update URL: " + url);
		if (url == null || url.isEmpty()) {
			return;
		}
		try {
			URI uri = URI.create(url);
			if (uri.getScheme() == null) {
				uri = URI.create("https://" + url);
			}
			final String finalUrl = uri.toString();
			System.out.println("[Circlor4J] Opening: " + finalUrl);
			new Thread(() -> {
				String os = System.getProperty("os.name", "").toLowerCase();
				System.out.println("[Circlor4J] OS: " + os);
				try {
					if (os.contains("win")) {
						System.out.println("[Circlor4J] Running rundll32");
						Process p = Runtime.getRuntime().exec(new String[] {"rundll32", "url.dll,FileProtocolHandler", finalUrl});
						System.out.println("[Circlor4J] rundll32 exit: " + p.waitFor());
					} else if (os.contains("mac")) {
						Runtime.getRuntime().exec(new String[] {"open", finalUrl});
					} else if (os.contains("linux")) {
						Runtime.getRuntime().exec(new String[] {"xdg-open", finalUrl});
					} else if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
						Desktop.getDesktop().browse(URI.create(finalUrl));
					}
				} catch (Exception e) {
					System.out.println("[Circlor4J] exec failed: " + e);
					try {
						if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
							System.out.println("[Circlor4J] Falling back to Desktop.browse");
							Desktop.getDesktop().browse(URI.create(finalUrl));
						} else {
							System.out.println("[Circlor4J] Desktop.browse not supported");
						}
					} catch (Exception e2) {
						System.out.println("[Circlor4J] Desktop.browse failed: " + e2);
					}
				}
			}, "circlor4j-open-url").start();
		} catch (Exception e) {
		}
	}
}

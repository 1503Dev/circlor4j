package dev1503.circlor4j.ui.hud;

import dev1503.circlor4j.ui.StatusManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Registry and render entry point for all screen-overlay HUD components. */
public final class HudManager {
	private static final List<HUDComponent> COMPONENTS = new ArrayList<>();
	private static boolean editorActive;

	private HudManager() {
	}

	public static void init(StatusManager status) {
		COMPONENTS.clear();
		COMPONENTS.add(new PositionHudComponent());
		COMPONENTS.add(new FreecamPositionHudComponent());
		for (HUDComponent component : COMPONENTS) {
			component.registerDefaults(status);
			component.syncFromStatus(status);
		}
	}

	public static List<HUDComponent> components() {
		return Collections.unmodifiableList(COMPONENTS);
	}

	public static void syncAll(StatusManager status) {
		for (HUDComponent component : COMPONENTS) {
			component.syncFromStatus(status);
		}
	}

	/** Pulls every component back inside the screen (e.g. after the window got smaller). */
	public static void clampAll(StatusManager status, int screenWidth, int screenHeight) {
		for (HUDComponent component : COMPONENTS) {
			component.clampToScreen(status, screenWidth, screenHeight);
		}
	}

	public static void applyStatus(String path, double value) {
		if (!path.startsWith("hud/")) {
			return;
		}
		for (HUDComponent component : COMPONENTS) {
			if (path.startsWith("hud/" + component.getId() + "/")) {
				component.syncFromStatus(StatusManager.getInstance());
				return;
			}
		}
	}

	public static boolean isEditorActive() {
		return editorActive;
	}

	public static void setEditorActive(boolean active) {
		editorActive = active;
	}

	/** Normal in-game HUD pass (called after vanilla HUD extraction). */
	public static void render(GuiGraphicsExtractor graphics) {
		if (editorActive) {
			return;
		}
		int screenWidth = graphics.guiWidth();
		int screenHeight = graphics.guiHeight();
		for (HUDComponent component : COMPONENTS) {
			component.render(graphics, screenWidth, screenHeight, false, false);
		}
	}

	/** Editor pass: draws every component (even disabled ones) with selection frames. */
	public static void renderEditor(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, HUDComponent selected) {
		for (HUDComponent component : COMPONENTS) {
			component.render(graphics, screenWidth, screenHeight, true, component == selected);
		}
	}
}

package dev1503.circlor4j.ui.font;

import dev1503.circlor4j.client.config.ClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Central text facade for the mod UI. Routes measuring and drawing to either the vanilla
 * Minecraft bitmap font or the operating system font, depending on the setting chosen in the
 * ClickGUI settings tab.
 */
public final class UiFont {
	private UiFont() {
	}

	public static boolean isSystem() {
		return ClientSettings.isSystemFont();
	}

	/** Width of the text in GUI units. */
	public static int width(String text) {
		if (text == null || text.isEmpty()) {
			return 0;
		}
		return isSystem() ? SystemFontRenderer.width(text) : Minecraft.getInstance().font.width(text);
	}

	/** Line height of the active font in GUI units. */
	public static int lineHeight() {
		return isSystem() ? SystemFontRenderer.LINE_HEIGHT : Minecraft.getInstance().font.lineHeight;
	}

	/** Truncates the text to the longest prefix that fits into maxWidth. */
	public static String plainSubstrByWidth(String text, int maxWidth) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		return isSystem()
			? SystemFontRenderer.plainSubstrByWidth(text, maxWidth)
			: Minecraft.getInstance().font.plainSubstrByWidth(text, maxWidth);
	}

	/** Draws text with the drop shadow enabled, like {@code graphics.text(font, text, x, y, color)}. */
	public static void draw(GuiGraphicsExtractor graphics, String text, int x, int y, int color) {
		draw(graphics, text, x, y, color, true);
	}

	public static void draw(GuiGraphicsExtractor graphics, String text, int x, int y, int color, boolean shadow) {
		if (text == null || text.isEmpty()) {
			return;
		}
		if (isSystem()) {
			SystemFontRenderer.draw(graphics, text, x, y, color, shadow);
		} else {
			graphics.text(Minecraft.getInstance().font, text, x, y, color, shadow);
		}
	}

	/** Draws text scaled around (x, y) by the given factor. */
	public static void drawScaled(GuiGraphicsExtractor graphics, String text, float x, float y, int color, float scale) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.pose().translate(-x, -y);
		draw(graphics, text, (int) x, (int) y, color);
		graphics.pose().popMatrix();
	}
}

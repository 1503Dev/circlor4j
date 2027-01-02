package dev1503.circlor4j.ui.hud;

import dev1503.circlor4j.ui.font.UiFont;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A HUD component made of one or more lines of text, supporting LEFT/CENTER/RIGHT alignment. */
public abstract class TextHudComponent extends HUDComponent {

	protected TextHudComponent(
		String id,
		String nameKey,
		String nameFallback,
		HudGravity defaultGravity,
		double defaultOffsetX,
		double defaultOffsetY,
		float defaultScale,
		HudAlign defaultAlign
	) {
		super(id, nameKey, nameFallback, defaultGravity, defaultOffsetX, defaultOffsetY, defaultScale, defaultAlign);
	}

	@Override
	public final boolean supportsAlign() {
		return true;
	}

	protected abstract String[] lines();

	protected int textColor() {
		return 0xFFFFFFFF;
	}

	protected boolean textShadow() {
		return true;
	}

	@Override
	public int getBaseWidth() {
		int max = 0;
		for (String line : this.lines()) {
			max = Math.max(max, UiFont.width(line));
		}
		return max;
	}

	@Override
	public int getBaseHeight() {
		return Math.max(UiFont.lineHeight(), this.lines().length * (UiFont.lineHeight() + 2) - 2);
	}

	@Override
	protected void drawContent(GuiGraphicsExtractor graphics) {
		int width = this.getBaseWidth();
		int y = 0;
		int lineHeight = UiFont.lineHeight() + 2;
		for (String line : this.lines()) {
			int x = (int) Math.round((width - UiFont.width(line)) * this.getAlign().factor());
			UiFont.draw(graphics, line, x, y, this.applyAlpha(this.textColor()), this.textShadow());
			y += lineHeight;
		}
	}
}

package dev1503.circlor4j.ui.hud;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev1503.circlor4j.i18n.I18n;
import dev1503.circlor4j.ui.StatusManager;
import dev1503.circlor4j.ui.component.UiText;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Interactive full-screen editor for positioning, scaling and aligning {@link HUDComponent}s. */
public class HudEditorScreen extends Screen {
	private static final int TOOLBAR_H = 34;
	private static final int ROW1_Y = 4;
	private static final int ROW2_Y = 19;
	private static final int ROW_H = 11;
	private static final int GRID_CELL = 9;
	private static final int BUTTON_PAD = 4;
	private static final int BUTTON_GAP = 2;
	private static final int RIGHT_MARGIN = 6;
	private static final int ALPHA_TRACK_W = 40;

	private static final int BAR_BG = 0xB0101010;
	private static final int BUTTON_BG = 0x80222222;
	private static final int BUTTON_HOVER = 0x803A6EA5;
	private static final int ACCENT = 0xFF2697F3;
	private static final int TEXT = 0xFFFFFFFF;
	private static final int TEXT_DIM = 0xFFAAAAAA;

	/** Simple x/y/width/height rectangle used for toolbar layout and hit-testing. */
	private record Rect(int x, int y, int w, int h) {
		boolean contains(int mx, int my) {
			return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
		}
	}

	private final StatusManager status = StatusManager.getInstance();
	private HUDComponent selected;
	private boolean dragging;
	private boolean draggingAlpha;
	private boolean resizing;
	private float resizeStartScale;
	private int resizeStartMouseX;
	private int resizeStartMouseY;
	private int resizeStartBaseWidth;
	private int resizeStartBaseHeight;
	private int dragGrabX;
	private int dragGrabY;
	private int lastMouseX;
	private int lastMouseY;

	// Toolbar layout, recomputed by layoutToolbar() before every render / click handling.
	private String titleText = "";
	private Rect titleRect;
	private String nameText = "";
	private Rect nameRect;
	private final String[] alignTexts = new String[HudAlign.values().length];
	private final Rect[] alignRects = new Rect[HudAlign.values().length];
	private Rect alphaTrackRect;
	private int alphaHitStartX;
	private int alphaHitEndX;
	private Rect scaleMinusRect;
	private Rect scalePlusRect;
	private int scaleTextX;
	private String scaleText = "";
	private Rect alphaMinusRect;
	private Rect alphaPlusRect;
	private int alphaTextX;
	private String alphaText = "";
	private Rect resetRect;
	private Rect doneRect;
	private String resetText = "";
	private String doneText = "";

	public HudEditorScreen() {
		super(Component.literal("HUD Editor"));
	}

	@Override
	protected void init() {
		super.init();
		HudManager.syncAll(this.status);
		HudManager.clampAll(this.status, this.width, this.height);
		if (this.selected == null && !HudManager.components().isEmpty()) {
			this.selected = HudManager.components().get(0);
		}
		HudManager.setEditorActive(true);
	}

	@Override
	public void removed() {
		HudManager.setEditorActive(false);
		this.status.save();
		super.removed();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		// Transparent: keep the world visible behind the HUD being edited.
	}

	private int gridX() {
		return this.width / 2 - (GRID_CELL * 3) / 2;
	}

	private int gridY() {
		return 4;
	}

	private static String tr(String key, String fallback) {
		String value = I18n.t(key);
		return key.equals(value) ? fallback : value;
	}

	private int textWidth(String text) {
		return UiText.scaledWidth(this.font, text);
	}

	private Rect textButtonRect(String text, int x, int y) {
		return new Rect(x, y, this.textWidth(text) + BUTTON_PAD * 2, ROW_H);
	}

	/** Lays out the toolbar: title top-left, gravity grid centred, Done/Reset stacked top-right. */
	private void layoutToolbar() {
		this.titleText = tr("hud.editor.title", "HUD Editor");
		this.titleRect = new Rect(6, ROW1_Y, this.textWidth(this.titleText) + BUTTON_PAD, ROW_H);

		this.doneText = tr("hud.editor.done", "Done");
		this.resetText = tr("hud.editor.reset", "Reset");
		int columnWidth = Math.max(this.textWidth(this.doneText), this.textWidth(this.resetText)) + BUTTON_PAD * 2;
		int columnX = this.width - columnWidth - RIGHT_MARGIN;
		this.doneRect = new Rect(columnX, ROW1_Y, columnWidth, ROW_H);
		this.resetRect = new Rect(columnX, ROW2_Y, columnWidth, ROW_H);

		int x = 6;
		if (this.selected != null) {
			this.nameText = this.selected.getDisplayName();
			int nameWidth = this.textWidth(this.nameText);
			int nameMax = Math.max(0, columnX - BUTTON_GAP - x - 6 - 6);
			if (nameWidth > nameMax) {
				this.nameText = UiText.fit(this.font, this.nameText, nameMax - BUTTON_PAD);
				nameWidth = this.textWidth(this.nameText);
			}
			this.nameRect = new Rect(x, ROW2_Y, nameWidth + BUTTON_PAD, ROW_H);
			x = this.nameRect.x() + this.nameRect.w() + 6;

			int alignRight = x;
			if (this.selected.supportsAlign()) {
				for (int i = 0; i < HudAlign.values().length; i++) {
					HudAlign align = HudAlign.values()[i];
					this.alignTexts[i] = tr(align.labelKey(), align.labelFallback());
					this.alignRects[i] = this.textButtonRect(this.alignTexts[i], alignRight, ROW2_Y);
					alignRight = this.alignRects[i].x() + this.alignRects[i].w() + BUTTON_GAP;
				}
			}
			x = alignRight + 4;

			this.scaleText = String.format(java.util.Locale.ROOT, "%.2f", this.selected.getScale());
			this.scaleMinusRect = this.textButtonRect("-", x, ROW2_Y);
			this.scaleTextX = this.scaleMinusRect.x() + this.scaleMinusRect.w() + BUTTON_PAD;
			this.scalePlusRect = this.textButtonRect("+", this.scaleTextX + this.textWidth(this.scaleText) + BUTTON_PAD, ROW2_Y);

			int alphaX = this.scalePlusRect.x() + this.scalePlusRect.w() + 8;
			this.alphaText = Math.round(this.selected.getAlpha() * 100.0F) + "%";
			this.alphaMinusRect = this.textButtonRect("-", alphaX, ROW2_Y);
			int alphaTrackX = this.alphaMinusRect.x() + this.alphaMinusRect.w() + 3;
			int alphaTrackW = ALPHA_TRACK_W;
			this.alphaTrackRect = new Rect(alphaTrackX, ROW2_Y, alphaTrackW, ROW_H);
			int alphaValueX = alphaTrackX + alphaTrackW + 3;
			this.alphaPlusRect = this.textButtonRect("+", alphaValueX + this.textWidth(this.alphaText) + BUTTON_PAD, ROW2_Y);
			this.alphaHitStartX = this.alphaTrackRect.x();
			this.alphaHitEndX = alphaValueX + this.textWidth(this.alphaText);
		} else {
			this.nameText = "";
			this.nameRect = null;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		int mx = graphics.mouseX();
		int my = graphics.mouseY();
		this.lastMouseX = mx;
		this.lastMouseY = my;
		this.layoutToolbar();

		graphics.fill(0, 0, this.width, TOOLBAR_H, BAR_BG);
		HudManager.renderEditor(graphics, this.width, this.height, this.selected);
		this.renderAnchorGuide(graphics);

		// Toolbar text sits on its own chips so it stays legible when a HUD is parked underneath.
		this.renderChip(graphics, this.titleRect);
		UiText.scaledText(graphics, this.font, this.titleText, this.titleRect.x() + BUTTON_PAD / 2, UiText.centerY(this.titleRect.y(), ROW_H), TEXT);
		this.renderGrid(graphics, mx, my);
		this.renderButton(graphics, this.doneRect, this.doneText, mx, my, false);

		if (this.selected != null) {
			this.renderChip(graphics, this.nameRect);
			UiText.scaledText(graphics, this.font, this.nameText, this.nameRect.x() + BUTTON_PAD / 2, UiText.centerY(ROW2_Y, ROW_H), ACCENT);
			if (this.selected.supportsAlign()) {
				for (int i = 0; i < HudAlign.values().length; i++) {
					this.renderButton(graphics, this.alignRects[i], this.alignTexts[i], mx, my, this.selected.getAlign() == HudAlign.values()[i]);
				}
			}
			this.renderButton(graphics, this.scaleMinusRect, "-", mx, my, false);
			UiText.scaledText(graphics, this.font, this.scaleText, this.scaleTextX, UiText.centerY(ROW2_Y, ROW_H), TEXT);
			this.renderButton(graphics, this.scalePlusRect, "+", mx, my, false);
			this.renderButton(graphics, this.alphaMinusRect, "-", mx, my, false);
			this.renderSlider(graphics, this.alphaTrackRect, this.selected.getAlpha());
			UiText.scaledText(graphics, this.font, this.alphaText, this.alphaTrackRect.x() + this.alphaTrackRect.w() + 3, UiText.centerY(ROW2_Y, ROW_H), TEXT);
			this.renderButton(graphics, this.alphaPlusRect, "+", mx, my, false);
			this.renderButton(graphics, this.resetRect, this.resetText, mx, my, false);
		}

		HudGravity hovered = this.hoveredGravity();
		String hint = hovered != null
			? tr(hovered.labelKey(), hovered.labelFallback())
			: tr("hud.editor.hint", "Drag to move · Drag corner / scroll to scale · Arrows nudge · Esc to finish");
		UiText.scaledText(graphics, this.font, UiText.fit(this.font, hint, this.width - 8), 4, this.height - 10, TEXT_DIM);

		if ((this.selected != null && this.selected.containsResizeHandle(this.width, this.height, mx, my)) || this.resizing) {
			graphics.requestCursor(CursorTypes.RESIZE_ALL);
		} else if (this.dragging || (this.selected != null && this.selected.contains(this.width, this.height, mx, my))) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		} else {
			graphics.requestCursor(CursorTypes.ARROW);
		}
	}

	private void renderAnchorGuide(GuiGraphicsExtractor graphics) {
		if (this.selected == null) {
			return;
		}
		HudGravity gravity = this.selected.getGravity();
		int ax = (int) Math.round(gravity.anchorX(this.width));
		int ay = (int) Math.round(gravity.anchorY(this.height));
		int bx = this.selected.getBoxX(this.width) + this.selected.getScaledWidth() / 2;
		int by = this.selected.getBoxY(this.height) + this.selected.getScaledHeight() / 2;
		int color = 0x602697F3;
		graphics.fill(ax - 2, ay - 2, ax + 3, ay + 3, ACCENT);
		int steps = 24;
		for (int i = 0; i <= steps; i += 2) {
			int x = ax + (bx - ax) * i / steps;
			int y = ay + (by - ay) * i / steps;
			graphics.fill(x, y, x + 1, y + 1, color);
		}
	}

	private void renderGrid(GuiGraphicsExtractor graphics, int mx, int my) {
		for (int i = 0; i < HudGravity.values().length; i++) {
			int col = i % 3;
			int row = i / 3;
			int x = this.gridX() + col * GRID_CELL;
			int y = this.gridY() + row * GRID_CELL;
			Rect cell = new Rect(x, y, GRID_CELL - 1, GRID_CELL - 1);
			boolean active = this.selected != null && this.selected.getGravity() == HudGravity.values()[i];
			graphics.fill(x, y, x + GRID_CELL - 1, y + GRID_CELL - 1,
				active ? ACCENT : (cell.contains(mx, my) ? BUTTON_HOVER : BUTTON_BG));
			int dotX = x + GRID_CELL / 2 - 1;
			int dotY = y + GRID_CELL / 2 - 1;
			graphics.fill(dotX, dotY, dotX + 2, dotY + 2, active ? TEXT : TEXT_DIM);
		}
	}

	private void renderChip(GuiGraphicsExtractor graphics, Rect rect) {
		graphics.fill(rect.x(), rect.y(), rect.x() + rect.w(), rect.y() + rect.h(), BAR_BG);
	}

	private void setAlphaFromMouse(int mx) {
		if (this.selected == null || this.alphaTrackRect == null) {
			return;
		}
		float value = (mx - this.alphaTrackRect.x()) / (float) this.alphaTrackRect.w();
		value = Math.max(0.0F, Math.min(1.0F, value));
		this.selected.setAlpha(this.status, Math.round(value * 100.0F) / 100.0F);
	}

	private void renderSlider(GuiGraphicsExtractor graphics, Rect track, float value) {
		int y0 = track.y() + track.h() / 2 - 1;
		int y1 = y0 + 3;
		graphics.fill(track.x(), y0, track.x() + track.w(), y1, BUTTON_BG);
		int filled = Math.round(track.w() * Math.max(0.0F, Math.min(1.0F, value)));
		if (filled > 0) {
			graphics.fill(track.x(), y0, track.x() + filled, y1, ACCENT);
		}
		int handleX = track.x() + filled - 1;
		int handleY0 = track.y() + 1;
		graphics.fill(handleX, handleY0, handleX + 3, handleY0 + ROW_H - 2, TEXT);
	}

	private void renderButton(GuiGraphicsExtractor graphics, Rect rect, String label, int mx, int my, boolean active) {
		graphics.fill(rect.x(), rect.y(), rect.x() + rect.w(), rect.y() + rect.h(),
			active ? ACCENT : (rect.contains(mx, my) ? BUTTON_HOVER : BUTTON_BG));
		int textX = rect.x() + (rect.w() - this.textWidth(label)) / 2;
		UiText.scaledText(graphics, this.font, label, textX, UiText.centerY(rect.y(), rect.h()), TEXT);
	}

	private HudGravity hoveredGravity() {
		int col = (this.lastMouseX - this.gridX()) / GRID_CELL;
		int row = (this.lastMouseY - this.gridY()) / GRID_CELL;
		if (col < 0 || col > 2 || row < 0 || row > 2) {
			return null;
		}
		return HudGravity.values()[row * 3 + col];
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int mx = (int) event.x();
		int my = (int) event.y();
		this.lastMouseX = mx;
		this.lastMouseY = my;
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
			return false;
		}
		this.layoutToolbar();
		if (this.doneRect.contains(mx, my)) {
			this.onClose();
			return true;
		}
		HudGravity gravity = this.hoveredGravity();
		if (gravity != null && this.selected != null) {
			this.selected.setGravity(this.status, gravity, this.width, this.height);
			return true;
		}
		if (this.selected != null) {
			if (this.resetRect.contains(mx, my)) {
				this.selected.resetLayout(this.status, this.width, this.height);
				return true;
			}
			if (this.selected.supportsAlign()) {
				for (int i = 0; i < HudAlign.values().length; i++) {
					if (this.alignRects[i] != null && this.alignRects[i].contains(mx, my)) {
						this.selected.setAlign(this.status, HudAlign.values()[i]);
						return true;
					}
				}
			}
			if (this.scaleMinusRect != null && this.scaleMinusRect.contains(mx, my)) {
				this.selected.setScale(this.status, this.selected.getScale() - 0.05F, this.width, this.height);
				return true;
			}
			if (this.scalePlusRect != null && this.scalePlusRect.contains(mx, my)) {
				this.selected.setScale(this.status, this.selected.getScale() + 0.05F, this.width, this.height);
				return true;
			}
			if (this.alphaMinusRect != null && this.alphaMinusRect.contains(mx, my)) {
				this.selected.setAlpha(this.status, this.selected.getAlpha() - 0.05F);
				return true;
			}
			if (this.alphaPlusRect != null && this.alphaPlusRect.contains(mx, my)) {
				this.selected.setAlpha(this.status, this.selected.getAlpha() + 0.05F);
				return true;
			}
			if (this.alphaTrackRect != null && my >= ROW2_Y && my < ROW2_Y + ROW_H && mx >= this.alphaHitStartX && mx < this.alphaHitEndX) {
				this.draggingAlpha = true;
				this.setAlphaFromMouse(mx);
				return true;
			}
		}

		// Toolbar buttons take priority; anywhere else falls through so a HUD parked under the
		// toolbar can still be selected and dragged.
		if (this.selected != null && this.selected.containsResizeHandle(this.width, this.height, mx, my)) {
			this.resizing = true;
			this.dragging = false;
			this.resizeStartScale = this.selected.getScale();
			this.resizeStartMouseX = mx;
			this.resizeStartMouseY = my;
			this.resizeStartBaseWidth = Math.max(40, this.selected.getBaseWidth());
			this.resizeStartBaseHeight = Math.max(12, this.selected.getBaseHeight());
			return true;
		}
		for (int i = HudManager.components().size() - 1; i >= 0; i--) {
			HUDComponent component = HudManager.components().get(i);
			if (component.contains(this.width, this.height, mx, my)) {
				this.selected = component;
				this.dragging = true;
				this.resizing = false;
				this.dragGrabX = (int) event.x() - component.getBoxX(this.width);
				this.dragGrabY = (int) event.y() - component.getBoxY(this.height);
				return true;
			}
		}
		this.selected = null;
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		this.lastMouseX = (int) event.x();
		this.lastMouseY = (int) event.y();
		if (this.selected == null) {
			return false;
		}
		if (this.draggingAlpha) {
			this.setAlphaFromMouse((int) event.x());
			return true;
		}
		if (this.resizing) {
			// Use the cumulative distance from the press point: the per-event deltas are tiny and
			// would make the scale snap back to its starting value.
			int totalDx = (int) event.x() - this.resizeStartMouseX;
			int totalDy = (int) event.y() - this.resizeStartMouseY;
			float factor = 1.0F + (totalDx / (float) this.resizeStartBaseWidth + totalDy / (float) this.resizeStartBaseHeight) / 2.0F;
			this.selected.setScale(this.status, this.resizeStartScale * factor, this.width, this.height);
			return true;
		}
		if (this.dragging) {
			this.selected.setBoxPosition(this.status, event.x() - this.dragGrabX, event.y() - this.dragGrabY, this.width, this.height);
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.dragging = false;
		this.draggingAlpha = false;
		this.resizing = false;
		return false;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (this.selected == null) {
			return false;
		}
		if (this.selected.contains(this.width, this.height, (int) x, (int) y)) {
			this.selected.setScale(this.status, this.selected.getScale() + (scrollY > 0 ? 0.05F : -0.05F), this.width, this.height);
			return true;
		}
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isEscape()) {
			this.onClose();
			return true;
		}
		if (this.selected != null && (event.isLeft() || event.isRight() || event.isUp() || event.isDown())) {
			double step = event.hasShiftDown() ? 10 : 1;
			double dx = event.isLeft() ? -step : (event.isRight() ? step : 0);
			double dy = event.isUp() ? -step : (event.isDown() ? step : 0);
			this.selected.translate(this.status, dx, dy, this.width, this.height);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		this.status.save();
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(null);
		} else {
			net.minecraft.client.Minecraft.getInstance().gui.setScreen(null);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}
}

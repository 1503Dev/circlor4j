package dev1503.circlor4j.ui.hud;

import dev1503.circlor4j.i18n.I18n;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Base class for screen-overlay HUD elements. Handles gravity (screen anchor), pixel offset
 * relative to that anchor, scale and optional text alignment, with all layout values persisted
 * through {@link StatusManager} under {@code hud/<id>/...}.
 *
 * <p>Subclasses only supply content size ({@link #getBaseWidth}/{@link #getBaseHeight}), visibility
 * ({@link #isVisible}) and drawing in local unscaled coordinates ({@link #drawContent}).
 */
public abstract class HUDComponent {
	public static final float MIN_SCALE = 0.5F;
	public static final float MAX_SCALE = 3.0F;

	private static final int FRAME_COLOR = 0xFF2697F3;
	private static final int FRAME_DIM_COLOR = 0x80AAAAAA;
	private static final int HANDLE_COLOR = 0xFFFFFFFF;

	private final String id;
	private final String nameKey;
	private final String nameFallback;
	private final HudGravity defaultGravity;
	private final double defaultOffsetX;
	private final double defaultOffsetY;
	private final float defaultScale;
	private final HudAlign defaultAlign;

	private HudGravity gravity;
	private double offsetX;
	private double offsetY;
	private float scale;
	private HudAlign align;
	private float alpha = 1.0F;

	protected HUDComponent(
		String id,
		String nameKey,
		String nameFallback,
		HudGravity defaultGravity,
		double defaultOffsetX,
		double defaultOffsetY,
		float defaultScale,
		HudAlign defaultAlign
	) {
		this.id = id;
		this.nameKey = nameKey;
		this.nameFallback = nameFallback;
		this.defaultGravity = defaultGravity;
		this.defaultOffsetX = defaultOffsetX;
		this.defaultOffsetY = defaultOffsetY;
		this.defaultScale = defaultScale;
		this.defaultAlign = defaultAlign;
		this.gravity = defaultGravity;
		this.offsetX = defaultOffsetX;
		this.offsetY = defaultOffsetY;
		this.scale = defaultScale;
		this.align = defaultAlign;
	}

	public String getId() {
		return this.id;
	}

	public String getDisplayName() {
		String value = I18n.t(this.nameKey);
		return this.nameKey.equals(value) ? this.nameFallback : value;
	}

	public String path(String option) {
		return "hud/" + this.id + "/" + option;
	}

	public HudGravity getGravity() {
		return this.gravity;
	}

	public double getOffsetX() {
		return this.offsetX;
	}

	public double getOffsetY() {
		return this.offsetY;
	}

	public float getScale() {
		return this.scale;
	}

	public HudAlign getAlign() {
		return this.align;
	}

	public float getAlpha() {
		return this.alpha;
	}

	/** Multiplies the alpha byte of an ARGB colour by this component's alpha setting. */
	protected int applyAlpha(int argb) {
		int a = (int) Math.round((argb >>> 24) * Math.max(0.0F, Math.min(1.0F, this.alpha)));
		return (argb & 0x00FFFFFF) | (a << 24);
	}

	public boolean supportsAlign() {
		return false;
	}

	/** Whether this HUD should be drawn during normal gameplay. */
	public abstract boolean isVisible();

	/** Content width in unscaled GUI pixels. */
	public abstract int getBaseWidth();

	/** Content height in unscaled GUI pixels. */
	public abstract int getBaseHeight();

	/** Draws content in local coordinates (0,0)-(baseWidth,baseHeight) with the pose already scaled. */
	protected abstract void drawContent(GuiGraphicsExtractor graphics);

	public int getScaledWidth() {
		return Math.max(1, Math.round(this.getBaseWidth() * this.scale));
	}

	public int getScaledHeight() {
		return Math.max(1, Math.round(this.getBaseHeight() * this.scale));
	}

	/** Top-left screen X of the scaled bounding box, never letting the box leave the screen. */
	public int getBoxX(int screenWidth) {
		return clampStart(this.rawBoxX(screenWidth), this.getScaledWidth(), screenWidth);
	}

	/** Top-left screen Y of the scaled bounding box, never letting the box leave the screen. */
	public int getBoxY(int screenHeight) {
		return clampStart(this.rawBoxY(screenHeight), this.getScaledHeight(), screenHeight);
	}

	private double rawBoxX(int screenWidth) {
		return this.gravity.anchorX(screenWidth) + this.offsetX - this.gravity.xFactor() * this.getScaledWidth();
	}

	private double rawBoxY(int screenHeight) {
		return this.gravity.anchorY(screenHeight) + this.offsetY - this.gravity.yFactor() * this.getScaledHeight();
	}

	private static int clampStart(double start, int size, int screenSize) {
		int max = Math.max(0, screenSize - size);
		return Math.max(0, Math.min((int) Math.round(start), max));
	}

	/** Writes the offsets back so the box lies fully inside the screen (components larger than the screen are pinned to the top-left). */
	public void clampToScreen(StatusManager status, int screenWidth, int screenHeight) {
		int width = this.getScaledWidth();
		int height = this.getScaledHeight();
		double clampedX = clampStart(this.rawBoxX(screenWidth), width, screenWidth);
		double clampedY = clampStart(this.rawBoxY(screenHeight), height, screenHeight);
		double offsetX = this.offsetX + (clampedX - this.rawBoxX(screenWidth));
		double offsetY = this.offsetY + (clampedY - this.rawBoxY(screenHeight));
		if (Math.abs(offsetX - this.offsetX) > 1.0E-6) {
			status.setValue(this.path("x"), offsetX);
		}
		if (Math.abs(offsetY - this.offsetY) > 1.0E-6) {
			status.setValue(this.path("y"), offsetY);
		}
	}

	public boolean contains(int screenWidth, int screenHeight, int mx, int my) {
		int x = this.getBoxX(screenWidth);
		int y = this.getBoxY(screenHeight);
		return mx >= x && mx < x + this.getScaledWidth() && my >= y && my < y + this.getScaledHeight();
	}

	/** Bottom-right resize handle bounds (in screen coordinates). */
	public boolean containsResizeHandle(int screenWidth, int screenHeight, int mx, int my) {
		int x = this.getBoxX(screenWidth) + this.getScaledWidth();
		int y = this.getBoxY(screenHeight) + this.getScaledHeight();
		return mx >= x - 7 && mx <= x + 3 && my >= y - 7 && my <= y + 3;
	}

	/** Registers default layout values before StatusManager loads the saved profile. */
	public void registerDefaults(StatusManager status) {
		status.setValueOnly(this.path("gravity"), this.defaultGravity.ordinal());
		status.setValueOnly(this.path("x"), this.defaultOffsetX);
		status.setValueOnly(this.path("y"), this.defaultOffsetY);
		status.setValueOnly(this.path("scale"), this.defaultScale);
		status.setValueOnly(this.path("align"), this.defaultAlign.ordinal());
		status.setValueOnly(this.path("alpha"), 1.0);
	}

	public void syncFromStatus(StatusManager status) {
		this.gravity = HudGravity.fromIndex(status.getInt(this.path("gravity"), this.defaultGravity.ordinal()));
		this.offsetX = status.getDouble(this.path("x"), this.defaultOffsetX);
		this.offsetY = status.getDouble(this.path("y"), this.defaultOffsetY);
		this.scale = clampScale((float) status.getDouble(this.path("scale"), this.defaultScale));
		this.align = HudAlign.fromIndex(status.getInt(this.path("align"), this.defaultAlign.ordinal()));
		this.alpha = (float) Math.max(0.0, Math.min(1.0, status.getDouble(this.path("alpha"), 1.0)));
	}

	public static float clampScale(float scale) {
		return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
	}

	/** Moves the component by (dx, dy) screen pixels, keeping it inside the screen. */
	public void translate(StatusManager status, double dx, double dy, int screenWidth, int screenHeight) {
		this.setBoxPosition(status, this.rawBoxX(screenWidth) + dx, this.rawBoxY(screenHeight) + dy, screenWidth, screenHeight);
	}

	/** Places the top-left corner of the scaled box at (boxX, boxY), keeping it inside the screen. */
	public void setBoxPosition(StatusManager status, double boxX, double boxY, int screenWidth, int screenHeight) {
		status.setValue(this.path("x"), boxX + this.gravity.xFactor() * this.getScaledWidth() - this.gravity.anchorX(screenWidth));
		status.setValue(this.path("y"), boxY + this.gravity.yFactor() * this.getScaledHeight() - this.gravity.anchorY(screenHeight));
		this.clampToScreen(status, screenWidth, screenHeight);
	}

	/** Changes gravity while keeping the component at the same position on screen. */
	public void setGravity(StatusManager status, HudGravity gravity, int screenWidth, int screenHeight) {
		int boxX = this.getBoxX(screenWidth);
		int boxY = this.getBoxY(screenHeight);
		status.setValue(this.path("gravity"), gravity.ordinal());
		status.setValue(this.path("x"), boxX + gravity.xFactor() * this.getScaledWidth() - gravity.anchorX(screenWidth));
		status.setValue(this.path("y"), boxY + gravity.yFactor() * this.getScaledHeight() - gravity.anchorY(screenHeight));
		this.clampToScreen(status, screenWidth, screenHeight);
	}

	public void setScale(StatusManager status, float scale, int screenWidth, int screenHeight) {
		this.scale = clampScale(scale);
		status.setValue(this.path("scale"), this.scale);
		this.clampToScreen(status, screenWidth, screenHeight);
	}

	public void setAlign(StatusManager status, HudAlign align) {
		if (this.supportsAlign()) {
			status.setValue(this.path("align"), align.ordinal());
		}
	}

	public void setAlpha(StatusManager status, float alpha) {
		status.setValue(this.path("alpha"), Math.max(0.0F, Math.min(1.0F, alpha)));
	}

	public void resetLayout(StatusManager status, int screenWidth, int screenHeight) {
		status.setValue(this.path("gravity"), this.defaultGravity.ordinal());
		status.setValue(this.path("x"), this.defaultOffsetX);
		status.setValue(this.path("y"), this.defaultOffsetY);
		status.setValue(this.path("scale"), this.defaultScale);
		if (this.supportsAlign()) {
			status.setValue(this.path("align"), this.defaultAlign.ordinal());
		}
		this.clampToScreen(status, screenWidth, screenHeight);
	}

	/** Renders this component, optionally with the HUD editor's selection frame. */
	public final void render(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, boolean editor, boolean selected) {
		if (!editor && !this.isVisible()) {
			return;
		}
		int width = this.getScaledWidth();
		int height = this.getScaledHeight();
		int x = this.getBoxX(screenWidth);
		int y = this.getBoxY(screenHeight);
		if (editor) {
			this.drawEditorFrame(graphics, x, y, width, height, selected);
		}
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(this.scale, this.scale);
		this.drawContent(graphics);
		graphics.pose().popMatrix();
	}

	private void drawEditorFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, boolean selected) {
		int color = selected ? FRAME_COLOR : FRAME_DIM_COLOR;
		graphics.fill(x, y, x + width, y + 1, color);
		graphics.fill(x, y + height - 1, x + width, y + height, color);
		graphics.fill(x, y, x + 1, y + height, color);
		graphics.fill(x + width - 1, y, x + width, y + height, color);
		if (selected) {
			graphics.fill(x + width - 3, y + height - 3, x + width + 2, y + height + 2, HANDLE_COLOR);
		}
	}
}

package dev1503.circlor4j.ui.hud;

/** The nine screen anchors a HUD component can be attached to. */
public enum HudGravity {
	TOP_LEFT(0.0, 0.0, "hud.gravity.top_left", "TopLeft"),
	TOP_CENTER(0.5, 0.0, "hud.gravity.top_center", "TopCenter"),
	TOP_RIGHT(1.0, 0.0, "hud.gravity.top_right", "TopRight"),
	MIDDLE_LEFT(0.0, 0.5, "hud.gravity.middle_left", "MiddleLeft"),
	CENTER(0.5, 0.5, "hud.gravity.center", "Center"),
	MIDDLE_RIGHT(1.0, 0.5, "hud.gravity.middle_right", "MiddleRight"),
	BOTTOM_LEFT(0.0, 1.0, "hud.gravity.bottom_left", "BottomLeft"),
	BOTTOM_CENTER(0.5, 1.0, "hud.gravity.bottom_center", "BottomCenter"),
	BOTTOM_RIGHT(1.0, 1.0, "hud.gravity.bottom_right", "BottomRight");

	private final double xFactor;
	private final double yFactor;
	private final String labelKey;
	private final String labelFallback;

	HudGravity(double xFactor, double yFactor, String labelKey, String labelFallback) {
		this.xFactor = xFactor;
		this.yFactor = yFactor;
		this.labelKey = labelKey;
		this.labelFallback = labelFallback;
	}

	public double xFactor() {
		return this.xFactor;
	}

	public double yFactor() {
		return this.yFactor;
	}

	public double anchorX(int screenWidth) {
		return this.xFactor * screenWidth;
	}

	public double anchorY(int screenHeight) {
		return this.yFactor * screenHeight;
	}

	public String labelKey() {
		return this.labelKey;
	}

	public String labelFallback() {
		return this.labelFallback;
	}

	public static HudGravity fromIndex(int index) {
		HudGravity[] values = values();
		return values[Math.max(0, Math.min(values.length - 1, index))];
	}
}

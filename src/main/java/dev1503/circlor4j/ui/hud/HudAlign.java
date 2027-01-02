package dev1503.circlor4j.ui.hud;

/** Horizontal text alignment inside a text HUD component's bounding box. */
public enum HudAlign {
	LEFT(0.0, "hud.align.left", "Left"),
	CENTER(0.5, "hud.align.center", "Center"),
	RIGHT(1.0, "hud.align.right", "Right");

	private final double factor;
	private final String labelKey;
	private final String labelFallback;

	HudAlign(double factor, String labelKey, String labelFallback) {
		this.factor = factor;
		this.labelKey = labelKey;
		this.labelFallback = labelFallback;
	}

	public double factor() {
		return this.factor;
	}

	public String labelKey() {
		return this.labelKey;
	}

	public String labelFallback() {
		return this.labelFallback;
	}

	public static HudAlign fromIndex(int index) {
		HudAlign[] values = values();
		return values[Math.max(0, Math.min(values.length - 1, index))];
	}
}

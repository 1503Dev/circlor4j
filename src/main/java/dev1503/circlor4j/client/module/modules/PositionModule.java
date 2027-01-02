package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;

/** Toggles the coordinates HUD, which is drawn by {@link dev1503.circlor4j.ui.hud.PositionHudComponent}. */
public class PositionModule extends Module {
	public static final String ID = "position";
	/** Decimal places shown for each coordinate: 0 = whole blocks, up to 4. */
	public static final String PRECISION = "precision";

	public PositionModule(StatusManager status) {
		super(status, ID, "Position", "Displays your current block coordinates", ModuleCategory.HUD);
		this.registerSlider(PRECISION, "Precision", 0, 4, 1, 0);
	}

	/** Decimal places configured for the coordinates HUD (0..4). */
	public static int precision() {
		return StatusManager.getInstance().getInt(ID + "/" + PRECISION, 0);
	}
}

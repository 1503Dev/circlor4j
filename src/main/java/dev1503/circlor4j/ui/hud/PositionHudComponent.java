package dev1503.circlor4j.ui.hud;

import dev1503.circlor4j.client.module.modules.HideAllRendersModule;
import dev1503.circlor4j.client.module.modules.PositionModule;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.Minecraft;

/** Coordinates HUD, previously drawn directly by {@link PositionModule}. */
public class PositionHudComponent extends TextHudComponent {

	public PositionHudComponent() {
		super(PositionModule.ID, "module.position.name", "Position", HudGravity.TOP_LEFT, 4, 4, 1.0F, HudAlign.LEFT);
	}

	@Override
	public boolean isVisible() {
		Minecraft mc = Minecraft.getInstance();
		return StatusManager.getInstance().getBoolean(PositionModule.ID + "/enabled")
			&& !HideAllRendersModule.isActive()
			&& mc.player != null
			&& !mc.gui.hud.isHidden();
	}

	/** Live player position, formatted with the configured decimal places. */
	public static String formatPlayerPosition() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return "XYZ: 0 / 0 / 0";
		}
		return Coordinates.format(mc.player.position(), PositionModule.precision());
	}

	@Override
	protected String[] lines() {
		return new String[] {formatPlayerPosition()};
	}
}

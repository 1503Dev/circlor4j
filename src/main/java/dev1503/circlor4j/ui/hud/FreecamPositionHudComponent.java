package dev1503.circlor4j.ui.hud;

import dev1503.circlor4j.client.module.modules.FreecamModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Coordinates HUD for the freecam camera. It is only drawn while freecam is active and
 * "ShowPosition" is enabled; its layout lives under {@code hud/freecam_position/...}.
 */
public class FreecamPositionHudComponent extends TextHudComponent {

	public FreecamPositionHudComponent() {
		// Opposite corner from the player's coordinates HUD so both do not overlap by default.
		super("freecam_position", "module.freecam.position_hud.name", "Freecam Position", HudGravity.TOP_RIGHT, -4, 4, 1.0F, HudAlign.RIGHT);
	}

	@Override
	public boolean isVisible() {
		Minecraft mc = Minecraft.getInstance();
		// HideAllRendersModule is already accounted for by FreecamModule.isShowPosition().
		return FreecamModule.isShowPosition()
			&& mc.player != null
			&& !mc.gui.hud.isHidden();
	}

	@Override
	protected String[] lines() {
		Vec3 pos = FreecamModule.getInterpolatedPosition(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
		if (pos == null) {
			return new String[] {"XYZ: 0 / 0 / 0"};
		}
		return new String[] {Coordinates.format(pos, FreecamModule.positionPrecision())};
	}
}

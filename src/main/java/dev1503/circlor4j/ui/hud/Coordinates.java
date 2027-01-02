package dev1503.circlor4j.ui.hud;

import java.util.Locale;
import net.minecraft.world.phys.Vec3;

/** Formats "XYZ: x / y / z" lines shared by the coordinate HUDs. */
public final class Coordinates {
	private Coordinates() {
	}

	/**
	 * {@code precision} = 0 prints whole blocks (floor, like {@code blockPosition()}), 1..4 prints
	 * that many decimals of the exact position.
	 */
	public static String format(Vec3 pos, int precision) {
		int decimals = Math.max(0, Math.min(4, precision));
		if (decimals == 0) {
			return "XYZ: " + (int) Math.floor(pos.x) + " / " + (int) Math.floor(pos.y) + " / " + (int) Math.floor(pos.z);
		}
		String pattern = "XYZ: %." + decimals + "f / %." + decimals + "f / %." + decimals + "f";
		return String.format(Locale.ROOT, pattern, pos.x, pos.y, pos.z);
	}
}

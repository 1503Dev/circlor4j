package dev1503.circlor4j.client.module.modules;

import com.mojang.blaze3d.platform.InputConstants;
import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

/**
 * BoatFly: replaces the boat's vanilla paddling with client-controlled flight.
 *
 * The local player's boat is client-authoritative, so overriding the velocity computed in
 * {@code AbstractBoat.controlBoat} (see BoatFlyMixin) moves the boat freely. WASD moves
 * relative to the camera yaw, Space ascends and Shift descends. While flying, the sneak key
 * is stripped from the outgoing player-input packet (see BoatFlyInputMixin) so the server
 * does not treat Shift as a dismount request; holding Ctrl together with Shift lets the
 * sneak key through instead, which dismounts the boat.
 */
public class BoatFlyModule extends Module {
	public static final String ID = "boat_fly";
	private static final String SPEED = "speed";
	private static final String VERTICAL_SPEED = "vertical_speed";
	private static final String GLIDE = "glide";
	private static final String GLIDE_SPEED = "glide_speed";

	public BoatFlyModule(StatusManager status) {
		super(status, ID, "BoatFly", "Allows your boat to fly", ModuleCategory.MOVEMENT);
		this.registerSlider(SPEED, "Speed", 0.1, 5.0, 0.05, 1.0);
		this.registerSlider(VERTICAL_SPEED, "Vertical Speed", 0.1, 3.0, 0.05, 0.5);
		this.registerToggle(GLIDE, "Glide", false);
		this.registerSlider(GLIDE, GLIDE_SPEED, "Glide Speed", 0.01, 0.5, 0.01, 0.05);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean(ID + "/enabled", false);
	}

	/** Whether either Ctrl key is held; combined with the sneak key it dismounts the boat. */
	public static boolean isCtrlDown() {
		return InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
	}

	/** Whether the module is currently controlling the local player's boat. */
	public static boolean isFlying(LocalPlayer player) {
		return isActive()
			&& player != null
			&& player.getVehicle() instanceof AbstractBoat boat
			&& boat.getControllingPassenger() == player;
	}

	/** Applies one tick of flight control to the boat the local player is riding. */
	public static void controlBoat(AbstractBoat boat, LocalPlayer player, Minecraft mc) {
		StatusManager status = StatusManager.getInstance();
		double speed = status.getDouble(ID + "/" + SPEED, 1.0);
		double verticalSpeed = status.getDouble(ID + "/" + VERTICAL_SPEED, 0.5);
		boolean glide = status.getBoolean(ID + "/" + GLIDE + "/enabled", false);
		double glideSpeed = status.getDouble(ID + "/" + GLIDE + "/" + GLIDE_SPEED, 0.05);

		int forward = (mc.options.keyUp.isDown() ? 1 : 0) - (mc.options.keyDown.isDown() ? 1 : 0);
		int strafe = (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0);

		double dx = 0.0;
		double dz = 0.0;
		if (forward != 0 || strafe != 0) {
			double yaw = Math.toRadians(player.getYRot());
			double sin = Math.sin(yaw);
			double cos = Math.cos(yaw);
			double length = Math.sqrt(forward * forward + strafe * strafe);
			dx = (-strafe * cos - forward * sin) / length * speed;
			dz = (forward * cos - strafe * sin) / length * speed;
		}

		boolean up = mc.options.keyJump.isDown();
		// Ctrl+Shift is the dismount combo, so do not descend while it is held.
		boolean down = mc.options.keyShift.isDown() && !isCtrlDown();
		double dy;
		if (up && !down) {
			dy = verticalSpeed;
		} else if (down && !up) {
			dy = -verticalSpeed;
		} else if (!up && glide) {
			dy = -glideSpeed;
		} else {
			dy = 0.0;
		}

		boat.setDeltaMovement(dx, dy, dz);
		boat.setYRot(player.getYRot());
		boolean left = mc.options.keyLeft.isDown();
		boolean right = mc.options.keyRight.isDown();
		boolean forwards = mc.options.keyUp.isDown();
		boat.setPaddleState(forwards || (right && !left), forwards || (left && !right));
	}
}

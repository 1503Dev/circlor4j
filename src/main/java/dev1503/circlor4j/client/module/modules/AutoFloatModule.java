package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class AutoFloatModule extends Module {
	public static final String ID = "auto_float";

	public AutoFloatModule(StatusManager status) {
		super(status, ID, "AutoFloat", "Floats to the water surface unless sneaking", ModuleCategory.MOVEMENT);
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (mc.isPaused() || player == null || !player.isAlive() || !player.isInWater() || player.isPassenger()
			|| player.getAbilities().flying || player.isShiftKeyDown() || player.input.keyPresses.shift()
			|| player.input.keyPresses.jump() || player.isSwimming()) {
			return;
		}
		Vec3 velocity = player.getDeltaMovement();
		if (velocity.y < 0.12) {
			player.setDeltaMovement(velocity.x, Math.min(0.12, velocity.y + 0.04), velocity.z);
		}
	}
}

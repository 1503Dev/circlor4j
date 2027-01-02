package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.BoatFlyModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class BoatFlyMixin {

	/**
	 * Replaces the vanilla paddling step with BoatFly's flight control. Cancelling here also
	 * skips vanilla turning, so the boat is aligned with the camera yaw by the module itself.
	 */
	@Inject(method = "controlBoat", at = @At("HEAD"), cancellable = true)
	private void circlor4jBoatFly(CallbackInfo ci) {
		AbstractBoat self = (AbstractBoat) (Object) this;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || self.getControllingPassenger() != player || !BoatFlyModule.isActive()) {
			return;
		}
		BoatFlyModule.controlBoat(self, player, mc);
		ci.cancel();
	}
}

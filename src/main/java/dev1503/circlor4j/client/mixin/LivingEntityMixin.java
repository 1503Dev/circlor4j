package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.AirJumpModule;
import dev1503.circlor4j.client.module.modules.ElytraFlyModule;
import dev1503.circlor4j.client.module.modules.HighJumpModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

	@Inject(method = "updateFallFlyingMovement", at = @At("RETURN"), cancellable = true)
	private void circlor4jLevelFlight(Vec3 previous, CallbackInfoReturnable<Vec3> cir) {
		if (!ElytraFlyModule.isActive() || (Object) this != Minecraft.getInstance().player) {
			return;
		}
		// Keep vanilla steering and collision handling, but retain horizontal momentum and altitude.
		Vec3 next = cir.getReturnValue();
		double speed = next.horizontalDistance();
		double factor = speed > 1.0E-6 ? previous.horizontalDistance() / speed : 1.0;
		cir.setReturnValue(new Vec3(next.x * factor, 0, next.z * factor));
	}

	/** HighJump Velocity: after a jump, add extra upward momentum scaled by the height slider. */
	@Inject(method = "jumpFromGround", at = @At("RETURN"))
	private void circlor4jHighJump(CallbackInfo ci) {
		if (!HighJumpModule.isVelocityMode()) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		if (self != Minecraft.getInstance().player) {
			return;
		}
		float jumpPower = (float) self.getAttributeValue(Attributes.JUMP_STRENGTH);
		double height = HighJumpModule.getHeight();
		Vec3 movement = self.getDeltaMovement();
		self.setDeltaMovement(movement.x, movement.y + jumpPower * (height - 1), movement.z);
	}
}

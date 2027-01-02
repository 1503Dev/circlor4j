package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.SurfaceWalkerModule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class SurfaceWalkerEntityMixin {

	@Shadow
	public boolean verticalCollisionBelow;

	@Shadow
	public abstract void setOnGround(boolean onGround);

	private boolean circlor4jSurfaceSupported;

	/**
	 * Clamps vertical motion against the liquid surface before Entity.collide runs, so the player
	 * never enters the fluid's collision/interaction volume and can keep normal ground physics.
	 */
	@ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
	private Vec3 circlor4jSurfaceWalkerMove(Vec3 delta) {
		this.circlor4jSurfaceSupported = false;
		Entity self = (Entity) (Object) this;
		if (!(self instanceof Player player) || !SurfaceWalkerModule.shouldApply(player)) {
			return delta;
		}
		Double surface = SurfaceWalkerModule.findSurfaceY(player);
		if (surface == null) {
			return delta;
		}
		double feet = player.getY();
		double target = surface + SurfaceWalkerModule.SURFACE_EPSILON;
		if (feet < target - 0.001) {
			// Below the surface: rise smoothly up to it (bounded to avoid a sudden vertical jump).
			double rise = Math.min(0.3, target - feet);
			if (delta.y > 0.0) {
				rise = Math.min(rise, delta.y);
			}
			this.circlor4jSurfaceSupported = feet + rise >= target - 0.001;
			return new Vec3(delta.x, rise, delta.z);
		}
		if (delta.y < 0.0 && feet + delta.y < target) {
			// At the surface and moving downward: land exactly on it.
			this.circlor4jSurfaceSupported = true;
			return new Vec3(delta.x, target - feet, delta.z);
		}
		return delta;
	}

	@Inject(method = "move", at = @At("RETURN"))
	private void circlor4jSurfaceWalkerGround(CallbackInfo ci) {
		if (this.circlor4jSurfaceSupported) {
			this.verticalCollisionBelow = true;
			this.setOnGround(true);
			this.circlor4jSurfaceSupported = false;
		}
	}
}

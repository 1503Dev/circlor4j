package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.FreecamModule;
import dev1503.circlor4j.client.module.modules.FreelookModule;
import dev1503.circlor4j.client.module.modules.NoCameraClipModule;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

	@Shadow
	protected abstract void setPosition(double x, double y, double z);

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	private boolean detached;

	@Shadow
	private Entity entity;

	// Set the orbit rotation before vanilla computes the third-person offset and wall clipping.
	@Redirect(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0))
	private void circlor4jFreelookRotation(Camera camera, float yaw, float pitch) {
		if (this.entity == Minecraft.getInstance().player && FreelookModule.isActive() && !isFreecamCamera()) {
			float[] rotation = FreelookModule.getRotation();
			if (rotation != null) {
				this.setRotation(rotation[0], rotation[1]);
				return;
			}
		}
		this.setRotation(yaw, pitch);
	}

	@Inject(method = "setup", at = @At("TAIL"))
	private void circlor4jCamera(net.minecraft.world.level.BlockGetter level, Entity entity, boolean thirdPerson, boolean reverse, float partialTicks, CallbackInfo ci) {
		if (isFreecamCamera()) {
			Vec3 pos = FreecamModule.getInterpolatedPosition(partialTicks);
			float[] rot = FreecamModule.getInterpolatedRotation(partialTicks);
			if (pos != null) setPosition(pos.x, pos.y, pos.z);
			if (rot != null) setRotation(rot[0], rot[1]);
			detached = true;
		}
	}

	@Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
	private void circlor4jNoCameraClip(float cameraDist, CallbackInfoReturnable<Float> cir) {
		if (NoCameraClipModule.isActive()) {
			cir.setReturnValue(cameraDist);
		}
	}

	@Unique
	private boolean isFreecamCamera() {
		return FreecamModule.isActive() && this.entity == Minecraft.getInstance().player;
	}
}

package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev1503.circlor4j.client.module.modules.NoHurtCamModule;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class NoHurtCamGameRendererMixin {

	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void onBobHurt(PoseStack poseStack, float partial, CallbackInfo ci) {
		if (NoHurtCamModule.isActive()) {
			ci.cancel();
		}
	}
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void circlor4jZoom(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Double> cir) {
		if (dev1503.circlor4j.client.module.modules.ZoomModule.isActive()) {
			cir.setReturnValue((double) dev1503.circlor4j.client.module.modules.ZoomModule.getFov());
		}
	}
}

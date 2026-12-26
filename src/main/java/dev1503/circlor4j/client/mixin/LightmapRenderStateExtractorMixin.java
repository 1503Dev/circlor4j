package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.FullBrightModule;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LightTexture.class)
public abstract class LightmapRenderStateExtractorMixin {
	@ModifyVariable(method = "updateLightTexture", at = @At(value = "STORE"), index = 8)
	private float circlor4jNightVision(float value) {
		return FullBrightModule.isNightVisionActive() ? 1F : value;
	}
	@ModifyVariable(method = "updateLightTexture", at = @At(value = "STORE"), index = 21)
	private float circlor4jGamma(float value) {
		return FullBrightModule.isGammaActive() ? (float) FullBrightModule.getGammaValue() : value;
	}
}

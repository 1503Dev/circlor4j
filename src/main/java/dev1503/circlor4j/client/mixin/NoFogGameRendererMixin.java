package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev1503.circlor4j.client.module.modules.NoFogModule;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class NoFogGameRendererMixin {
	@Inject(method = "setupFog", at = @At("RETURN"))
	private static void circlor4jNoFog(CallbackInfo ci) {
		if (NoFogModule.isActive()) {
			RenderSystem.setShaderFogStart(Float.MAX_VALUE - 1);
			RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
		}
	}
}

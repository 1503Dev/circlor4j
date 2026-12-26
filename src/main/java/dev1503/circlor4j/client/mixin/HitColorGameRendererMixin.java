package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.HitColorModule;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class HitColorGameRendererMixin {
	@Shadow @Final @Mutable private OverlayTexture overlayTexture;
	@Unique private int circlor4j$lastOverlayColor = -1291911168;

	@Inject(method = "render", at = @At("HEAD"))
	private void circlor4jRefreshOverlay(CallbackInfo ci) {
		int color = HitColorModule.overlayColor();
		if (color != this.circlor4j$lastOverlayColor) {
			OverlayTexture previous = this.overlayTexture;
			this.overlayTexture = new OverlayTexture();
			this.circlor4j$lastOverlayColor = color;
			previous.close();
		}
	}
}

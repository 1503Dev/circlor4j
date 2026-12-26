package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.HitColorModule;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(OverlayTexture.class)
public abstract class HitColorOverlayMixin {
	@ModifyConstant(method = "<init>", constant = @Constant(intValue = -1308622593))
	private int circlor4jDamageColor(int original) {
		int argb = HitColorModule.overlayColor();
		if (argb == -1291911168) return original;
		return (argb & 0xFF00FF00) | ((argb & 0xFF) << 16) | ((argb >>> 16) & 0xFF);
	}
}

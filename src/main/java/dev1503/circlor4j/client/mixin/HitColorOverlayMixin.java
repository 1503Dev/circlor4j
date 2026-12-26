package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.HitColorModule;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(OverlayTexture.class)
public abstract class HitColorOverlayMixin {
	@ModifyConstant(method = "<init>", constant = @Constant(intValue = -1291911168))
	private int circlor4jDamageColor(int original) {
		return HitColorModule.overlayColor();
	}
}

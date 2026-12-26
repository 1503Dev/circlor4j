package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.TrueSightModule;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<S extends LivingEntity> {

	@Inject(method = "getRenderType", at = @At("RETURN"), cancellable = true)
	private void circlor4jTrueSight(S state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing, CallbackInfoReturnable<RenderType> cir) {
		if (TrueSightModule.isEntitiesEnabled() && state.isInvisible() && !isBodyVisible && !forceTransparent && !appearGlowing) {
			cir.setReturnValue(RenderType.entityTranslucentCull(((net.minecraft.client.renderer.entity.EntityRenderer<S>)(Object)this).getTextureLocation(state)));
		}
	}
}

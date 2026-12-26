package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev1503.circlor4j.client.module.modules.LowFireModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class LowFireScreenEffectMixin {
	@Inject(method = "renderFire", at = @At("HEAD"))
	private static void circlor4jLowerFire(Minecraft mc, PoseStack pose, CallbackInfo ci) {
		pose.pushPose();
		if (LowFireModule.isActive()) pose.translate(0, -0.5F, 0);
	}
	@Inject(method = "renderFire", at = @At("RETURN"))
	private static void circlor4jRestoreFire(Minecraft mc, PoseStack pose, CallbackInfo ci) {
		pose.popPose();
	}
}

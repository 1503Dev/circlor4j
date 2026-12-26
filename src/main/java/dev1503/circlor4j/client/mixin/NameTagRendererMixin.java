package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.NameTagModule;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class NameTagRendererMixin {

	@Inject(method = "renderNameTag", at = @At("HEAD"), cancellable = true)
	private void circlor4jHideVanillaNameTag(Entity entity, net.minecraft.network.chat.Component text, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, float partialTicks, CallbackInfo ci) {
		if (NameTagModule.isActive() && entity instanceof Player) {
			ci.cancel();
		}
	}
}

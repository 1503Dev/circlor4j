package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.CriticalsModule;
import dev1503.circlor4j.client.module.modules.FastStopModule;
import dev1503.circlor4j.client.module.modules.JetpackModule;
import dev1503.circlor4j.client.module.modules.NoFallModule;
import dev1503.circlor4j.client.module.modules.NoSlowDownModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

	@Inject(method = "tick", at = @At("HEAD"))
	private void circlor4jNoFall(CallbackInfo ci) {
		if (NoFallModule.isActive()) {
			((LocalPlayer) (Object) this).fallDistance = 0.0F;
		}
	}

	@Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
	private boolean circlor4jNoSlowDownItemUse(LocalPlayer instance) {
		return !NoSlowDownModule.isActive() && instance.isUsingItem();
	}

	@Inject(method = "isMovingSlowly", at = @At("RETURN"), cancellable = true)
	private void circlor4jNoSlowDownSneak(CallbackInfoReturnable<Boolean> cir) {
		if (NoSlowDownModule.isActive()) cir.setReturnValue(false);
	}

	@Inject(method = "sendPosition", at = @At("TAIL"))
	private void circlor4jFlushCriticals(CallbackInfo ci) {
		CriticalsModule.flushAtTickEnd((LocalPlayer) (Object) this);
	}

	@Inject(method = "aiStep", at = @At("HEAD"))
	private void circlor4jFastStop(CallbackInfo ci) {
		if (!FastStopModule.isActive()) {
			return;
		}
		LocalPlayer player = (LocalPlayer) (Object) this;
		if (player.isInWater() || player.isInLava()) {
			return;
		}
		if (JetpackModule.isActive()) {
			return;
		}
		if (player.input.up || player.input.down
			|| player.input.left || player.input.right) {
			return;
		}
		player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
	}
}

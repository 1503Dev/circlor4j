package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.AntiBotModule;
import dev1503.circlor4j.client.module.modules.AntiKnockbackModule;
import dev1503.circlor4j.client.module.modules.DeathCoordsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** AntiKnockback: cancels the velocity packet that would knock the local player back. */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

	@Inject(method = "handleSetEntityMotion", at = @At("HEAD"), cancellable = true)
	private void circlor4jAntiKnockback(ClientboundSetEntityMotionPacket packet, CallbackInfo ci) {
		if (AntiKnockbackModule.isActive()
			&& Minecraft.getInstance().player != null
			&& packet.getId() == Minecraft.getInstance().player.getId()) {
			ci.cancel();
		}
	}

	@Inject(method = "handlePlayerCombatKill", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/player/LocalPlayer;shouldShowDeathScreen()Z"))
	private void circlor4jDeathCoords(ClientboundPlayerCombatKillPacket packet, CallbackInfo ci) {
		var player = Minecraft.getInstance().player;
		if (player != null && player.getId() == packet.playerId()) {
			DeathCoordsModule.record(player.blockPosition());
		}
	}

	@Inject(method = "handlePlayerInfoUpdate", at = @At("HEAD"))
	private void circlor4jAntiBotInfoUpdate(ClientboundPlayerInfoUpdatePacket packet, CallbackInfo ci) {
		AntiBotModule.onPlayerInfoUpdate(packet);
	}

	@Inject(method = "handlePlayerInfoRemove", at = @At("HEAD"))
	private void circlor4jAntiBotInfoRemove(ClientboundPlayerInfoRemovePacket packet, CallbackInfo ci) {
		AntiBotModule.onPlayerInfoRemove(packet);
	}
}

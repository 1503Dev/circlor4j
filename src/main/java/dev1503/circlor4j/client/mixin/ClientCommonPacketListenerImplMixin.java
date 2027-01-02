package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.ClickTPModule;
import dev1503.circlor4j.client.module.modules.CriticalsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Criticals packet flow, see {@link CriticalsModule}.
 *
 * <p>Minecraft 26.4 disconnects clients that send more than one position packet per tick, so the
 * attack packet is delayed and the tick's single movement packet is rewritten to include a small
 * fake fall, then the attack is sent immediately after it.
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin {

	@Redirect(
		method = "send",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;send(Lnet/minecraft/network/protocol/Packet;)V")
	)
	private void circlor4jCriticals(Connection connection, Packet<?> packet) {
		if (CriticalsModule.interceptAttack(packet)) {
			return;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			ServerboundMovePlayerPacket rewritten = CriticalsModule.rewriteMovePacket(packet, player);
			if (rewritten != null) {
				connection.send(rewritten);
				CriticalsModule.flushAttack(connection);
				return;
			}
		}
		Packet<?> clickTp = ClickTPModule.interceptSend(packet);
		if (clickTp == null) {
			return;
		}
		connection.send(clickTp);
	}
}

package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;

/**
 * Criticals: before attacking, sends a fake-fall position packet so the server registers the
 * attack as a critical hit (TrollHack Criticals style).
 *
 * <p>Since Minecraft 26.4 the server disconnects a player that sends more than one position
 * packet per tick ({@code multiplayer.disconnect.invalid_player_movement}). The old
 * "up / up / down" packet burst is therefore illegal. Instead, the attack packet is held back
 * until the tick's regular movement packet is sent and that single packet is rewritten to a
 * slightly lower Y with {@code onGround = false}. The attack is then flushed right after it,
 * so the server evaluates the crit against the fake fall without ever seeing two positions.
 */
public class CriticalsModule extends Module {
	public static final String ID = "criticals";

	/** Fake fall distance applied to the spoofed movement packet. */
	private static final double FALL_OFFSET = 0.0625;

	private static Packet<?> pendingAttack;

	public CriticalsModule(StatusManager status) {
		super(status, ID, "Criticals", "Makes every attack a critical hit", ModuleCategory.COMBAT);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean(ID + "/enabled", false);
	}

	/**
	 * Called for every outgoing packet. Returns {@code true} when the attack packet was captured
	 * and must not be sent yet (it will be flushed right after the spoofed move packet).
	 */
	public static boolean interceptAttack(Packet<?> packet) {
		if (!(packet instanceof ServerboundInteractPacket interact) || !isAttack(interact)) {
			return false;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (!isActive() || player == null || !canFakeFall(player)) {
			return false;
		}
		if (pendingAttack != null) {
			// Already holding an attack: let extra attacks through unchanged.
			return false;
		}
		pendingAttack = packet;
		return true;
	}

	/**
	 * Rewrites a position-carrying move packet into the fake-fall packet when an attack is
	 * waiting. Returns {@code null} if the packet should be sent unchanged.
	 */
	public static ServerboundMovePlayerPacket rewriteMovePacket(Packet<?> packet, LocalPlayer player) {
		if (!isPending(player)) {
			return null;
		}
		if (!(packet instanceof ServerboundMovePlayerPacket move) || !move.hasPosition()) {
			return null;
		}
		return fakeFallPacket(player);
	}

	/** Sends the held attack packet, if any. Called right after the spoofed move packet. */
	public static void flushAttack(Connection connection) {
		if (pendingAttack == null) {
			return;
		}
		Packet<?> attack = pendingAttack;
		clear();
		connection.send(attack);
	}

	/**
	 * Safety net at the end of {@code LocalPlayer#sendChanges}: if the tick produced no position
	 * packet at all, send the fake fall ourselves so the held attack is never lost.
	 */
	public static void flushAtTickEnd(LocalPlayer player) {
		if (!isPending(player) || player.connection == null) {
			clear();
			return;
		}
		// Goes through the packet listener, which rewrites it and flushes the held attack.
		player.connection.send(fakeFallPacket(player));
	}

	private static boolean isAttack(ServerboundInteractPacket packet) {
		boolean[] attack = {false};
		packet.dispatch(new ServerboundInteractPacket.Handler() {
			public void onInteraction(net.minecraft.world.InteractionHand hand) {}
			public void onInteraction(net.minecraft.world.InteractionHand hand, Vec3 pos) {}
			public void onAttack() { attack[0] = true; }
		});
		return attack[0];
	}

	private static boolean isPending(LocalPlayer player) {
		return pendingAttack != null && player != null && player.connection != null;
	}

	private static ServerboundMovePlayerPacket fakeFallPacket(LocalPlayer player) {
		Vec3 pos = player.position();
		Vec3 fallPos = new Vec3(pos.x, pos.y - FALL_OFFSET, pos.z);
		return new ServerboundMovePlayerPacket.PosRot(
			fallPos.x, fallPos.y, fallPos.z, player.getYRot(), player.getXRot(), false
		);
	}

	private static boolean canFakeFall(LocalPlayer player) {
		return player.connection != null
			&& !player.isPassenger()
			&& !player.isInWater()
			&& !player.isInLava()
			&& !player.onClimbable()
			&& !player.isSpectator();
	}

	private static void clear() {
		pendingAttack = null;
	}
}

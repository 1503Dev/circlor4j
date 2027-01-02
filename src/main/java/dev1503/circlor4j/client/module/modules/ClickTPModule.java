package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.client.module.ModuleManager;
import dev1503.circlor4j.ui.StatusManager;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * ClickTP: right-click a block to teleport onto it.
 *
 * <p>If the top face of the clicked block has enough room to stand on, the player is placed on top
 * of it; otherwise the player is placed against the clicked side face.
 *
 * <p>Minecraft 26.4 disconnects a player whose client sends more than one position packet per
 * tick ({@code multiplayer.disconnect.invalid_player_movement}). The teleport therefore never
 * sends packets of its own: the player is moved on the client and the destination is kept in a
 * queue that rewrites the tick's single regular movement packet, one queued point per tick.
 */
public class ClickTPModule extends Module {
	public static final String ID = "click_tp";
	private static final String INSTANT = "instant";
	private static final double EPS = 0.001;
	/** Maximum distance announced in one tick (server "moved too quickly" is 100 blocks). */
	private static final double SEGMENT = 8.0;

	/** Announced positions still to be sent, one per tick. */
	private static final Deque<Vec3> QUEUE = new ArrayDeque<>();
	/** Whether the server still has to be told about a teleport. */
	private static boolean pending;
	/** Position announced to the server in the previous tick. */
	private static Vec3 announced;
	/** Whether a rewritten packet was already sent this tick. */
	private static boolean sentThisTick;

	public ClickTPModule(StatusManager status) {
		super(status, ID, "ClickTP", "Right-click a block to teleport onto it", ModuleCategory.PLAYER);
		this.registerToggle(INSTANT, "Instant", true);
	}

	public static void handleUseItem() {
		Module module = ModuleManager.get(ID);
		if (module instanceof ClickTPModule tp && tp.getStatus().getBoolean(ID + "/enabled", false)) {
			tp.tryUseItem();
		}
	}

	/** Handles a use-item click while ClickTP is active. */
	public void tryUseItem() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;
		if (player == null || level == null || player.connection == null
			|| mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK) {
			return;
		}
		if (player.isSpectator() || mc.gui.screen() != null) {
			return;
		}
		BlockHitResult hit = (BlockHitResult) mc.hitResult;
		Vec3 target = computeTarget(level, player, hit);
		if (target == null) {
			return;
		}
		this.teleport(player, target);
	}

	/** Returns the standing position for the hit block, or {@code null} if neither the top nor a side is free. */
	private static Vec3 computeTarget(ClientLevel level, LocalPlayer player, BlockHitResult hit) {
		BlockPos pos = hit.getBlockPos();
		Direction dir = hit.getDirection();

		// Standing on top of the clicked block.
		if (dir != Direction.DOWN) {
			Vec3 top = new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
			if (canStand(level, player, top, true)) {
				return top;
			}
		}

		// Otherwise place against the clicked face.
		Direction face = dir;
		if (face == Direction.UP || face == Direction.DOWN) {
			// Player looking straight down/up: escape toward the player's own horizontal facing.
			face = player.getDirection();
		}
		Vec3 side = switch (face) {
			case NORTH -> new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() - 0.5);
			case SOUTH -> new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 1.5);
			case WEST -> new Vec3(pos.getX() - 0.5, pos.getY(), pos.getZ() + 0.5);
			case EAST -> new Vec3(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
			default -> null;
		};
		if (side == null) {
			return null;
		}
		// Try the side face at the block's level, then nudge up a bit if the ground is too low.
		for (int i = 0; i <= 1; i++) {
			Vec3 candidate = side.add(0.0, i, 0.0);
			if (canStand(level, player, candidate, false)) {
				return candidate;
			}
		}
		return null;
	}

	/**
	 * Checks whether the player's bounding box fits at {@code feet} without intersecting blocks.
	 * When {@code requireSupport} is true the player must also have solid ground directly below.
	 */
	private static boolean canStand(ClientLevel level, LocalPlayer player, Vec3 feet, boolean requireSupport) {
		AABB box = player.getDimensions(player.getPose()).makeBoundingBox(feet);
		if (!level.noCollision(player, box)) {
			return false;
		}
		if (!requireSupport) {
			return true;
		}
		AABB below = new AABB(box.minX, box.minY - 0.05, box.minZ, box.maxX, box.minY, box.maxZ);
		return !level.noCollision(player, below);
	}

	private void teleport(LocalPlayer player, Vec3 target) {
		boolean instant = this.getStatus().getBoolean(ID + "/" + INSTANT + "/enabled", true);
		Vec3 start = player.position();
		Vec3 delta = target.subtract(start);
		double dist = delta.length();
		if (dist <= EPS) {
			return;
		}

		// Move the client instantly; the server is told one segment per tick by interceptMovePacket.
		player.setDeltaMovement(Vec3.ZERO);
		player.setPos(target);

		Vec3 from = announced != null && announced.distanceToSqr(start) < 64.0 ? announced : start;
		Vec3 fullDelta = target.subtract(from);
		double fullDist = fullDelta.length();
		int count = instant
			? Math.max(1, (int) Math.ceil(fullDist / SEGMENT))
			: Math.min(20, Math.max(1, (int) Math.ceil(fullDist / 4.0)));
		QUEUE.clear();
		for (int i = 1; i <= count; i++) {
			QUEUE.addLast(from.add(fullDelta.scale((double) i / count)));
		}
		pending = true;
	}

	/**
	 * Called for every outgoing packet. While a teleport is waiting, the tick's regular movement
	 * packet is rewritten to carry the next queued position; extra position packets are dropped so
	 * the server never sees two per tick. Returns {@code null} to drop the packet.
	 */
	public static Packet<?> interceptSend(Packet<?> packet) {
		if (!pending) {
			return packet;
		}
		if (!(packet instanceof ServerboundMovePlayerPacket move)) {
			return packet;
		}
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null) {
			reset();
			return packet;
		}
		if (sentThisTick) {
			// Already told the server where we are this tick.
			return null;
		}
		sentThisTick = true;
		Vec3 point = QUEUE.pollFirst();
		if (QUEUE.isEmpty()) {
			pending = false;
			point = player.position();
		}
		if (point == null) {
			point = player.position();
		}
		announced = point;
		boolean onGround = !pending && player.onGround();
		if (move.hasRotation()) {
			return new ServerboundMovePlayerPacket.PosRot(
				point.x, point.y, point.z, player.getYRot(), player.getXRot(), onGround, false
			);
		}
		return new ServerboundMovePlayerPacket.Pos(
			point.x, point.y, point.z, onGround, false
		);
	}

	/**
	 * Called at the end of the tick: if a teleport is still pending and the tick's regular
	 * movement packet was not rewritten (e.g. no packet was sent yet), push the next queued point
	 * through the packet listener so it is still counted against this tick. Resets the per-tick
	 * send flag at the end.
	 */
	public static void tickEnd() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (pending && !sentThisTick && player != null && player.connection != null) {
			player.connection.send(new ServerboundMovePlayerPacket.Pos(
				player.getX(), player.getY(), player.getZ(), player.onGround(), false
			));
		}
		sentThisTick = false;
	}

	/** Drops any teleport still in progress. */
	public static void reset() {
		QUEUE.clear();
		pending = false;
		announced = null;
		sentThisTick = false;
	}
}

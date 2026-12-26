package dev1503.circlor4j.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev1503.circlor4j.client.module.modules.TrajectoriesModule;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class TrajectoryRenderer {
	private record Shot(double speed, double gravity, double waterDrag, boolean arrow, boolean crossbow, float offset) {}

	private TrajectoryRenderer() {
	}

	private static Shot shot(LocalPlayer player, ItemStack stack) {
		if (stack.is(Items.BOW) && player.getUseItem() == stack) {
			float power = BowItem.getPowerForTime(player.getTicksUsingItem());
			return power < 0.1F ? null : new Shot(power * 3, 0.05, 0.6, true, false, 0);
		}
		if (stack.is(Items.CROSSBOW) && CrossbowItem.isCharged(stack)) {
			var ammo = stack.get(DataComponents.CHARGED_PROJECTILES);
			return ammo != null && ammo.contains(Items.FIREWORK_ROCKET) ? null : new Shot(3.15, 0.05, 0.6, true, true, 0);
		}
		if (stack.is(Items.TRIDENT) && player.getUseItem() == stack && player.getTicksUsingItem() >= 10
			&& EnchantmentHelper.getTridentSpinAttackStrength(stack, player) == 0) {
			return new Shot(2.5, 0.05, 0.99, true, false, 0);
		}
		if (stack.is(Items.SNOWBALL) || stack.is(Items.ENDER_PEARL) || stack.is(Items.EGG)) {
			return new Shot(1.5, 0.03, 0.8, false, false, 0);
		}
		if (stack.getItem() instanceof ThrowablePotionItem) {
			return new Shot(0.5, 0.05, 0.8, false, false, -20);
		}
		return stack.is(Items.EXPERIENCE_BOTTLE) ? new Shot(0.7, 0.07, 0.8, false, false, -20) : null;
	}

	public static void render(SubmitNodeCollector collector, Vec3 camera) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (!TrajectoriesModule.isActive() || player == null || !player.isAlive() || player.isSpectator()) {
			return;
		}
		Shot shot = shot(player, player.isUsingItem() ? player.getUseItem() : player.getMainHandItem());
		if (shot == null && !player.isUsingItem()) {
			shot = shot(player, player.getOffhandItem());
		}
		if (shot == null) {
			return;
		}
		float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		Vec3 pos = player.getEyePosition(partial).add(0, -0.1, 0);
		Vec3 look = player.getViewVector(partial);
		double vertical = -Math.sin(Math.toRadians(player.getViewXRot(partial) + shot.offset));
		Vec3 velocity = new Vec3(look.x, vertical, look.z).normalize().scale(shot.speed);
		if (!shot.crossbow) {
			Vec3 motion = player.getKnownMovement();
			velocity = velocity.add(motion.x, player.onGround() ? 0 : motion.y, motion.z);
		}

		boolean showPath = TrajectoriesModule.showPath();
		List<Vec3> path = showPath ? new ArrayList<>() : List.of();
		if (showPath) {
			path.add(pos.subtract(camera));
		}
		HitResult impact = null;
		for (int tick = 0; tick < 160; tick++) {
			BlockPos block = BlockPos.containing(pos);
			if (block.getY() < mc.level.getMinY() || !mc.level.hasChunkAt(block)) {
				break;
			}
			boolean water = mc.level.getFluidState(block).is(FluidTags.WATER);
			// Throwables accelerate before tracing; arrows apply gravity after their step.
			if (!shot.arrow) {
				velocity = velocity.add(0, -shot.gravity, 0).scale(water ? shot.waterDrag : 0.99);
			}
			Vec3 end = pos.add(velocity);
			var wall = mc.level.clipIncludingBorder(new ClipContext(pos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			if (wall.getType() != HitResult.Type.MISS) {
				impact = wall;
				end = wall.getLocation();
			}
			var hit = ProjectileUtil.getEntityHitResult(mc.level, player, pos, end, new AABB(pos, end).inflate(1),
				e -> e.canBeHitByProjectile() && !e.isPassengerOfSameVehicle(player), Math.clamp((tick - 1) / 20F, 0F, 0.3F));
			if (hit != null) {
				impact = hit;
				end = hit.getLocation();
			}
			if (showPath) {
				path.add(end.subtract(camera));
			}
			if (impact != null) {
				break;
			}
			pos = end;
			if (shot.arrow) {
				velocity = velocity.scale(water ? shot.waterDrag : 0.99).add(0, -shot.gravity, 0);
			}
		}
		if (path.size() < 2 && impact == null) {
			return;
		}
		int marker = impact == null ? 0 : impact.getType() == HitResult.Type.ENTITY ? 0xFFFF5656 : 0xFFFFD45E;
		Vec3 point = impact == null ? null : impact.getLocation().subtract(camera);
		collector.submitCustomGeometry(new PoseStack(), RenderTypes.lines(), (pose, vertices) -> {
			for (int i = 1; i < path.size(); i++) {
				line(vertices, path.get(i - 1), path.get(i), 0xFF55DDFF);
			}
			if (point != null) {
				line(vertices, point.add(-0.15, 0, 0), point.add(0.15, 0, 0), marker);
				line(vertices, point.add(0, -0.15, 0), point.add(0, 0.15, 0), marker);
				line(vertices, point.add(0, 0, -0.15), point.add(0, 0, 0.15), marker);
			}
		});
	}

	private static void line(VertexConsumer vertices, Vec3 a, Vec3 b, int color) {
		Vec3 normal = b.subtract(a).normalize();
		if (normal.lengthSqr() == 0) {
			return;
		}
		vertex(vertices, a, normal, color);
		vertex(vertices, b, normal, color);
	}

	private static void vertex(VertexConsumer vertices, Vec3 pos, Vec3 normal, int color) {
		vertices.addVertex((float) pos.x, (float) pos.y, (float) pos.z).setColor(color)
			.setNormal((float) normal.x, (float) normal.y, (float) normal.z).setLineWidth(2F);
	}
}

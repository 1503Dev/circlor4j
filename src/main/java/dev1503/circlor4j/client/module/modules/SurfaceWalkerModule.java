package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

/**
 * SurfaceWalker: treats the top of any liquid (water, lava, ...) as solid ground.
 *
 * Keeping the player's feet at the liquid surface makes vanilla EntityFluidInteraction see no
 * fluid (its interaction box is deflated by 0.001), so swimming, fluid drag, currents and lava
 * damage are all naturally bypassed while walking. See SurfaceWalkerEntityMixin for the
 * surface support applied in Entity.move.
 */
public class SurfaceWalkerModule extends Module {
	public static final String ID = "surface_walker";
	private static final String SNEAK_TO_DIVE = "sneak_to_dive";

	/** How far below the liquid surface the player may be and still be pulled up to it. */
	private static final double MAX_SINK = 1.5;
	/** Keeps the feet just above the fluid AABB top so fluid contact is not detected. */
	public static final double SURFACE_EPSILON = 0.002;
	private static final double MAX_RISE_PER_TICK = 0.3;

	public SurfaceWalkerModule(StatusManager status) {
		super(status, ID, "SurfaceWalker", "Allows you to walk on water, lava and other liquid surfaces", ModuleCategory.MOVEMENT);
		this.registerToggle(SNEAK_TO_DIVE, "Sneak To Dive", true);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean(ID + "/enabled", false);
	}

	/** Applies to the local player and, in singleplayer, to the integrated server's player copy as well. */
	public static boolean shouldApply(Player player) {
		if (!isActive() || player == null || !player.isAlive() || player.isPassenger()
			|| player.getAbilities().flying || player.isFallFlying() || player.noPhysics) {
			return false;
		}
		boolean sneakToDive = StatusManager.getInstance().getBoolean(ID + "/" + SNEAK_TO_DIVE + "/enabled", true);
		return !(sneakToDive && player.isShiftKeyDown());
	}

	/** Returns the Y of the highest open liquid surface under the player's footprint, or null if none. */
	public static Double findSurfaceY(Player player) {
		Level level = player.level();
		AABB box = player.getBoundingBox();
		double feetY = player.getY();
		int x0 = Mth.floor(box.minX + 0.001);
		int x1 = Mth.floor(box.maxX - 0.001);
		int z0 = Mth.floor(box.minZ + 0.001);
		int z1 = Mth.floor(box.maxZ - 0.001);
		int yTop = Mth.floor(feetY + MAX_SINK);
		int yBottom = Mth.floor(feetY - 0.25);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		double best = Double.NEGATIVE_INFINITY;

		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = yTop; y >= yBottom; y--) {
					pos.set(x, y, z);
					FluidState fluid = level.getFluidState(pos);
					if (fluid.isEmpty()) {
						if (level.getBlockState(pos).isSolid()) {
							break;
						}
						continue;
					}
					double top = y + fluid.getHeight(level, pos);
					if (top >= feetY - 0.25 && top <= feetY + MAX_SINK
						&& !level.getBlockState(pos.above()).isSolid()
						&& top > best) {
						best = top;
					}
					break;
				}
			}
		}
		return best == Double.NEGATIVE_INFINITY ? null : best;
	}
}

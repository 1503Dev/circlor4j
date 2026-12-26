package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class TargetHudModule extends Module {
	public static final String ID = "target_hud";
	private static WeakReference<LivingEntity> lastTarget = new WeakReference<>(null);
	private static long lastSeen;
	private static boolean attacked;

	public TargetHudModule(StatusManager status) {
		super(status, ID, "TargetHUD", "Shows the focused or recently attacked target", ModuleCategory.RENDER);
		this.registerSlider("scale", "Scale", 0.5, 1.5, 0.05, 1);
		this.registerSlider("alpha", "Alpha", 0.1, 1, 0.05, 1);
		this.registerToggle("smooth", "Smooth", true);
		this.registerToggle("players", "Players", true);
		this.registerToggle("mobs", "Mobs", false);
		this.registerToggle("attack_only", "Only after attack", true);
		this.registerSlider("duration", "Hold time (s)", 0, 10, 0.5, 3);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean(ID + "/enabled", false) && !HideAllRendersModule.isActive();
	}

	public static float scale() {
		return (float) Math.clamp(StatusManager.getInstance().getDouble(ID + "/scale", 1), 0.5, 1.5);
	}

	public static float alpha() {
		return (float) Math.clamp(StatusManager.getInstance().getDouble(ID + "/alpha", 1), 0.1, 1);
	}

	public static boolean smooth() {
		return StatusManager.getInstance().getBoolean(ID + "/smooth/enabled", true);
	}

	private static boolean accepts(LivingEntity target) {
		Minecraft mc = Minecraft.getInstance();
		if (target == mc.player || !target.isAlive() || target.level() != mc.level) {
			return false;
		}
		StatusManager status = StatusManager.getInstance();
		return target instanceof Player ? status.getBoolean(ID + "/players/enabled", true)
			: target instanceof Mob && status.getBoolean(ID + "/mobs/enabled", false);
	}

	public static void track(Entity entity) {
		if (isActive() && entity instanceof LivingEntity living && accepts(living)) {
			lastTarget = new WeakReference<>(living);
			attacked = true;
			lastSeen = Util.getMillis();
		}
	}

	@Override
	public void onDisable() {
		lastTarget.clear();
	}

	public static LivingEntity target() {
		Minecraft mc = Minecraft.getInstance();
		StatusManager status = StatusManager.getInstance();
		boolean attackOnly = status.getBoolean(ID + "/attack_only/enabled", true);
		LivingEntity target = lastTarget.get();
		long now = Util.getMillis();
		if (mc.gui.screen() == null && mc.hitResult instanceof EntityHitResult hit
			&& hit.getEntity() instanceof LivingEntity focused && accepts(focused)
			&& (!attackOnly || (attacked && focused == target))) {
			if (focused != target) {
				lastTarget = new WeakReference<>(focused);
				attacked = false;
			}
			lastSeen = now;
			return focused;
		}
		if (target == null || !accepts(target) || (attackOnly && !attacked)
			|| now - lastSeen >= status.getDouble(ID + "/duration", 3) * 1000) {
			lastTarget.clear();
			return null;
		}
		return target;
	}
}

package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev1503.circlor4j.client.module.modules.AntiBotModule;
import dev1503.circlor4j.client.module.modules.EspModule;
import dev1503.circlor4j.client.module.modules.SlimeChunkModule;
import dev1503.circlor4j.client.module.modules.XrayModule;
import dev1503.circlor4j.client.render.ItemTagRenderer;
import dev1503.circlor4j.client.render.NameTagRenderer;
import dev1503.circlor4j.client.render.TracerRenderer;
import dev1503.circlor4j.client.render.TrajectoryRenderer;
import dev1503.circlor4j.client.render.XrayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

	@Shadow @Final
	private SimpleGizmoCollector renderThreadGizmos;

	@Inject(method = "extractSectionDrawGroups", at = @At("HEAD"))
	private void circlor4jPrepareSlimeChunks(CallbackInfoReturnable<Integer> cir) {
		SlimeChunkModule.beginTerrain();
	}

	@Inject(method = "submitFeatures", at = @At("TAIL"))
	private void circlor4jSubmitRenderModules(
		LevelRenderState levelRenderState,
		SubmitNodeCollector submitNodeCollector,
		boolean renderOutline,
		CallbackInfo ci
	) {
		Minecraft minecraft = Minecraft.getInstance();
		TracerRenderer.capture(levelRenderState.cameraRenderState);
		ItemTagRenderer.capture(levelRenderState.cameraRenderState);
		NameTagRenderer.capture(levelRenderState.cameraRenderState);
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}

		PoseStack poseStack = new PoseStack();
		poseStack.translate(
			-(float) levelRenderState.cameraRenderState.pos.x,
			-(float) levelRenderState.cameraRenderState.pos.y,
			-(float) levelRenderState.cameraRenderState.pos.z
		);

		TrajectoryRenderer.render(submitNodeCollector, levelRenderState.cameraRenderState.pos);

		if (XrayModule.isActive()) {
			XrayRenderer.render(poseStack, submitNodeCollector, levelRenderState.cameraRenderState.pos);
		}
	}

	// The vanilla always-on-top pass runs after classic and improved transparency.
	@Inject(method = "finalizeGizmoCollection", at = @At("HEAD"))
	private void circlor4jSubmitEsp(CallbackInfo ci) {
		if (!EspModule.isActive()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}
		Entity cameraEntity = minecraft.player;

		boolean mobs = EspModule.isMobsEnabled();
		boolean players = EspModule.isPlayersEnabled();
		boolean items = EspModule.isItemsEnabled();
		if (!mobs && !players && !items) {
			return;
		}

		float partialTicks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);

		float thickness = EspModule.getThickness();
		for (Entity entity : level.entitiesForRendering()) {
			if (entity == cameraEntity) {
				continue;
			}
			int color;
			if (entity instanceof Player) {
				if (!players) {
					continue;
				}
				if (!EspModule.isAllowBotsEnabled() && AntiBotModule.isBot(entity)) {
					continue;
				}
				color = EspModule.getPlayersColor();
			} else if (entity instanceof ItemEntity) {
				if (!items) {
					continue;
				}
				color = EspModule.getItemsColor();
			} else if (entity instanceof LivingEntity) {
				if (!mobs) {
					continue;
				}
				color = EspModule.getMobsColor();
			} else {
				continue;
			}

			if ((color >>> 24) != 0) {
				AABB box = circlor4j$interpolatedBox(entity, partialTicks);
				this.renderThreadGizmos.add(new CuboidGizmo(box, GizmoStyle.stroke(color, thickness), false)).setAlwaysOnTop();
			}
		}
	}

	@Unique
	private static AABB circlor4j$interpolatedBox(Entity entity, float partialTicks) {
		Vec3 pos = entity.getPosition(partialTicks);
		return entity.getBoundingBox().move(pos.x - entity.getX(), pos.y - entity.getY(), pos.z - entity.getZ());
	}
}

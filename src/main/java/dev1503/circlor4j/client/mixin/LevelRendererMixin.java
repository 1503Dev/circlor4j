package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev1503.circlor4j.client.render.XrayRenderType;
import dev1503.circlor4j.client.compat.RenderCompatibility;
import dev1503.circlor4j.client.render.SlimeChunkRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import dev1503.circlor4j.client.module.modules.AntiBotModule;
import dev1503.circlor4j.client.module.modules.EspModule;
import dev1503.circlor4j.client.module.modules.XrayModule;
import dev1503.circlor4j.client.render.ItemTagRenderer;
import dev1503.circlor4j.client.render.NameTagRenderer;
import dev1503.circlor4j.client.render.TracerRenderer;
import dev1503.circlor4j.client.render.TrajectoryRenderer;
import dev1503.circlor4j.client.render.XrayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

	// Draw to the main framebuffer after both transparency paths have finished.
	@Inject(method = "renderLevel", at = @At("TAIL"))
	private void circlor4jRenderOverlays(DeltaTracker delta, boolean renderOutline, Camera camera,
		GameRenderer renderer, LightTexture light, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		Vec3 position = camera.getPosition();
		TracerRenderer.capture(position, view, projection);
		ItemTagRenderer.capture(position, view, projection);
		NameTagRenderer.capture(position, view, projection);
		if (minecraft.level == null) {
			return;
		}

		minecraft.getMainRenderTarget().bindWrite(false);
		var modelView = RenderSystem.getModelViewStack();
		modelView.pushMatrix().mul(view);
		RenderSystem.applyModelViewMatrix();
		try {
			MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
			RenderType trajectory = XrayRenderType.lines(2.0);
			TrajectoryRenderer.render(buffers.getBuffer(trajectory), position);
			buffers.endBatch(trajectory);
			if (XrayModule.isActive()) {
				XrayRenderer.render(buffers.getBuffer(XrayRenderType.XRAY), position);
				buffers.endBatch(XrayRenderType.XRAY);
			}
			circlor4j$renderEsp(minecraft, minecraft.level, buffers, position, delta.getGameTimeDeltaPartialTick(true));
			if (RenderCompatibility.usesAlternativeTerrain()) {
				SlimeChunkRenderer.render(minecraft, buffers, position);
			}
		} finally {
			modelView.popMatrix();
			RenderSystem.applyModelViewMatrix();
		}
	}

	@Unique
	private static void circlor4j$renderEsp(Minecraft minecraft, ClientLevel level,
		MultiBufferSource.BufferSource buffers, Vec3 camera, float partialTicks) {
		if (!EspModule.isActive()) {
			return;
		}
		Entity cameraEntity = minecraft.player;

		boolean mobs = EspModule.isMobsEnabled();
		boolean players = EspModule.isPlayersEnabled();
		boolean items = EspModule.isItemsEnabled();
		if (!mobs && !players && !items) {
			return;
		}

		RenderType lines = XrayRenderType.lines(EspModule.getThickness());
		VertexConsumer vertices = buffers.getBuffer(lines);
		PoseStack pose = new PoseStack();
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
				AABB box = circlor4j$interpolatedBox(entity, partialTicks).move(-camera.x, -camera.y, -camera.z);
				LevelRenderer.renderLineBox(pose, vertices, box, ((color >> 16) & 255) / 255f,
					((color >> 8) & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
			}
		}
		buffers.endBatch(lines);
	}

	@Unique
	private static AABB circlor4j$interpolatedBox(Entity entity, float partialTicks) {
		Vec3 pos = entity.getPosition(partialTicks);
		return entity.getBoundingBox().move(pos.x - entity.getX(), pos.y - entity.getY(), pos.z - entity.getZ());
	}
}

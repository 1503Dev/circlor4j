package dev1503.circlor4j.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev1503.circlor4j.client.module.modules.SlimeChunkModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Chunk outlines for renderers that replace vanilla terrain drawing. */
public final class SlimeChunkRenderer {
	private SlimeChunkRenderer() {}

	public static void render(Minecraft mc, MultiBufferSource.BufferSource buffers, Vec3 camera) {
		if (!SlimeChunkModule.beginTerrain() || mc.player == null) return;
		ChunkPos center = mc.player.chunkPosition();
		int radius = mc.options.getEffectiveRenderDistance();
		var type = XrayRenderType.lines(1.5);
		var vertices = buffers.getBuffer(type);
		PoseStack pose = new PoseStack();
		for (int x = center.x - radius; x <= center.x + radius; x++) {
			for (int z = center.z - radius; z <= center.z + radius; z++) {
				if (!mc.level.hasChunk(x, z) || !SlimeChunkModule.highlighted(x * 16, z * 16)) continue;
				double y = mc.player.getY();
				AABB box = new AABB(x * 16, y - 0.05, z * 16, x * 16 + 16, y + 0.05, z * 16 + 16)
					.move(-camera.x, -camera.y, -camera.z);
				LevelRenderer.renderLineBox(pose, vertices, box, 0.1F, 1F, 0.1F, 0.8F);
			}
		}
		buffers.endBatch(type);
	}
}

package dev1503.circlor4j.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import dev1503.circlor4j.client.module.modules.SlimeChunkModule;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class SlimeChunkSectionMixin {
	@Unique private double circlor4jCameraX, circlor4jCameraZ;
	@Unique private boolean circlor4jSlime;

	@Inject(method = "renderSectionLayer", at = @At("HEAD"))
	private void circlor4jBegin(RenderType type, double x, double y, double z, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
		SlimeChunkModule.beginTerrain();
		circlor4jCameraX = x;
		circlor4jCameraZ = z;
		circlor4jSlime = false;
	}

	@Redirect(method = "renderSectionLayer", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/shaders/Uniform;set(FFF)V", ordinal = 0))
	private void circlor4jSection(com.mojang.blaze3d.shaders.Uniform uniform, float x, float y, float z) {
		uniform.set(x, y, z);
		circlor4jSlime = SlimeChunkModule.highlighted((int) Math.round(x + circlor4jCameraX), (int) Math.round(z + circlor4jCameraZ));
	}

	@Redirect(method = "renderSectionLayer", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;draw()V"))
	private void circlor4jTint(VertexBuffer buffer) {
		var shader = RenderSystem.getShader();
		var color = shader == null ? null : shader.COLOR_MODULATOR;
		if (color == null || !circlor4jSlime) {
			buffer.draw();
			return;
		}
		float[] original = RenderSystem.getShaderColor().clone();
		color.set(original[0] * 0.85F, original[1], original[2] * 0.85F, original[3]);
		color.upload();
		try {
			buffer.draw();
		} finally {
			color.set(original[0], original[1], original[2], original[3]);
			color.upload();
		}
	}
}

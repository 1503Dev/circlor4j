package dev1503.circlor4j.client.mixin;

import com.mojang.renderpearl.api.pipeline.ShaderType;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaderManager.Configs.class)
public abstract class SlimeChunkShaderMixin {
	@Inject(method = "getShader", at = @At("RETURN"), cancellable = true)
	private void circlor4jTintTerrain(Identifier id, ShaderType type, CallbackInfoReturnable<String> cir) {
		String source = cir.getReturnValue();
		if (source == null || !id.getNamespace().equals("minecraft") || !id.getPath().equals("core/terrain")) {
			return;
		}
		// Carry the per-section flag through the existing visibility varying. No extra vertex attributes.
		if (type == ShaderType.VERTEX) {
			cir.setReturnValue(source.replace("chunkVisibility = mix(1.0, ChunkVisibility,",
				"float slimeFlag = ChunkVisibility >= 2.0 ? 2.0 : 0.0;\n"
				+ "    chunkVisibility = slimeFlag + mix(1.0, ChunkVisibility - slimeFlag,"));
		} else if (type == ShaderType.FRAGMENT) {
			// Blend after texture sampling and lighting, before fog and translucent accumulation.
			cir.setReturnValue(source.replace("vec4 calculateFinalColor(vec4 color) {", """
				vec4 calculateFinalColor(vec4 color) {
				    bool isSlimeChunk = chunkVisibility > 1.5;
				    float sectionFade = isSlimeChunk ? chunkVisibility - 2.0 : chunkVisibility;
				    if (isSlimeChunk) color.rgb = mix(color.rgb, vec3(0.0, 1.0, 0.0), 0.15);
				""").replace("chunkVisibility < 1.0", "sectionFade < 1.0")
				.replace("foggedColor, chunkVisibility)", "foggedColor, sectionFade)"));
		}
	}
}

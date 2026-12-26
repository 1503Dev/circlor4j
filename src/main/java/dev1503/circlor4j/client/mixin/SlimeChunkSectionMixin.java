package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.SlimeChunkModule;
import net.minecraft.client.renderer.DynamicGpuData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(DynamicGpuData.ChunkSectionInfo.class)
public abstract class SlimeChunkSectionMixin {
	// Both direct and multidraw terrain use this layout. The shader decodes the flag before fading.
	@ModifyArg(method = "write", at = @At(value = "INVOKE",
		target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;"), index = 0)
	private float circlor4jMarkSlimeChunk(float visibility) {
		DynamicGpuData.ChunkSectionInfo section = (DynamicGpuData.ChunkSectionInfo) (Object) this;
		return SlimeChunkModule.highlighted(section.x(), section.z()) ? visibility + 2F : visibility;
	}
}

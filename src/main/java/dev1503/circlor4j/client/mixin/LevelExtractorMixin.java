package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.FreecamModule;
import dev1503.circlor4j.client.module.modules.NoCameraClipModule;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 determines the "inside a block" screen overlay from the frustum near plane, i.e. from the
 * camera position, so any module that moves the camera into solid blocks (Freecam detaching it,
 * NoCameraClip pushing the third-person camera through walls) smears that block's texture over the
 * screen. Older versions used the player position, which both modules keep outside blocks. Skip
 * the overlay while either is active to restore the previous behaviour.
 */
@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {

	@Inject(method = "getViewBlockingState", at = @At("HEAD"), cancellable = true)
	private static void circlor4jFreecamBlockOverlay(LocalPlayer player, Frustum frustum, CallbackInfoReturnable<BlockState> cir) {
		if (FreecamModule.isActive() || NoCameraClipModule.isActive()) {
			cir.setReturnValue(null);
		}
	}
}

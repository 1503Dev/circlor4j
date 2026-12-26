package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.render.TargetHudRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(PictureInPictureRenderer.class)
public abstract class TargetHudPortraitMixin {
	@ModifyConstant(method = "blitTexture", constant = @Constant(intValue = -1))
	private int circlor4jPortraitTint(int color, PictureInPictureRenderState state, GuiRenderState gui) {
		return state instanceof GuiEntityRenderState entity ? TargetHudRenderer.portraitTint(entity.renderState(), color) : color;
	}
}

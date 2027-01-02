package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.render.ItemTagRenderer;
import dev1503.circlor4j.client.render.NameTagRenderer;
import dev1503.circlor4j.client.render.TargetHudRenderer;
import dev1503.circlor4j.client.render.TracerRenderer;
import dev1503.circlor4j.ui.horionarraylist.HorionArrayList;
import dev1503.circlor4j.ui.hud.HudManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the Tracer lines and the Arraylist on top of the HUD once the world has rendered. */
@Mixin(Hud.class)
public abstract class HudMixin {

	@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void circlor4jHudEditorGuard(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		// The editor may have been replaced by another screen (keybinds, chat, ...) without
		// removed() running; never let a stale editor flag swallow the normal HUD pass.
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
		if (HudManager.isEditorActive() && !(mc.gui.screen() instanceof dev1503.circlor4j.ui.hud.HudEditorScreen)) {
			HudManager.setEditorActive(false);
		}
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void circlor4jOverlays(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		TracerRenderer.render(graphics);
		ItemTagRenderer.render(graphics);
		NameTagRenderer.render(graphics);
		TargetHudRenderer.render(graphics);
		HorionArrayList.render(graphics);
		HudManager.render(graphics);
	}
}
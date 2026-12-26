package dev1503.circlor4j.client.mixin;

import dev1503.circlor4j.client.module.modules.PositionModule;
import dev1503.circlor4j.client.render.ItemTagRenderer;
import dev1503.circlor4j.client.render.NameTagRenderer;
import dev1503.circlor4j.client.render.TargetHudRenderer;
import dev1503.circlor4j.client.render.TracerRenderer;
import dev1503.circlor4j.ui.horionarraylist.HorionArrayList;
import dev1503.circlor4j.ui.compat.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the Tracer lines and the Arraylist on top of the HUD once the world has rendered. */
@Mixin(Gui.class)
public abstract class HudMixin {

	@Inject(method = "render", at = @At("TAIL"))
	private void circlor4jOverlays(GuiGraphics guiGraphics, DeltaTracker delta, CallbackInfo ci) {
		GuiGraphicsExtractor graphics = new GuiGraphicsExtractor(guiGraphics, 0, 0);
		TracerRenderer.render(graphics);
		ItemTagRenderer.render(graphics);
		NameTagRenderer.render(graphics);
		TargetHudRenderer.render(graphics);
		HorionArrayList.render(graphics);
		PositionModule.render(graphics);
	}
}
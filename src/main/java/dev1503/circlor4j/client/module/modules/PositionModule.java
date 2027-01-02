package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;
import dev1503.circlor4j.ui.font.UiFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public class PositionModule extends Module {
	public static final String ID = "position";

	public PositionModule(StatusManager status) {
		super(status, ID, "Position", "Displays your current block coordinates", ModuleCategory.HUD);
	}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (!StatusManager.getInstance().getBoolean(ID + "/enabled") || HideAllRendersModule.isActive()
			|| mc.player == null || mc.gui.hud.isHidden()) {
			return;
		}
		BlockPos pos = mc.player.blockPosition();
		String coordinates = "XYZ: " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ();
		UiFont.draw(graphics, coordinates, 4, 4, 0xFFFFFFFF);
	}
}

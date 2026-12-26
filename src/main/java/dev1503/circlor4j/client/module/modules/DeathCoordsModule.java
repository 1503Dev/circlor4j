package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.i18n.I18n;
import dev1503.circlor4j.ui.StatusManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class DeathCoordsModule extends Module {
	public static final String ID = "death_coords";

	public DeathCoordsModule(StatusManager status) {
		super(status, ID, "DeathCoords", "Prints or copies your death coordinates", ModuleCategory.MISC);
		this.registerToggle("print", "Print", false);
		this.registerToggle("clipboard", "Clipboard", true);
	}

	public static void record(BlockPos pos) {
		StatusManager status = StatusManager.getInstance();
		if (!status.getBoolean(ID + "/enabled")) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		String coords = pos.getX() + " " + pos.getY() + " " + pos.getZ();
		if (status.getBoolean(ID + "/print/enabled", false)) {
			String label = I18n.t("module.death_coords.message", "Death coordinates");
			mc.gui.hud.getChat().addClientSystemMessage(Component.literal(label + ": " + coords));
		}
		if (status.getBoolean(ID + "/clipboard/enabled", true)) {
			mc.keyboardHandler.setClipboard(coords);
		}
	}
}

package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;

public class HitColorModule extends Module {
	public static final String ID = "hit_color";

	public HitColorModule(StatusManager status) {
		super(status, ID, "HitColor", "Changes the damage flash color", ModuleCategory.RENDER);
		this.registerColor("hit", "Color", 0x803A9FFF);
	}

	public static int overlayColor() {
		StatusManager status = StatusManager.getInstance();
		if (!status.getBoolean(ID + "/enabled") || HideAllRendersModule.isActive()) {
			return -1291911168;
		}
		// The entity shader uses overlay alpha as the fraction of the original texture retained.
		return status.getInt(ID + "/hit/color", 0x803A9FFF) ^ 0xFF000000;
	}
}

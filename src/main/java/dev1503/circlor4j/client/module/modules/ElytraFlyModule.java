package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;

public class ElytraFlyModule extends Module {
	public static final String ID = "elytra_fly";

	public ElytraFlyModule(StatusManager status) {
		super(status, ID, "ElytraFly", "Maintains altitude while gliding", ModuleCategory.MOVEMENT);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean(ID + "/enabled");
	}
}

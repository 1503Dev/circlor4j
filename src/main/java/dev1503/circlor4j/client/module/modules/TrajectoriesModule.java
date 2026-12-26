package dev1503.circlor4j.client.module.modules;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.client.module.ModuleCategory;
import dev1503.circlor4j.ui.StatusManager;

public class TrajectoriesModule extends Module {
	public static final String ID = "trajectories";
	private static final String SHOW_PATH = "show_path";

	public TrajectoriesModule(StatusManager status) {
		super(status, ID, "Trajectories", "Predicts projectile paths and impacts", ModuleCategory.RENDER);
		this.registerToggle(SHOW_PATH, "Show Path", false);
	}

	public static boolean showPath() {
		return StatusManager.getInstance().getBoolean(ID + "/" + SHOW_PATH + "/enabled", false);
	}

	public static boolean isActive() {
		return StatusManager.getInstance().getBoolean(ID + "/enabled") && !HideAllRendersModule.isActive();
	}
}

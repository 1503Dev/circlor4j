package dev1503.circlor4j.client.config;

import dev1503.circlor4j.client.keybind.KeyBindManager;
import dev1503.circlor4j.client.module.ModuleManager;
import dev1503.circlor4j.ui.StatusManager;
import dev1503.circlor4j.ui.hud.HudManager;

/** One-time deferred load of persisted status/keybinds, once the Minecraft instance exists. */
public final class Persistence {
	private static boolean loaded;

	private Persistence() {
	}

	public static void ensureLoaded() {
		if (loaded) {
			return;
		}
		loaded = true;
		ClientSettings.load();
		StatusManager.getInstance().load();
		ModuleManager.syncEnabledFromStatus();
		// The HUD layout lives in the status store too; push the loaded values into the components.
		HudManager.syncAll(StatusManager.getInstance());
		KeyBindManager.load();
	}
}

package dev1503.circlor4j.ui;

import dev1503.circlor4j.client.config.ClientSettings;
import dev1503.circlor4j.client.config.ModStorage;
import dev1503.circlor4j.client.module.ModuleManager;
import dev1503.circlor4j.client.module.modules.ClickGuiModule;
import dev1503.circlor4j.ui.component.StatusWidget;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Single source of truth for UI-bound feature values, keyed by path
 * (e.g. "sprint/enabled", "sprint/speed"). UI widgets and feature logic
 * both read/write through here and stay in sync by path.
 */
public final class StatusManager {
	private static final StatusManager INSTANCE = new StatusManager();

	public static StatusManager getInstance() {
		return INSTANCE;
	}

	private final Map<String, Double> store = new HashMap<>();
	private final List<StatusWidget> widgets = new ArrayList<>();
	private Listener listener;
	private Path activeFile;
	private Map<String, Double> defaults = Map.of();

	private StatusManager() {
	}

	public void addWidget(StatusWidget widget) {
		this.widgets.add(widget);
	}

	public void clearWidgets() {
		this.widgets.clear();
	}

	/**
	 * Stores a value, syncs every other widget bound to the same path,
	 * then notifies the listener. The source widget updates itself on user input.
	 */
	public void setValue(StatusWidget source, String path, double value) {
		this.store.put(path, value);
		for (StatusWidget widget : this.widgets) {
			if (widget == source || !path.equals(widget.getPath())) {
				continue;
			}
			widget.syncStatus(value);
		}
		if (this.listener != null) {
			this.listener.onValueChange(path, value);
		}
	}

	public void setValue(String path, double value) {
		this.setValue(null, path, value);
	}

	public void setValueOnly(String path, double value) {
		this.store.put(path, value);
	}

	public Path activeFile() {
		return this.activeFile != null ? this.activeFile : ModStorage.defaultStatusFile();
	}

	public void load() {
		this.defaults = Map.copyOf(this.store);
		Path file = ClientSettings.selectedProfile();
		if (!this.loadFrom(file) && !java.util.Objects.equals(file, ModStorage.defaultStatusFile())) {
			this.loadFrom(ModStorage.defaultStatusFile());
		}
	}

	public boolean loadFrom(Path file) {
		Map<String, Double> saved = ModStorage.loadStatus(file);
		if (saved == null || saved.keySet().stream().noneMatch(this.defaults::containsKey)) {
			return false;
		}
		String gui = ClickGuiModule.ID + "/enabled";
		double open = this.getDouble(gui);
		this.store.clear();
		this.store.putAll(this.defaults);
		saved.forEach((key, value) -> {
			if (!ClientSettings.isLegacySetting(key)) {
				this.store.put(key, value);
			}
		});
		this.store.put(gui, open);
		this.activeFile = file;
		ModuleManager.syncEnabledFromStatus();
		return true;
	}

	public boolean saveAs(Path file) {
		Map<String, Double> snapshot = new HashMap<>(this.store);
		snapshot.put(ClickGuiModule.ID + "/enabled", 0.0);
		if (!ModStorage.saveStatus(file, snapshot)) {
			return false;
		}
		this.activeFile = file;
		ClientSettings.rememberProfile(file);
		return true;
	}

	public void save() {
		this.saveAs(this.activeFile());
	}

	public void trigger(String path) {
		if (this.listener != null && path != null) {
			this.listener.onActionTrigger(path);
		}
	}

	public void setListener(Listener listener) {
		this.listener = listener;
	}

	public double getDouble(String path, double defaultValue) {
		Double value = this.store.get(path);
		return value != null ? value : defaultValue;
	}

	public double getDouble(String path) {
		return this.getDouble(path, 0.0);
	}

	public int getInt(String path, int defaultValue) {
		return (int) this.getDouble(path, defaultValue);
	}

	public int getInt(String path) {
		return this.getInt(path, 0);
	}

	public boolean getBoolean(String path, boolean defaultValue) {
		return this.getDouble(path, defaultValue ? 1.0 : 0.0) >= 1.0;
	}

	public boolean getBoolean(String path) {
		return this.getBoolean(path, false);
	}

	public boolean contains(String path) {
		return this.store.containsKey(path);
	}

	public void remove(String path) {
		if (this.store.remove(path) != null && this.listener != null) {
			this.listener.onValueChange(path, 0.0);
		}
	}

	public Map<String, Double> entriesWithPrefix(String prefix) {
		Map<String, Double> result = new HashMap<>();
		for (Map.Entry<String, Double> entry : this.store.entrySet()) {
			if (entry.getKey().startsWith(prefix)) {
				result.put(entry.getKey(), entry.getValue());
			}
		}
		return result;
	}

	public float getFloat(String path, float defaultValue) {
		return (float) this.getDouble(path, defaultValue);
	}

	public float getFloat(String path) {
		return this.getFloat(path, 0.0F);
	}

	public interface Listener {
		void onValueChange(String path, double value);

		default void onActionTrigger(String path) {
		}
	}
}

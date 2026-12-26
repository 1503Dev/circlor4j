package dev1503.circlor4j.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import dev1503.circlor4j.client.keybind.KeyBind;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;

/** Files under <mc run dir>/circlor4j. */
public final class ModStorage {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type MAP_STRING_DOUBLE = new TypeToken<LinkedHashMap<String, Double>>() {}.getType();
	private static final Type MAP_STRING_LAYOUT = new TypeToken<LinkedHashMap<String, WindowLayout>>() {}.getType();
	private static final Type LIST_KEYBIND_DATA = new TypeToken<List<KeyBind.Data>>() {}.getType();

	public record WindowLayout(
			@SerializedName("x")
			int x,
			@SerializedName("y")
			int y,
			@SerializedName("width")
			int width,
			@SerializedName("height")
			int height,
			@SerializedName("collapsed")
			boolean collapsed,
			@SerializedName("expanded")
			List<String> expanded) {
		public WindowLayout(int x, int y, int width, int height, boolean collapsed) {
			this(x, y, width, height, collapsed, null);
		}
	}

	private ModStorage() {
	}

	private static Path path(String relative) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.gameDirectory == null) {
			return null;
		}
		return mc.gameDirectory.toPath().resolve("circlor4j").resolve(relative);
	}

	public static Map<String, WindowLayout> loadLayout() {
		return read("_layout.json", MAP_STRING_LAYOUT);
	}

	public static void saveLayout(Map<String, WindowLayout> layout) {
		write("_layout.json", layout);
	}

	public static List<KeyBind.Data> readKeybinds(Path file) {
		if (file == null || !Files.exists(file)) {
			return null;
		}
		try {
			return GSON.fromJson(Files.readString(file), LIST_KEYBIND_DATA);
		} catch (IOException | JsonParseException e) {
			return null;
		}
	}

	public static boolean writeKeybinds(Path file, List<KeyBind.Data> keybinds) {
		return write(file, keybinds);
	}

	private static boolean write(Path file, Object data) {
		if (file == null) {
			return false;
		}
		try {
			Files.createDirectories(file.toAbsolutePath().getParent());
			Files.writeString(file, GSON.toJson(data));
			return true;
		} catch (IOException | IllegalArgumentException e) {
			return false;
		}
	}

	public static Path defaultStatusFile() {
		return path("status/default.json");
	}

	static ClientSettings.Data loadSettings() {
		return read("_settings.json", ClientSettings.Data.class);
	}

	static boolean saveSettings(ClientSettings.Data settings) {
		return write(path("_settings.json"), settings);
	}

	static String legacyStatusFile() {
		return read("_active_status.json", String.class);
	}

	public static Map<String, Double> loadStatus(Path file) {
		if (file == null || !Files.isRegularFile(file)) {
			return null;
		}
		try {
			Map<String, Double> values = GSON.fromJson(Files.readString(file), MAP_STRING_DOUBLE);
			if (values == null || values.isEmpty() || values.entrySet().stream().anyMatch(entry ->
				!entry.getKey().contains("/") || entry.getValue() == null || !Double.isFinite(entry.getValue()))) {
				return null;
			}
			return values;
		} catch (IOException | JsonParseException | NumberFormatException e) {
			return null;
		}
	}

	public static boolean saveStatus(Path file, Map<String, Double> status) {
		Path settings = path("_settings.json");
		if (file != null && settings != null) {
			if (file.toAbsolutePath().normalize().equals(settings.toAbsolutePath().normalize())) {
				return false;
			}
			try {
				if (Files.exists(file) && Files.exists(settings) && Files.isSameFile(file, settings)) {
					return false;
				}
			} catch (IOException e) {
				return false;
			}
		}
		return write(file, status);
	}

	private static <T> T read(String relative, Type type) {
		Path file = path(relative);
		if (file == null || !Files.exists(file)) {
			return null;
		}
		try {
			return GSON.fromJson(Files.readString(file), type);
		} catch (IOException | JsonParseException e) {
			return null;
		}
	}

	private static void write(String relative, Object data) {
		write(path(relative), data);
	}
}

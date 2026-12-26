package dev1503.circlor4j.client.config;

import com.google.gson.annotations.SerializedName;
import dev1503.circlor4j.i18n.I18n;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** UI preferences shared by all module profiles. */
public final class ClientSettings {
	public static final List<String> LANGUAGES = List.of("en", "zh-hans");
	private static final int DEFAULT_BACKGROUND = 0x40000000;
	private static final String LEGACY_BACKGROUND = "clickgui/background/color";
	private static final String LEGACY_LANGUAGE = "language/option";
	private static Data data = new Data(I18n.DEFAULT_LANG, DEFAULT_BACKGROUND, null);

	record Data(
		@SerializedName("language") String language,
		@SerializedName("backgroundColor") Integer backgroundColor,
		@SerializedName("moduleProfile") String moduleProfile
	) {}

	private ClientSettings() {
	}

	static void load() {
		Data saved = ModStorage.loadSettings();
		if (saved == null) {
			String profile = ModStorage.legacyStatusFile();
			Map<String, Double> legacy = ModStorage.loadStatus(profilePath(profile));
			if (legacy == null) {
				legacy = Map.of();
			}
			int index = Math.clamp(legacy.getOrDefault(LEGACY_LANGUAGE, 0.0).intValue(), 0, LANGUAGES.size() - 1);
			data = new Data(LANGUAGES.get(index), legacy.getOrDefault(LEGACY_BACKGROUND, (double) DEFAULT_BACKGROUND).intValue(), profile);
			ModStorage.saveSettings(data);
		} else {
			data = saved;
		}
		I18n.lang = data.language() != null && LANGUAGES.contains(data.language()) ? data.language() : I18n.DEFAULT_LANG;
	}

	public static int backgroundColor() {
		return data.backgroundColor() != null ? data.backgroundColor() : DEFAULT_BACKGROUND;
	}

	public static void setBackgroundColor(int color) {
		data = new Data(I18n.lang, color, data.moduleProfile());
		ModStorage.saveSettings(data);
	}

	public static void setLanguage(String language) {
		I18n.lang = language;
		data = new Data(language, backgroundColor(), data.moduleProfile());
		ModStorage.saveSettings(data);
	}

	public static Path selectedProfile() {
		return profilePath(data.moduleProfile());
	}

	private static Path profilePath(String path) {
		if (path != null) {
			try {
				Path file = Path.of(path);
				if (file.isAbsolute() && Files.isRegularFile(file)) {
					return file;
				}
			} catch (InvalidPathException ignored) {
			}
		}
		return ModStorage.defaultStatusFile();
	}

	public static void rememberProfile(Path file) {
		String path = file.toAbsolutePath().normalize().toString();
		if (!path.equals(data.moduleProfile())) {
			data = new Data(I18n.lang, backgroundColor(), path);
			ModStorage.saveSettings(data);
		}
	}

	public static boolean isLegacySetting(String key) {
		return LEGACY_BACKGROUND.equals(key) || key.startsWith("language/");
	}
}

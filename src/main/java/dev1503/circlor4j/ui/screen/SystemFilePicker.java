package dev1503.circlor4j.ui.screen;

import dev1503.circlor4j.i18n.I18n;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;

/** SDL may complete on another thread. Keep all native filter storage alive until completion. */
public final class SystemFilePicker {
	private static final ByteBuffer NAME = MemoryUtil.memUTF8("JSON (*.json)");
	private static final ByteBuffer PATTERN = MemoryUtil.memUTF8("json");
	private static final SDL_DialogFileFilter.Buffer FILTER = SDL_DialogFileFilter.create(1);
	private static final SDL_DialogFileCallback CALLBACK = SDL_DialogFileCallback.create(SystemFilePicker::selected);
	private static Predicate<Path> pending;
	private static boolean saving;

	static {
		FILTER.get(0).set(NAME, PATTERN);
	}

	private SystemFilePicker() {
	}

	public static void show(Path initial, boolean save, Predicate<Path> action) {
		if (pending != null) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		long window = mc.getWindow().handle();
		String location = initial.toAbsolutePath().normalize().toString();
		pending = action;
		saving = save;
		if (save) {
			SDLDialog.SDL_ShowSaveFileDialog(CALLBACK, 0L, window, FILTER, location);
		} else {
			SDLDialog.SDL_ShowOpenFileDialog(CALLBACK, 0L, window, FILTER, location, false);
		}
	}

	private static void selected(long userdata, long files, int filter) {
		// SDL owns the UTF-8 paths only for the duration of this callback.
		String name = files == 0 ? null : MemoryUtil.memUTF8Safe(MemoryUtil.memGetAddress(files));
		Minecraft mc = Minecraft.getInstance();
		mc.schedule(() -> {
			Predicate<Path> action = pending;
			pending = null;
			if (name == null && files != 0) {
				return; // Cancelled.
			}
			if (name != null) {
				boolean json = name.toLowerCase(Locale.ROOT).endsWith(".json");
				if ((json || saving) && action.test(Path.of(json ? name : name + ".json"))) {
					return;
				}
			}
			SystemToast.add(mc.gui.toastManager(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
				Component.literal("Circlor4J"), Component.literal(I18n.t("ui.file.error", "Could not load or save JSON")));
		});
	}
}

package dev1503.circlor4j.ui.screen;

import dev1503.circlor4j.i18n.I18n;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public final class SystemFilePicker {
	private static boolean pending;

	private SystemFilePicker() {
	}

	public static void show(Path initial, boolean save, Predicate<Path> action) {
		if (pending) {
			return;
		}
		pending = true;
		Minecraft minecraft = Minecraft.getInstance();
		String location = initial.toAbsolutePath().normalize().toString();
		Thread.ofVirtual().name("Circlor4J file picker").start(() -> {
			String name = null;
			boolean failed = false;
			try (MemoryStack stack = MemoryStack.stackPush()) {
				PointerBuffer filter = stack.pointers(stack.UTF8("*.json"));
				name = save
					? TinyFileDialogs.tinyfd_saveFileDialog("Circlor4J", location, filter, "JSON (*.json)")
					: TinyFileDialogs.tinyfd_openFileDialog("Circlor4J", location, filter, "JSON (*.json)", false);
			} catch (RuntimeException | LinkageError e) {
				failed = true;
			}
			String selected = name;
			boolean dialogFailed = failed;
			minecraft.execute(() -> complete(minecraft, selected, dialogFailed, save, action));
		});
	}

	private static void complete(Minecraft minecraft, String name, boolean failed, boolean save, Predicate<Path> action) {
		pending = false;
		if (name == null && !failed) {
			return;
		}
		if (name != null) {
			boolean json = name.toLowerCase(Locale.ROOT).endsWith(".json");
			try {
				if ((json || save) && action.test(Path.of(json ? name : name + ".json"))) {
					return;
				}
			} catch (InvalidPathException ignored) {
				// Report an invalid selection the same way as other import/export failures.
			}
		}
		SystemToast.add(minecraft.getToasts(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
			Component.literal("Circlor4J"), Component.literal(I18n.t("ui.file.error", "Could not load or save JSON")));
	}
}

package dev1503.circlor4j.ui.horionarraylist;

import dev1503.circlor4j.client.module.Module;
import dev1503.circlor4j.i18n.I18n;
import dev1503.circlor4j.ui.StatusManager;
import dev1503.circlor4j.ui.component.Condition;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Explicit suffix text shown next to a module name in the Arraylist HUD when "Show Modes" is on.
 *
 * <p>Historically the array list guessed the suffix by taking the first {@code /mode} dropdown and
 * the first slider in registration order. That produced misleading entries such as {@code ESP 1.0}
 * (thickness), {@code Timer 20} (TPS), {@code Scaffold 0.50} (a hidden nested tower speed) or
 * {@code AntiBot Custom 10} (a nested VL threshold). Mode display is now opt-in per module:
 * only options declared here can appear, and every option is checked for the same visibility
 * rules as the ClickGUI ({@code showCondition}, {@code hideCondition}, {@code parentOption}).
 *
 * <p>Each entry lists option names (the path suffix after "{moduleId}/") resolved in order;
 * invisible options are skipped. Modules without an entry show no suffix.
 */
public final class ArrayListModes {

	private static final Map<String, String[]> MODES = Map.ofEntries(
		Map.entry("antibot", new String[] {"mode"}),
		Map.entry("boat_fly", new String[] {"glide"}),
		Map.entry("fly", new String[] {"mode"}),
		Map.entry("full_bright", new String[] {"mode"}),
		Map.entry("high_jump", new String[] {"mode"}),
		Map.entry("killaura", new String[] {"mode", "cps"}),
		Map.entry("scaffold", new String[] {"blocks_filter"}),
		Map.entry("speed", new String[] {"mode"}),
		Map.entry("tracer", new String[] {"anchor"}),
		Map.entry("xray", new String[] {"mode"})
	);

	private ArrayListModes() {
	}

	/** Returns the mode suffix (without a leading space), or {@code null} when none applies. */
	public static String textFor(Module module) {
		String[] options = MODES.get(module.getId());
		if (options == null || options.length == 0) {
			return null;
		}
		StringBuilder result = new StringBuilder();
		for (String option : options) {
			String part = resolve(module, option);
			if (part == null || part.isEmpty()) {
				continue;
			}
			if (!result.isEmpty()) {
				result.append(' ');
			}
			result.append(part);
		}
		return result.isEmpty() ? null : result.toString();
	}

	private static String resolve(Module module, String option) {
		String prefix = module.getId() + "/" + option;
		StatusManager status = module.getStatus();
		for (Module.Setting setting : module.getSettings()) {
			if (setting instanceof Module.DropdownSetting dropdown && prefix.equals(dropdown.path())) {
				if (!isVisible(status, dropdown.showCondition(), null, null)) {
					return null;
				}
				int index = (int) Math.round(status.getDouble(dropdown.path(), dropdown.defaultIndex()));
				if (index < 0 || index >= dropdown.itemFallbacks().length) {
					return null;
				}
				String key = dropdown.itemKeys()[index];
				return key != null ? translate(key, dropdown.itemFallbacks()[index]) : dropdown.itemFallbacks()[index];
			}
			if (setting instanceof Module.DoubleSetting slider && prefix.equals(slider.path())) {
				if (!isVisible(status, slider.showCondition(), slider.hideCondition(), parentEnabledPath(module, slider.parentOption()))) {
					return null;
				}
				double value = status.getDouble(slider.path(), slider.defaultValue());
				return formatNumber(value, slider.step());
			}
			if (setting instanceof Module.ToggleSetting toggle && prefix.equals(toggle.path() + "/enabled")) {
				if (!isVisible(status, toggle.showCondition(), null, parentEnabledPath(module, toggle.parentOption()))) {
					return null;
				}
				if (status.getDouble(toggle.path(), 0.0) == 0.0) {
					return null;
				}
				return translate(toggle.labelKey(), toggle.labelFallback());
			}
		}
		return null;
	}

	private static String parentEnabledPath(Module module, String parentOption) {
		return parentOption != null ? module.getId() + "/" + parentOption + "/enabled" : null;
	}

	private static boolean isVisible(StatusManager status, String showCondition, String hideCondition, String parentEnabledPath) {
		if (showCondition != null && !Condition.evaluate(status, showCondition)) {
			return false;
		}
		if (hideCondition != null && Condition.evaluate(status, hideCondition)) {
			return false;
		}
		return parentEnabledPath == null || status.getDouble(parentEnabledPath, 0.0) != 0.0;
	}

	private static String translate(String key, String fallback) {
		if (key == null) {
			return fallback;
		}
		String value = I18n.t(key);
		return key.equals(value) ? fallback : value;
	}

	private static String formatNumber(double value, double step) {
		int decimals = 0;
		if (step != Math.floor(step)) {
			String plain = BigDecimal.valueOf(step).stripTrailingZeros().toPlainString();
			int dot = plain.indexOf('.');
			if (dot >= 0) {
				decimals = Math.min(6, plain.length() - dot - 1);
			}
		}
		return BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
	}
}

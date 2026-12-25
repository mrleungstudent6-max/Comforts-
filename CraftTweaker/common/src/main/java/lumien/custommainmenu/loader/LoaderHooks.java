package lumien.custommainmenu.loader;

import java.nio.file.Path;
import net.minecraft.client.gui.screens.Screen;

/** What the menus need to know from the mod loader. Every loader sets its own {@link Platform} before the menus are loaded. */
public final class LoaderHooks {
	private static Platform platform;

	private LoaderHooks() {}

	public interface Platform {
		boolean isForgeLike();

		Path configDir();

		String loaderName();

		String loaderVersion();

		int modCount();

		boolean hasModList();

		Screen modListScreen(Screen parent);

		/** Null when the mod has no config screen. */
		Screen modConfigScreen(String mod, Screen parent);
	}

	public static void setPlatform(Platform value) {
		platform = value;
	}

	public static boolean isForgeLike() {
		return platform.isForgeLike();
	}

	public static Path configDir() {
		return platform.configDir();
	}

	public static String loaderName() {
		return platform.loaderName();
	}

	public static String loaderVersion() {
		return platform.loaderVersion();
	}

	public static int modCount() {
		return platform.modCount();
	}

	public static boolean hasModList() {
		return platform.hasModList();
	}

	public static Screen modListScreen(Screen parent) {
		return platform.modListScreen(parent);
	}

	public static Screen modConfigScreen(String mod, Screen parent) {
		return platform.modConfigScreen(mod, parent);
	}
}

package lumien.custommainmenu.loader;

import java.nio.file.Path;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.client.ConfigGuiHandler;
import net.minecraftforge.fml.client.gui.screen.ModListScreen;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;

/** What the mod needs to know from the mod loader. */
public final class LoaderHooks {
	private LoaderHooks() {}

	public static boolean isForgeLike() {
		return true;
	}

	public static Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	public static String loaderName() {
		return "Forge";
	}

	public static String loaderVersion() {
		return version("forge");
	}

	private static java.util.Optional<? extends ModContainer> container(String mod) {
		return ModList.get().getModContainerById(mod);
	}

	private static String version(String mod) {
		return container(mod).map(container -> container.getModInfo().getVersion().toString()).orElse("");
	}

	public static int modCount() {
		return ModList.get().size();
	}

	public static boolean hasModList() {
		return true;
	}

	public static Screen modListScreen(Screen parent) {
		return new ModListScreen(parent);
	}

	public static Screen modConfigScreen(String mod, Screen parent) {
		return container(mod).flatMap(container -> ConfigGuiHandler.getGuiFactoryFor((ModInfo) container.getModInfo()))
				.map(factory -> factory.apply(Minecraft.getInstance(), parent)).orElse(null);
	}
}

package lumien.custommainmenu.loader;

import java.nio.file.Path;
import net.minecraft.client.gui.screens.Screen;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

final class PlatformHooks implements LoaderHooks.Platform {
	@Override
	public boolean isForgeLike() {
		return false;
	}

	@Override
	public Path configDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public String loaderName() {
		return isLoaded("quilt_loader") ? "Quilt" : "Fabric";
	}

	@Override
	public String loaderVersion() {
		String loader = isLoaded("quilt_loader") ? "quilt_loader" : "fabricloader";
		return FabricLoader.getInstance().getModContainer(loader).map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
	}

	@Override
	public int modCount() {
		return FabricLoader.getInstance().getAllMods().size();
	}

	private static boolean isLoaded(String mod) {
		return FabricLoader.getInstance().isModLoaded(mod);
	}

	/** Fabric has no mod list of its own, it comes from Mod Menu. */
	@Override
	public boolean hasModList() {
		return isLoaded("modmenu");
	}

	@Override
	public Screen modListScreen(Screen parent) {
		return ModMenuApi.createModsScreen(parent);
	}

	@Override
	public Screen modConfigScreen(String mod, Screen parent) {
		return hasModList() ? ModMenu.getConfigScreen(mod, parent) : null;
	}
}

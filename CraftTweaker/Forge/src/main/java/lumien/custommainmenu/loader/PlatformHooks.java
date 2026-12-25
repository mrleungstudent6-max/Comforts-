package lumien.custommainmenu.loader;

import java.nio.file.Path;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fmlclient.ConfigGuiHandler;
import net.minecraftforge.fmlclient.gui.screen.ModListScreen;

final class PlatformHooks implements LoaderHooks.Platform {
	@Override
	public boolean isForgeLike() {
		return true;
	}

	@Override
	public Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public String loaderName() {
		return "Forge";
	}

	@Override
	public String loaderVersion() {
		return version("forge");
	}

	private static java.util.Optional<? extends ModContainer> container(String mod) {
		return ModList.get().getModContainerById(mod);
	}

	private static String version(String mod) {
		return container(mod).map(container -> container.getModInfo().getVersion().toString()).orElse("");
	}

	@Override
	public int modCount() {
		return ModList.get().size();
	}

	@Override
	public boolean hasModList() {
		return true;
	}

	@Override
	public Screen modListScreen(Screen parent) {
		return new ModListScreen(parent);
	}

	@Override
	public Screen modConfigScreen(String mod, Screen parent) {
		return container(mod).flatMap(container -> ConfigGuiHandler.getGuiFactoryFor(container.getModInfo()))
				.map(factory -> factory.apply(Minecraft.getInstance(), parent)).orElse(null);
	}
}

package lumien.custommainmenu.loader;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fmlclient.ConfigGuiHandler;
import net.minecraftforge.fml.IExtensionPoint;

/** Called by CraftTweakerForge, on the client only. */
public final class ForgeEntry {
	private ForgeEntry() {}

	public static void init(ModLoadingContext context) {
		LoaderHooks.setPlatform(new PlatformHooks());
		CustomMainMenu.init();
		context.registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
				() -> new ConfigGuiHandler.ConfigGuiFactory((minecraft, parent) -> new ConfigScreen(parent)));
	}
}

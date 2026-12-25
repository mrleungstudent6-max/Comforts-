package lumien.custommainmenu.loader;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Called by CraftTweakerNeoForge, on the client only. */
public final class ForgeEntry {
	private ForgeEntry() {}

	public static void init(ModContainer container) {
		LoaderHooks.setPlatform(new PlatformHooks());
		CustomMainMenu.init();
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
	}
}

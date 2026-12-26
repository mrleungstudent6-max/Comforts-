package lumien.custommainmenu.loader;

import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;

/** Called by the CraftTweaker class, on the client only. */
public final class ForgeEntry {
	private ForgeEntry() {}

	public static void init(ModLoadingContext context) {
		CustomMainMenu.init();
		context.registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY, () -> (minecraft, parent) -> new ConfigScreen(parent));
	}
}

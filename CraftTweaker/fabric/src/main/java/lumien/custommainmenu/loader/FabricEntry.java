package lumien.custommainmenu.loader;

import lumien.custommainmenu.CustomMainMenu;
import net.fabricmc.api.ClientModInitializer;

public final class FabricEntry implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		LoaderHooks.setPlatform(new PlatformHooks());
		CustomMainMenu.init();
	}
}

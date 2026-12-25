package lumien.custommainmenu.loader;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.gui.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client part of the mod, next to CraftTweakerNeoForge. */
@Mod(value = CraftTweakerConstants.MOD_ID, dist = Dist.CLIENT)
public final class ForgeEntry {
	public ForgeEntry(ModContainer container) {
		LoaderHooks.setPlatform(new PlatformHooks());
		CustomMainMenu.init();
		container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
	}
}

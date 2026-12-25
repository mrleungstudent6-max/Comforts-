package lumien.custommainmenu.mixin;

import lumien.custommainmenu.CustomMainMenu;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Opens the custom menu whenever the game wants to show the title screen. */
@Mixin(net.minecraft.client.Minecraft.class)
public abstract class SetScreenMixin {
	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen custommainmenu$replaceScreen(Screen screen) {
		return CustomMainMenu.replaceScreen(screen);
	}
}

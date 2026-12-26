package lumien.custommainmenu.mixin;

import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.gui.ConfigButton;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the custom menu is switched off, the normal title screen gets the config button, so it can be switched on again. */
@Mixin(MainMenuScreen.class)
public abstract class TitleScreenMixin extends Screen {
	private TitleScreenMixin(ITextComponent title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void custommainmenu$addConfigButton(CallbackInfo info) {
		if (Options.ENABLED.get() || !Options.CONFIG_BUTTON.get()) return;
		addButton(new ConfigButton(this, width));
	}
}

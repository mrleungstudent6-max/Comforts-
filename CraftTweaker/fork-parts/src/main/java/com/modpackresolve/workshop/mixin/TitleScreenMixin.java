package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;
import lumien.custommainmenu.config.Options;
import net.minecraft.client.gui.widget.button.Button;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MainMenuScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private TitleScreenMixin(ITextComponent title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void changefix$addButton(CallbackInfo info) {
        if (Options.WORKSHOP_BUTTON.get()) {
            addButton(new Button(Options.TMCRASHES_BUTTON.get() ? 98 : 4, 4, 120, 20, new StringTextComponent(Workshop.NAME), button -> Workshop.enter(this)));
        }
    }
}

package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;
import lumien.custommainmenu.config.Options;
import net.minecraft.client.gui.components.Button;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void changefix$addButton(CallbackInfo info) {
        if (Options.WORKSHOP_BUTTON.get()) {
            addRenderableWidget(new Button(Options.TMCRASHES_BUTTON.get() ? 98 : 4, 4, 120, 20, new TextComponent(Workshop.NAME), button -> Workshop.enter(this)));
        }
    }
}

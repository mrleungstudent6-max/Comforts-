package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    private PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void changefix$addButton(CallbackInfo info) {
        if (Workshop.active()) {
            addRenderableWidget(new Button(98, 4, 120, 20, new TextComponent(Workshop.NAME), button -> Workshop.enter(this)));
        }
    }
}

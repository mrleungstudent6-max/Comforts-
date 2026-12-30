package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;

import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.gui.screen.Screen;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IngameMenuScreen.class)
public abstract class PauseScreenMixin extends Screen {

    private PauseScreenMixin(ITextComponent title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void changefix$addButton(CallbackInfo info) {
        if (Workshop.active()) {
            addButton(new Button(98, 4, 120, 20, new StringTextComponent(Workshop.NAME), button -> Workshop.enter(this)));
        }
    }
}

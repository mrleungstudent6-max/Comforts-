package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.WorkshopMode;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The button for the game mode writes its text itself. */
@Mixin(targets = "net.minecraft.client.gui.screen.CreateWorldScreen$2")
public abstract class GameModeButtonMixin {

    @Inject(method = "getMessage", at = @At("HEAD"), cancellable = true)
    private void changefix$text(CallbackInfoReturnable<ITextComponent> info) {
        if (WorkshopMode.selected) {
            info.setReturnValue(new TranslationTextComponent("options.generic_value", new TranslationTextComponent("selectWorld.gameMode"), new TranslationTextComponent("selectWorld.gameMode.change_fix")));
        }
    }
}

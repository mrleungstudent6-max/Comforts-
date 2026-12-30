package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;
import com.modpackresolve.workshop.WorkshopMode;
import net.minecraft.client.gui.screen.CreateWorldScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin {

    @Shadow
    private String resultFolder;

    @Shadow
    private ITextComponent gameModeHelp1;

    @Shadow
    private ITextComponent gameModeHelp2;

    /** The debug world has a game mode of its own. */
    @Unique
    private boolean changefix$debug;

    @Shadow
    private void updateGameModeHelp() {}

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void changefix$opened(CallbackInfo info) {
        WorkshopMode.selected = false;
    }

    /** The button goes from creative to survival; this mode is between the two. */
    @Inject(method = "setGameMode", at = @At("HEAD"), cancellable = true)
    private void changefix$addGameMode(@Coerce Object mode, CallbackInfo info) {
        String name = ((Enum<?>) mode).name();
        boolean wasDebug = changefix$debug;
        changefix$debug = name.equals("DEBUG");
        WorkshopMode.selected = name.equals("SURVIVAL") && !wasDebug && !WorkshopMode.selected;
        if (!WorkshopMode.selected) return;
        updateGameModeHelp();
        info.cancel();
    }

    @Inject(method = "updateGameModeHelp", at = @At("TAIL"))
    private void changefix$help(CallbackInfo info) {
        if (!WorkshopMode.selected) return;
        gameModeHelp1 = new TranslationTextComponent("selectWorld.gameMode.change_fix.line1");
        gameModeHelp2 = new TranslationTextComponent("selectWorld.gameMode.change_fix.line2");
    }

    @Inject(method = "onCreate", at = @At("HEAD"))
    private void changefix$create(CallbackInfo info) {
        Workshop.creating(WorkshopMode.selected ? resultFolder : null);
    }
}

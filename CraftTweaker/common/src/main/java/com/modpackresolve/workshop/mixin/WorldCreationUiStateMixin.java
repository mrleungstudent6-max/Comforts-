package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.WorkshopMode;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {

    @Shadow
    private Boolean allowCommands;

    @Shadow
    public abstract WorldCreationUiState.SelectedGameMode getGameMode();

    /** Like in creative, commands are on until the player switches them off. */
    @Inject(method = "isAllowCommands", at = @At("HEAD"), cancellable = true)
    private void changefix$allowCommands(CallbackInfoReturnable<Boolean> info) {
        if (allowCommands == null && getGameMode() == WorkshopMode.MODE) info.setReturnValue(true);
    }
}

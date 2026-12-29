package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;
import com.modpackresolve.workshop.WorkshopMode;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin {

    @Shadow
    @Final
    private WorldCreationUiState uiState;

    @Inject(method = "onCreate", at = @At("HEAD"))
    private void changefix$create(CallbackInfo info) {
        Workshop.creating(uiState.getGameMode() == WorkshopMode.MODE ? uiState.getTargetFolder() : null);
    }
}

package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.Workshop;
import com.modpackresolve.workshop.WorkshopMode;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin {

    @Shadow
    String resultFolder;

    @Shadow
    private boolean commands;

    @Shadow
    private boolean commandsChanged;

    @Shadow
    private CycleButton<?> modeButton;

    @Shadow
    private CycleButton<Boolean> commandsButton;

    /** The first list of values is that of the game modes. Not required: new worlds are more important. */
    @ModifyArg(method = "init", require = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;withValues([Ljava/lang/Object;)Lnet/minecraft/client/gui/components/CycleButton$Builder;"))
    private Object[] changefix$addGameMode(Object[] modes) {
        return WorkshopMode.with(modes);
    }

    @Inject(method = "onCreate", at = @At("HEAD"))
    private void changefix$create(CallbackInfo info) {
        Workshop.creating(WorkshopMode.is(modeButton.getValue()) ? resultFolder : null);
    }

    /** Like in creative, commands are on until the player switches them off. */
    @Inject(method = "setGameMode", at = @At("TAIL"))
    private void changefix$allowCommands(CallbackInfo info) {
        if (commandsChanged || !WorkshopMode.is(modeButton.getValue())) return;
        commands = true;
        commandsButton.setValue(true);
    }
}

package com.modpackresolve.workshop.mixin;

import com.modpackresolve.workshop.WorkshopMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public abstract class GameTabMixin {

    /** The first list of values is that of the game modes, the next one that of the difficulties. Not required: new worlds are more important. */
    @ModifyArg(method = "<init>", require = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;withValues([Ljava/lang/Object;)Lnet/minecraft/client/gui/components/AbstractCycleButton$Builder;"))
    private Object[] changefix$addGameMode(Object[] modes) {
        return WorkshopMode.with(modes);
    }
}

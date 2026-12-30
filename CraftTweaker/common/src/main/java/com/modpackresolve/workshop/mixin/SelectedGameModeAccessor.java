package com.modpackresolve.workshop.mixin;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The game modes on the screen for new worlds are an enum, so one more has to be made with its constructor. */
@Mixin(WorldCreationUiState.SelectedGameMode.class)
public interface SelectedGameModeAccessor {

    @Invoker("<init>")
    static WorldCreationUiState.SelectedGameMode changefix$create(String constant, int ordinal, String name, GameType gameType) {
        throw new AssertionError();
    }
}

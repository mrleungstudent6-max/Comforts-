package com.modpackresolve.workshop;

import com.modpackresolve.workshop.mixin.SelectedGameModeAccessor;
import java.util.Arrays;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.world.level.GameType;

/** The game mode "Change & Fix 5-in-1" on the screen for new worlds: creative, and the world is a workshop. */
public final class WorkshopMode {

    public static final WorldCreationUiState.SelectedGameMode MODE =
            SelectedGameModeAccessor.changefix$create("CHANGE_FIX", WorldCreationUiState.SelectedGameMode.values().length, "change_fix", GameType.CREATIVE);

    private WorkshopMode() {}

    public static Object[] with(Object[] modes) {
        Object[] all = Arrays.copyOf(modes, modes.length + 1);
        all[modes.length] = MODE;
        return all;
    }
}

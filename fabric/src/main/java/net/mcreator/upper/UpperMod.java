/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import net.fabricmc.api.ModInitializer;

public class UpperMod implements ModInitializer {

    @Override
    public void onInitialize() {
        LiftPillars.init();
    }
}

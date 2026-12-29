/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import lilypuree.decorative_blocks.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Moves items between two containers. Every loader has its own way to find containers, also those of other mods. */
public interface ItemMover {

    ItemMover INSTANCE = Services.load(ItemMover.class);

    /** The time between two items in ticks, the same as a hopper. */
    int INTERVAL = 8;

    /** Moves one item through the top of the lower container and the bottom of the upper one. */
    void moveOne(ServerLevel level, BlockPos from, BlockPos to);

    boolean isContainer(ServerLevel level, BlockPos pos);
}

/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

public class FabricItemMover implements ItemMover {

    private static Storage<ItemVariant> find(ServerLevel level, BlockPos pos, Direction side) {
        return ItemStorage.SIDED.find(level, pos, side);
    }

    @Override
    public void moveOne(ServerLevel level, BlockPos from, BlockPos to) {
        StorageUtil.move(find(level, from, Direction.UP), find(level, to, Direction.DOWN), item -> true, 1, null);
    }

    @Override
    public boolean isContainer(ServerLevel level, BlockPos pos) {
        return find(level, pos, Direction.UP) != null;
    }
}

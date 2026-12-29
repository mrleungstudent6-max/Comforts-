/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class NeoForgeItemMover implements ItemMover {

    private static ResourceHandler<ItemResource> find(ServerLevel level, BlockPos pos, Direction side) {
        return level.getCapability(Capabilities.Item.BLOCK, pos, side);
    }

    @Override
    public void moveOne(ServerLevel level, BlockPos from, BlockPos to) {
        ResourceHandlerUtil.move(find(level, from, Direction.UP), find(level, to, Direction.DOWN), item -> true, 1, null);
    }

    @Override
    public boolean isContainer(ServerLevel level, BlockPos pos) {
        return find(level, pos, Direction.UP) != null;
    }
}

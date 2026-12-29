/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

public class ForgeItemMover implements ItemMover {

    private static IItemHandler find(ServerLevel level, BlockPos pos, Direction side) {
        BlockEntity be = level.getBlockEntity(pos);
        return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).resolve().orElse(null);
    }

    @Override
    public void moveOne(ServerLevel level, BlockPos from, BlockPos to) {
        IItemHandler lower = find(level, from, Direction.UP);
        IItemHandler upper = find(level, to, Direction.DOWN);
        if (lower == null || upper == null) return;
        // 先模擬抽取 1 個，確認可以放入對方容器後才真正執行
        for (int i = 0; i < lower.getSlots(); i++) {
            ItemStack stack = lower.extractItem(i, 1, true);
            if (stack.isEmpty()) continue;
            for (int j = 0; j < upper.getSlots(); j++) {
                if (upper.insertItem(j, stack.copy(), true).isEmpty()) {
                    upper.insertItem(j, lower.extractItem(i, 1, false), false);
                    return;
                }
            }
        }
    }

    @Override
    public boolean isContainer(ServerLevel level, BlockPos pos) {
        return find(level, pos, Direction.UP) != null;
    }
}

/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import lilypuree.decorative_blocks.blocks.PillarBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lifts items from the container below to the container above. Pillars on top of each other work as one.
 */
public class LiftPillarBlock extends PillarBlock {

    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 2, 14), Block.box(4, 2, 4, 12, 14, 12), Block.box(2, 14, 2, 14, 16, 14));

    public LiftPillarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        level.scheduleTick(pos, this, ItemMover.INTERVAL);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, ItemMover.INTERVAL);
        if (level.getBlockState(pos.below()).getBlock() instanceof LiftPillarBlock) return;  // the lowest pillar does the work
        BlockPos top = pos.above();
        while (level.getBlockState(top).getBlock() instanceof LiftPillarBlock) top = top.above();
        ItemMover.INSTANCE.moveOne(level, pos.below(), top);
    }
}

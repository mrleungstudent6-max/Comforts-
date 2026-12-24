package com.blamejared.crafttweaker.mixin.common.access.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CauldronInteractions.class)
public interface AccessCauldronInteractions {
    
    @Invoker("fillWaterInteraction")
    static InteractionResult crafttweaker$fillWater(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        
        throw new AssertionError();
    }
    
    @Invoker("fillLavaInteraction")
    static InteractionResult crafttweaker$fillLava(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        
        throw new AssertionError();
    }
    
    @Invoker("fillPowderSnowInteraction")
    static InteractionResult crafttweaker$fillPowderSnow(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        
        throw new AssertionError();
    }
    
}

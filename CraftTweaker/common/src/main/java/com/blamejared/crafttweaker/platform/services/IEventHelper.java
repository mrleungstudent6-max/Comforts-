package com.blamejared.crafttweaker.platform.services;

import net.minecraft.world.item.ItemStack;
import java.util.OptionalInt;
import com.blamejared.crafttweaker.impl.fuel.FuelUtil;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.server.level.ServerPlayer;
import com.blamejared.crafttweaker.api.command.CommandUtilities;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.MapData;
import com.blamejared.crafttweaker.api.data.visitor.DataToTextComponentVisitor;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.item.attribute.ItemAttributeModifierBase;
import com.blamejared.crafttweaker.api.logging.CommonLoggers;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.natives.block.ExpandBlock;
import com.blamejared.crafttweaker.natives.block.ExpandBlockState;
import com.blamejared.crafttweaker.natives.entity.ExpandEntity;
import com.blamejared.crafttweaker.natives.entity.ExpandEntityType;
import com.blamejared.crafttweaker.natives.entity.type.player.ExpandPlayer;
import com.blamejared.crafttweaker.natives.world.ExpandBlockGetter;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public interface IEventHelper {
    
    Map<RecipeType<?>, List<Pair<IIngredient, Integer>>> BURN_TIMES = new HashMap<>();
    
    Set<Player> BLOCK_INFO_PLAYERS = new HashSet<>();
    Set<Player> ENTITY_INFO_PLAYERS = new HashSet<>();
    
    Map<IIngredient, List<Consumer<ItemAttributeModifierBase>>> ATTRIBUTE_MODIFIERS = new HashMap<>();
    
    default void setBurnTime(IIngredient ingredient, int burnTime, RecipeType<?> type) {
        
        getBurnTimes().computeIfAbsent(type, recipeType -> new ArrayList<>()).add(Pair.of(ingredient, burnTime));
    }
    
    default int getBurnTime(IItemStack stack) {
        
        return this.getBurnTime(stack, RecipeType.SMELTING);
    }
    
    default int getBurnTime(IItemStack stack, RecipeType<?> type) {
        
        return this.findBurnTime(stack.getInternal(), type).orElseGet(() -> isFast(type) ? FuelUtil.burnTime(stack.getInternal()) / 2 : FuelUtil.burnTime(stack.getInternal()));
    }
    
    /**
     * Finds the burn time that scripts gave to an item. The last one that matches is used.
     */
    default OptionalInt findBurnTime(ItemStack stack, RecipeType<?> type) {
        
        final OptionalInt exact = this.findExactBurnTime(stack, type);
        if(exact.isPresent() || !isFast(type)) {
            return exact;
        }
        // Items last half as long in these, unless a script says something else
        final OptionalInt smelting = this.findExactBurnTime(stack, RecipeType.SMELTING);
        return smelting.isPresent() ? OptionalInt.of(smelting.getAsInt() / 2) : smelting;
    }
    
    private OptionalInt findExactBurnTime(ItemStack stack, RecipeType<?> type) {
        
        final List<Pair<IIngredient, Integer>> times = this.getBurnTimes().getOrDefault(type, List.of());
        if(times.isEmpty()) {
            return OptionalInt.empty();
        }
        final IItemStack wrapped = IItemStack.of(stack);
        return times.stream()
                .filter(it -> it.getFirst().matches(wrapped))
                .mapToInt(Pair::getSecond)
                .reduce((first, second) -> second);
    }
    
    private static boolean isFast(RecipeType<?> type) {
        
        return type == RecipeType.BLASTING || type == RecipeType.SMOKING;
    }
    
    default Map<RecipeType<?>, List<Pair<IIngredient, Integer>>> getBurnTimes() {
        
        return BURN_TIMES;
    }
    
    default Map<IIngredient, List<Consumer<ItemAttributeModifierBase>>> getAttributeModifiers() {
        
        return ATTRIBUTE_MODIFIERS;
    }
    
    default boolean onBlockInteract(Player player, InteractionHand hand, BlockHitResult hitResult) {
        
        Level world = player.level();
        BlockPos pos = hitResult.getBlockPos();
        
        if(BLOCK_INFO_PLAYERS.contains(player)) {
            if(player instanceof ServerPlayer serverPlayer && hand == InteractionHand.MAIN_HAND) {
                BlockState state = world.getBlockState(pos);
                sendAndLog(player, Component.translatable("crafttweaker.command.info.block.name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString()));
                String blockCS = ExpandBlock.getCommandString(state.getBlock());
                String blockStateCS = ExpandBlockState.getCommandString(state);
                CommandUtilities.sendCopying(serverPlayer.createCommandSourceStack(), Component.translatable("crafttweaker.command.misc.block")
                        .append(": ")
                        .append(Component.literal(blockCS).withStyle(ChatFormatting.GREEN)), blockCS);
                CommandUtilities.sendCopying(serverPlayer.createCommandSourceStack(), Component.translatable("crafttweaker.command.misc.blockstate")
                        .append(": ")
                        .append(Component.literal(blockStateCS).withStyle(ChatFormatting.GREEN)), blockStateCS);
                if(!state.getProperties().isEmpty()) {
                    
                    sendAndLog(player, Component.translatable("crafttweaker.command.info.block.properties"));
                    state.getProperties()
                            .forEach(property -> sendAndLog(player, Component.literal("    " + property.getName())
                                    .withStyle(ChatFormatting.YELLOW)
                                    .append(Component.literal(": ").withStyle(ChatFormatting.WHITE))
                                    .append(Component.literal(state.getValue(property)
                                            .toString()).withStyle(ChatFormatting.AQUA))));
                }
                IData tileData = ExpandBlockGetter.getBlockEntityData(world, pos);
                if(!tileData.isEmpty()) {
                    sendAndLog(player, Component.translatable("crafttweaker.command.info.block.entity.data", tileData.accept(new DataToTextComponentVisitor("    ", 0))));
                }
            }
            return true;
        }
        return false;
    }
    
    default boolean onEntityInteract(Player player, InteractionHand hand, Entity target) {
        
        Level world = player.level();
        
        if(ENTITY_INFO_PLAYERS.contains(player)) {
            if(player instanceof ServerPlayer serverPlayer && hand == InteractionHand.MAIN_HAND) {
                sendAndLog(player, Component.translatable("crafttweaker.command.info.entity.name", ExpandEntity.getName(target)));
                sendAndLog(player, Component.translatable("crafttweaker.command.info.entity.type.bracket", ExpandEntityType.getCommandString(GenericUtil.uncheck(target.getType()))));
                
                MapData data = ExpandEntity.getData(target);
                if(!data.isEmpty()) {
                    sendAndLog(player, Component.translatable("crafttweaker.command.info.entity.data", data.accept(new DataToTextComponentVisitor("    ", 0))));
                }
            }
            return true;
        }
        return false;
    }
    
    private static void sendAndLog(Player player, MutableComponent component) {
        
        ExpandPlayer.sendMessage(player, component);
        CommonLoggers.api().info(component.getString());
    }
    
}

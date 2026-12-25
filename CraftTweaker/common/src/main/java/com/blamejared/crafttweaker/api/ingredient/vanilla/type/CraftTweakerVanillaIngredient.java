package com.blamejared.crafttweaker.api.ingredient.vanilla.type;

import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import com.blamejared.crafttweaker.api.ingredient.vanilla.serializer.CraftTweakerVanillaIngredientSerializer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public interface CraftTweakerVanillaIngredient {
    
    boolean test(@Nullable ItemStack stack);
    
    List<ItemStack> getMatchingStacks();
    
    boolean requiresTesting();
    
    boolean isEmpty();
    
    <T extends CraftTweakerVanillaIngredient> CraftTweakerVanillaIngredientSerializer<T> serializer();
    
    default Stream<Holder<Item>> items() {
        
        return getMatchingStacks().stream().filter(it -> !it.isEmpty()).map(ItemStack::getItemHolder).distinct();
    }
    
    default boolean singleton() {
        
        return false;
    }
    
}

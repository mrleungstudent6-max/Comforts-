package com.blamejared.crafttweaker.impl.brewing;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The changes that scripts made to brewing. They are kept outside of the vanilla {@link net.minecraft.world.item.alchemy.PotionBrewing},
 * because that is immutable and mod loaders extend it in different ways.
 */
public final class ScriptedBrewing {
    
    private static final List<Addition> ADDITIONS = new CopyOnWriteArrayList<>();
    private static final List<Removal> REMOVALS = new CopyOnWriteArrayList<>();
    
    private ScriptedBrewing() {}
    
    public static List<Addition> additions() {
        
        return ADDITIONS;
    }
    
    public static List<Removal> removals() {
        
        return REMOVALS;
    }
    
    public static boolean isReagent(final ItemStack reagent) {
        
        return !ADDITIONS.isEmpty() && ADDITIONS.stream().anyMatch(it -> it.reagent().matches(IItemStack.of(reagent)));
    }
    
    public static boolean isInput(final ItemStack input) {
        
        return !ADDITIONS.isEmpty() && ADDITIONS.stream().anyMatch(it -> it.input().matches(IItemStack.of(input)));
    }
    
    /**
     * Gets the output of the recipe that a script added for the items.
     */
    public static Optional<ItemStack> brew(final ItemStack input, final ItemStack reagent) {
        
        if(ADDITIONS.isEmpty() || input.isEmpty() || reagent.isEmpty()) {
            return Optional.empty();
        }
        final IItemStack inputStack = IItemStack.of(input);
        final IItemStack reagentStack = IItemStack.of(reagent);
        return ADDITIONS.stream()
                .filter(it -> it.reagent().matches(reagentStack) && it.input().matches(inputStack))
                .findFirst()
                .map(it -> it.output().getInternal().copy());
    }
    
    /**
     * Checks if a script removed the recipe that turns the input into the output.
     */
    public static boolean isRemoved(final ItemStack input, final ItemStack reagent, final ItemStack output) {
        
        return !REMOVALS.isEmpty() && REMOVALS.stream().anyMatch(it -> it.matches(input, reagent, output));
    }
    
    public static Optional<Holder<Potion>> potionOf(final ItemStack stack) {
        
        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion();
    }
    
    public record Addition(IItemStack output, IIngredient reagent, IIngredient input) {}
    
    @FunctionalInterface
    public interface Removal {
        
        boolean matches(ItemStack input, ItemStack reagent, ItemStack output);
        
        /**
         * Limits a removal to recipes that change the potion, so not those that turn a potion into a splash potion.
         */
        static Removal ofPotions(final Removal removal) {
            
            return (input, reagent, output) -> !potionOf(input).equals(potionOf(output)) && removal.matches(input, reagent, output);
        }
        
    }
    
}

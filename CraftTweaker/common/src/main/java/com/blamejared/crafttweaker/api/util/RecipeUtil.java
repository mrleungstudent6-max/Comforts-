package com.blamejared.crafttweaker.api.util;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

import java.util.List;

/**
 * Recipes no longer expose a single static result. This resolves one out of the recipe's displays instead.
 */
public final class RecipeUtil {
    
    private RecipeUtil() {}
    
    public static ResourceKey<Recipe<?>> key(final Identifier id) {
        
        return ResourceKey.create(Registries.RECIPE, id);
    }
    
    /**
     * Gets the item that the recipe is displayed as producing.
     *
     * @return The displayed result, or an empty stack if the recipe has a dynamic result.
     */
    public static ItemStack getResultItem(final Recipe<?> recipe) {
        
        final List<RecipeDisplay> displays = recipe.display();
        if(displays.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ContextMap context = new ContextMap.Builder()
                .withParameter(SlotDisplayContext.REGISTRIES, CraftTweakerAPI.getAccessibleElementsProvider().registryAccess())
                .create(SlotDisplayContext.CONTEXT);
        return displays.getFirst().result().resolveForFirstStack(context);
    }
    
}

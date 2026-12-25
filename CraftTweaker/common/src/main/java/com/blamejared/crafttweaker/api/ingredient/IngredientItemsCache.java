package com.blamejared.crafttweaker.api.ingredient;

/**
 * Ingredients remember their items once they are used, which is wrong after a script changes a tag. This keeps track of
 * when that happens, so ingredients know that they have to look up their items again.
 */
public final class IngredientItemsCache {
    
    private static volatile int generation = 0;
    
    private IngredientItemsCache() {}
    
    public static int generation() {
        
        return generation;
    }
    
    public static void invalidate() {
        
        generation++;
    }
    
}

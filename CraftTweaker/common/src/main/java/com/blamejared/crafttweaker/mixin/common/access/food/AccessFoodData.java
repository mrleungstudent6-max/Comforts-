package com.blamejared.crafttweaker.mixin.common.access.food;

import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FoodData.class)
public interface AccessFoodData {
    
    @Accessor("exhaustionLevel")
    float crafttweaker$getExhaustionLevel();
    
    @Accessor("exhaustionLevel")
    void crafttweaker$setExhaustionLevel(float exhaustionLevel);
    
}

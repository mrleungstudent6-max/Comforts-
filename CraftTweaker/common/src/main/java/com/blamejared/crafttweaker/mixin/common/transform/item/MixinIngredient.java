package com.blamejared.crafttweaker.mixin.common.transform.item;

import com.blamejared.crafttweaker.api.ingredient.IngredientItemsCache;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Ingredient.class)
public abstract class MixinIngredient {
    
    @Shadow
    @Nullable
    private List<Holder<Item>> items;
    
    @Unique
    private int crafttweaker$generation = IngredientItemsCache.generation();
    
    @Inject(method = "items", at = @At("HEAD"))
    private void crafttweaker$forgetOldItems(CallbackInfoReturnable<List<Holder<Item>>> cir) {
        
        final int current = IngredientItemsCache.generation();
        if(this.crafttweaker$generation != current) {
            this.crafttweaker$generation = current;
            this.items = null;
        }
    }
    
}

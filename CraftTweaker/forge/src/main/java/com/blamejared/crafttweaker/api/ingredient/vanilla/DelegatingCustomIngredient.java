package com.blamejared.crafttweaker.api.ingredient.vanilla;

import com.blamejared.crafttweaker.api.ingredient.vanilla.type.CraftTweakerVanillaIngredient;
import com.blamejared.crafttweaker.api.ingredient.vanilla.serializer.CraftTweakerVanillaIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;
import com.mojang.serialization.MapCodec;

import java.util.stream.Stream;

/**
 * Makes an ingredient of CraftTweaker usable in Forge.
 */
public final class DelegatingCustomIngredient<T extends CraftTweakerVanillaIngredient> extends AbstractIngredient {
    
    private final T internal;
    
    public DelegatingCustomIngredient(T internal) {
        
        this.internal = internal;
    }
    
    public T internal() {
        
        return this.internal;
    }
    
    @Override
    public boolean test(ItemStack stack) {
        
        return stack != null && this.internal().test(stack);
    }
    
    @Override
    public Stream<Holder<Item>> items() {
        
        return this.internal().items();
    }
    
    @Override
    public boolean isSimple() {
        
        return !this.internal().requiresTesting();
    }
    
    @Override
    public IIngredientSerializer<? extends Ingredient> serializer() {
        
        return CraftTweakerIngredients.Serializers.of(this.internal().serializer());
    }
    
    @Override
    public boolean equals(Object o) {
        
        return this == o || o instanceof final DelegatingCustomIngredient<?> other && this.internal().equals(other.internal());
    }
    
    @Override
    public int hashCode() {
        
        return this.internal().hashCode();
    }
    
    /**
     * Serializes the ingredients that wrap the given kind of ingredient.
     */
    public record Serializer<T extends CraftTweakerVanillaIngredient>(CraftTweakerVanillaIngredientSerializer<T> delegate, MapCodec<DelegatingCustomIngredient<T>> codec)
            implements IIngredientSerializer<DelegatingCustomIngredient<T>> {
        
        public Serializer(CraftTweakerVanillaIngredientSerializer<T> delegate) {
            
            this(delegate, delegate.codec().xmap(CraftTweakerIngredients.Ingredients::of, DelegatingCustomIngredient::internal));
        }
        
        @Override
        public void write(RegistryFriendlyByteBuf buffer, DelegatingCustomIngredient<T> value) {
            
            this.delegate().streamCodec().encode(buffer, value.internal());
        }
        
        @Override
        public DelegatingCustomIngredient<T> read(RegistryFriendlyByteBuf buffer) {
            
            return CraftTweakerIngredients.Ingredients.of(this.delegate().streamCodec().decode(buffer));
        }
        
    }
    
}

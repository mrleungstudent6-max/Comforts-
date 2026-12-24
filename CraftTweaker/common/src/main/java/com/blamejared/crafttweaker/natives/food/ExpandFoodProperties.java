package com.blamejared.crafttweaker.natives.food;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import org.openzen.zencode.java.ZenCodeType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Represents the properties of a food item.
 *
 * @docParam this FoodProperties.create(1, 1.0, true, 1.0)
 */
@ZenRegister
@Document("vanilla/api/food/FoodProperties")
@NativeTypeRegistration(value = FoodProperties.class, zenCodeName = "crafttweaker.api.food.FoodProperties")
public class ExpandFoodProperties {
    
    /**
     * Creates a new food properties.
     *
     * @param nutrition    The nutrition value.
     * @param saturation   The saturation value.
     * @param canAlwaysEat Whether the food can always be eaten.
     * @param eatSeconds   The number of seconds it takes to eat the food.
     *
     * @return The new food properties.
     */
    @ZenCodeType.StaticExpansionMethod
    public static FoodProperties create(int nutrition, float saturation, boolean canAlwaysEat) {
        
        return new FoodProperties(nutrition, saturation, canAlwaysEat);
    }
    
    /**
     * Gets the nutrition value of the food properties.
     *
     * @return The nutrition value.
     */
    @ZenCodeType.Getter("nutrition")
    public static int nutrition(FoodProperties internal) {
        
        return internal.nutrition();
    }
    
    /**
     * Creates a new food properties based on this instance, with the given nutrition value.
     *
     * @param nutrition The new nutrition value.
     *
     * @return The new food properties.
     */
    @ZenCodeType.Method
    public static FoodProperties withNutrition(FoodProperties internal, int nutrition) {
        
        return new FoodProperties(nutrition, internal.saturation(), internal.canAlwaysEat());
    }
    
    /**
     * Gets the saturation modifier of the food properties.
     *
     * @return The saturation modifier.
     */
    @ZenCodeType.Getter("saturationModifier")
    public static float saturation(FoodProperties internal) {
        
        return internal.saturation();
    }
    
    /**
     * Creates a new food properties based on this instance, with the given saturation modifier.
     *
     * @param saturation The new saturation modifier.
     *
     * @return The new food properties.
     */
    @ZenCodeType.Method
    public static FoodProperties withSaturation(FoodProperties internal, float saturation) {
        
        return new FoodProperties(internal.nutrition(), saturation, internal.canAlwaysEat());
    }
    
    /**
     * Gets whether the food can always be eaten.
     *
     * @return Whether the food can always be eaten.
     */
    @ZenCodeType.Getter("canAlwaysEat")
    public static boolean canAlwaysEat(FoodProperties internal) {
        
        return internal.canAlwaysEat();
    }
    
    /**
     * Creates a new food properties based on this instance, with the given can always eat value.
     *
     * @param canAlwaysEat The new can always eat value.
     *
     * @return The new food properties.
     */
    @ZenCodeType.Method
    public static FoodProperties withCanAlwaysEat(FoodProperties internal, boolean canAlwaysEat) {
        
        return new FoodProperties(internal.nutrition(), internal.saturation(), canAlwaysEat);
    }
    
    /**
     * A builder to help create new food properties.
     *
     * @docParam this FoodProperties.Builder.of()
     */
    @ZenRegister
    @Document("vanilla/api/food/FoodPropertiesBuilder")
    @NativeTypeRegistration(value = FoodProperties.Builder.class, zenCodeName = "crafttweaker.api.food.FoodPropertiesBuilder")
    public static class ExpandFoodPropertiesBuilder {
        
        /**
         * Creates a new food properties builder.
         *
         * @return The new food properties builder.
         */
        @ZenCodeType.StaticExpansionMethod
        public static FoodProperties.Builder of() {
            
            return new FoodProperties.Builder();
        }
        
        /**
         * Sets the nutrition value of the food properties.
         *
         * @param nutrition The new nutrition value.
         *
         * @return this builder for chaining.
         */
        @ZenCodeType.Method
        public static FoodProperties.Builder nutrition(FoodProperties.Builder internal, int nutrition) {
            
            return internal.nutrition(nutrition);
        }
        
        /**
         * Sets the saturation modifier of the food properties.
         *
         * @param saturationModifier The new saturation modifier.
         *
         * @return this builder for chaining.
         */
        @ZenCodeType.Method
        public static FoodProperties.Builder saturationModifier(FoodProperties.Builder internal, float saturationModifier) {
            
            return internal.saturationModifier(saturationModifier);
        }
        
        /**
         * Builds the food properties.
         *
         * @return The new food properties.
         */
        @ZenCodeType.Method
        @ZenCodeType.Caster(implicit = true)
        public static FoodProperties build(FoodProperties.Builder internal) {
            
            return internal.build();
        }
        
        /**
         * Sets the always edible value of the food properties.
         *
         * @return this builder for chaining.
         */
        @ZenCodeType.Method
        public static FoodProperties.Builder alwaysEdible(FoodProperties.Builder internal) {
            
            return internal.alwaysEdible();
        }
        
    }
    
    /**
     * Represents a possible effect of the food properties.
     */
    
}

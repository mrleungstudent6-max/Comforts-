package com.blamejared.crafttweaker.impl.fuel;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConditionalValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.Quotient;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

public final class FuelUtil {
    
    private FuelUtil() {}
    
    public static CookingFuel create(final int burnTime) {
        
        return new CookingFuel(new ResolvableInt.Constant(burnTime), ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER));
    }
    
    /**
     * Gets the burn time that the component of an item gives in a normal furnace.
     */
    public static int burnTime(final ItemStack stack) {
        
        final CookingFuel fuel = stack.get(DataComponents.COOKING_FUEL);
        if(fuel == null) {
            return 0;
        }
        return switch(fuel.burnTime()) {
            case ResolvableInt.Constant constant -> constant.value();
            case ResolvableInt.Reference reference -> CraftTweakerAPI.getAccessibleElementsProvider()
                    .registryAccess()
                    .lookup(Registries.CONTEXT_INT_PROVIDER)
                    .flatMap(it -> it.get(reference.key()))
                    .map(Holder::value)
                    .map(FuelUtil::evaluate)
                    .orElse(0);
        };
    }
    
    /**
     * Evaluates the kind of provider that fuels use. There is no furnace here, so conditions (which check for a fast furnace) are false.
     */
    private static int evaluate(final ContextIntProvider provider) {
        
        return switch(provider) {
            case ConstantValue constant -> constant.value();
            case ConditionalValue conditional -> evaluate(conditional.onFalse().value());
            case Quotient quotient -> {
                final int divisor = evaluate(quotient.right().value());
                yield divisor == 0 ? 0 : evaluate(quotient.left().value()) / divisor;
            }
            default -> 0;
        };
    }
    
}

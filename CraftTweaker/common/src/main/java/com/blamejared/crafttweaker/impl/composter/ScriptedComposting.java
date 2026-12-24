package com.blamejared.crafttweaker.impl.composter;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * The chances that scripts gave to compostable items. The component can only have a constant or a reference to something in a data pack, so the
 * chance is looked up with the instance of the component.
 */
public final class ScriptedComposting {
    
    private static final Map<ResourceKey<ContextIntProvider>, Double> VANILLA = Map.of(
            ContextIntProviders.COMPOSTABLE_LOW, 0.3,
            ContextIntProviders.COMPOSTABLE_LOW_MEDIUM, 0.5,
            ContextIntProviders.COMPOSTABLE_MEDIUM, 0.65,
            ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH, 0.85,
            ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE, 1.0
    );
    private static final Map<Compostable, Double> CHANCES = Collections.synchronizedMap(new IdentityHashMap<>());
    
    private ScriptedComposting() {}
    
    public static Compostable create(final double chance) {
        
        final Compostable compostable = new Compostable(new ResolvableInt.Constant(1));
        CHANCES.put(compostable, chance);
        return compostable;
    }
    
    public static void forget(final Compostable compostable) {
        
        CHANCES.remove(compostable);
    }
    
    /**
     * Gets the chance that a script gave.
     */
    public static OptionalDouble scriptedChance(final Compostable compostable) {
        
        final Double chance = CHANCES.get(compostable);
        return chance == null ? OptionalDouble.empty() : OptionalDouble.of(chance);
    }
    
    /**
     * Gets the chance of a component, if it is known without a composter.
     */
    public static OptionalDouble chance(final Compostable compostable) {
        
        final OptionalDouble scripted = scriptedChance(compostable);
        if(scripted.isPresent()) {
            return scripted;
        }
        return switch(compostable.layers()) {
            case ResolvableInt.Constant constant -> OptionalDouble.of(Math.clamp(constant.value(), 0, 1));
            case ResolvableInt.Reference reference -> VANILLA.containsKey(reference.key()) ? OptionalDouble.of(VANILLA.get(reference.key())) : OptionalDouble.empty();
        };
    }
    
}

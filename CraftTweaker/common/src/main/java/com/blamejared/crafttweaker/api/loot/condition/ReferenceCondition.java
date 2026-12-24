package com.blamejared.crafttweaker.api.loot.condition;

import net.minecraft.world.level.storage.loot.ValidationContext;
import org.jetbrains.annotations.Nullable;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Checks a predicate of a data pack, which is looked up when it is used. Only scripts use this, so it can not be saved.
 */
public record ReferenceCondition(ResourceKey<LootItemCondition> key) implements LootItemCondition {
    
    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        
        throw new UnsupportedOperationException("References made by scripts can not be saved");
    }
    
    // Only known when it is tested
    @Nullable
    @Override
    public Boolean constantValue(final LootItemCondition.ConstantConditionEvaluationContext context) {
        
        return null;
    }
    
    @Override
    public boolean test(final LootContext context) {
        
        return context.getResolver()
                .lookupOrThrow(Registries.PREDICATE)
                .get(this.key)
                .map(Holder::value)
                .filter(it -> it.test(context))
                .isPresent();
    }
    
    @Override
    public void validate(final ValidationContext context) {}
    
}

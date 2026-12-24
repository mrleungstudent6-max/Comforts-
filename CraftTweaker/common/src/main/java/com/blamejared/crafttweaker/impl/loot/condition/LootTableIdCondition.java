package com.blamejared.crafttweaker.impl.loot.condition;

import net.minecraft.world.level.storage.loot.ValidationContext;
import org.jetbrains.annotations.Nullable;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.impl.loot.ILootTableIdHolder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public record LootTableIdCondition(Identifier tableId) implements LootItemCondition {
    
    public static final MapCodec<LootTableIdCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("table_id").forGetter(LootTableIdCondition::tableId)
    ).apply(instance, LootTableIdCondition::new));
    
    public static Builder builder(final Identifier id) {
        
        return () -> new LootTableIdCondition(id);
    }
    
    @Override
    public MapCodec<LootTableIdCondition> codec() {
        
        return CODEC;
    }
    
    // Only known when it is tested
    @Nullable
    @Override
    public Boolean constantValue(final LootItemCondition.ConstantConditionEvaluationContext context) {
        
        return null;
    }
    
    @Override
    public boolean test(final LootContext lootContext) {
        
        return this.tableId().equals(GenericUtil.<ILootTableIdHolder> uncheck(lootContext).crafttweaker$tableId());
    }
    
    @Override
    public void validate(final ValidationContext context) {}
    
}

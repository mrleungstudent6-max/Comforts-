package com.blamejared.crafttweaker.impl.loot.condition;

import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.impl.loot.ILootTableIdHolder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public record LootTableIdCondition(ResourceLocation tableId) implements LootItemCondition {
    
    public static final MapCodec<LootTableIdCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("table_id").forGetter(LootTableIdCondition::tableId)
    ).apply(instance, LootTableIdCondition::new));
    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);
    
    public static Builder builder(final ResourceLocation id) {
        
        return () -> new LootTableIdCondition(id);
    }
    
    @Override
    public LootItemConditionType getType() {
        
        return TYPE;
    }
    
    @Override
    public boolean test(final LootContext lootContext) {
        
        return this.tableId().equals(GenericUtil.<ILootTableIdHolder> uncheck(lootContext).crafttweaker$tableId());
    }
    
}

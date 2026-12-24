package com.blamejared.crafttweaker.impl.loot.condition;

import net.minecraft.world.level.storage.loot.ValidationContext;
import org.jetbrains.annotations.Nullable;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.impl.loot.ILootTableIdHolder;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.regex.Pattern;

public record LootTableIdRegexCondition(Pattern regex) implements LootItemCondition {
    
    public static final MapCodec<LootTableIdRegexCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.PATTERN.fieldOf("pattern").forGetter(LootTableIdRegexCondition::regex)
    ).apply(instance, LootTableIdRegexCondition::new));
    
    public static Builder builder(final Pattern id) {
        
        return () -> new LootTableIdRegexCondition(id);
    }
    
    public static Builder builder(final String id) {
        
        return builder(Pattern.compile(id));
    }
    
    @Override
    public MapCodec<LootTableIdRegexCondition> codec() {
        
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
        
        return this.regex().matcher(GenericUtil.<ILootTableIdHolder>uncheck(lootContext).crafttweaker$tableId().toString()).matches();
    }
    
    @Override
    public void validate(final ValidationContext context) {}
    
}

package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.loot.tweak.CustomLootCondition;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.Nullable;

public final class ScriptLootCondition implements LootItemCondition {
    
    private static final ScriptObjects<ScriptLootCondition> OBJECTS = new ScriptObjects<>();
    public static final MapCodec<ScriptLootCondition> CODEC = OBJECTS.codec(it -> it.id);
    
    private final int id = OBJECTS.nextId();
    private final CustomLootCondition condition;
    
    public ScriptLootCondition(final CustomLootCondition condition) {
        
        this.condition = condition;
        OBJECTS.add(this.id, this);
    }
    
    public int id() {
        
        return this.id;
    }
    
    @Override
    public MapCodec<ScriptLootCondition> codec() {
        
        return CODEC;
    }
    
    // Only known when it is tested
    @Nullable
    @Override
    public Boolean constantValue(final LootItemCondition.ConstantConditionEvaluationContext context) {
        
        return null;
    }
    
    @Override
    public void validate(final ValidationContext context) {}
    
    @Override
    public boolean test(final LootContext context) {
        
        try {
            return this.condition.test(context);
        } catch(final RuntimeException e) {
            CraftTweakerAPI.getLogger("LootTweaker").error("A loot condition of a script failed", e);
            return false;
        }
    }
    
}

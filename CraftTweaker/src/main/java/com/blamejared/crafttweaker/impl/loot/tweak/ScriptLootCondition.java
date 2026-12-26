package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.conditions.ILootCondition;
import net.minecraft.loot.LootConditionType;

import java.util.function.Predicate;

public final class ScriptLootCondition implements ILootCondition {
    
    private static final ScriptObjects<ScriptLootCondition> OBJECTS = new ScriptObjects<>();
    public static final LootConditionType TYPE = new LootConditionType(OBJECTS.serializer(it -> it.id));
    
    private final int id = OBJECTS.nextId();
    private final Predicate<LootContext> condition;
    
    public ScriptLootCondition(final Predicate<LootContext> condition) {
        
        this.condition = condition;
        OBJECTS.add(this.id, this);
    }
    
    public int id() {
        
        return this.id;
    }
    
    @Override
    public LootConditionType func_230419_b_() {
        
        return TYPE;
    }
    
    @Override
    public boolean test(final LootContext context) {
        
        try {
            return this.condition.test(context);
        } catch(final RuntimeException | LinkageError e) {
            CraftTweakerAPI.logThrowing("[LootTweaker] A loot condition of a script failed", e);
            return false;
        }
    }
    
}

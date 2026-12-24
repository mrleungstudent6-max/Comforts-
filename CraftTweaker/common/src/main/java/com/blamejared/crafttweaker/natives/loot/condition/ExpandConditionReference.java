package com.blamejared.crafttweaker.natives.loot.condition;

import com.blamejared.crafttweaker.api.loot.condition.ReferenceCondition;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/loot/condition/ConditionReferenceLootCondition")
@NativeTypeRegistration(value = ReferenceCondition.class, zenCodeName = "crafttweaker.api.loot.condition.ConditionReferenceLootCondition")
public final class ExpandConditionReference {
    
    @ZenCodeType.StaticExpansionMethod
    public static LootItemCondition.Builder create(final Identifier name) {
        
        final ReferenceCondition condition = new ReferenceCondition(ResourceKey.create(Registries.PREDICATE, name));
        return () -> condition;
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static LootItemCondition.Builder create(final String name) {
        
        return create(Identifier.parse(name));
    }
    
}

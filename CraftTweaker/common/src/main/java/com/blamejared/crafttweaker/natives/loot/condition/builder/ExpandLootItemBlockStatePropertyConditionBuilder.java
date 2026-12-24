package com.blamejared.crafttweaker.natives.loot.condition.builder;

import com.blamejared.crafttweaker.api.loot.condition.BlockStatePropertyConditionBuilder;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/loot/condition/builder/BlockStatePropertyLootConditionBuilder")
@NativeTypeRegistration(value = BlockStatePropertyConditionBuilder.class, zenCodeName = "crafttweaker.api.loot.condition.builder.BlockStatePropertyLootConditionBuilder")
public final class ExpandLootItemBlockStatePropertyConditionBuilder {
    
    @ZenCodeType.Method
    public static BlockStatePropertyConditionBuilder properties(final BlockStatePropertyConditionBuilder builder, final StatePropertiesPredicate.Builder predicate) {
        
        return builder.setProperties(predicate);
    }
    
}

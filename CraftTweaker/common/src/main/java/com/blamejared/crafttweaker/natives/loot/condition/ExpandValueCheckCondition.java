package com.blamejared.crafttweaker.natives.loot.condition;

import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.IntValueCheck;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.IntRangePredicate;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/loot/condition/ValueCheckLootCondition")
@NativeTypeRegistration(value = IntValueCheck.class, zenCodeName = "crafttweaker.api.loot.condition.ValueCheckLootCondition")
public final class ExpandValueCheckCondition {
    
    @ZenCodeType.StaticExpansionMethod
    public static LootItemCondition.Builder create(final ContextFloatProvider provider, final IntRangePredicate range) {
        
        return IntValueCheck.hasValue(ContextIntProviders.fromFloat(ContextFloatProviders.round(Holder.direct(provider))), range);
    }
    
}

package com.blamejared.crafttweaker.natives.loot;

import net.minecraft.world.level.storage.loot.IntRangePredicate;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/loot/IntRange")
@NativeTypeRegistration(value = IntRangePredicate.class, zenCodeName = "crafttweaker.api.loot.IntRange")
public final class ExpandIntRange {
    
    @ZenCodeType.StaticExpansionMethod
    public static IntRangePredicate exactly(final int value) {
        
        return IntRangePredicate.exact(value);
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static IntRangePredicate between(final int min, final int max) {
        
        return IntRangePredicate.range(min, max);
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static IntRangePredicate atLeast(final int min) {
        
        return IntRangePredicate.lowerBound(min);
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static IntRangePredicate atMost(final int max) {
        
        return IntRangePredicate.upperBound(max);
    }
    
}

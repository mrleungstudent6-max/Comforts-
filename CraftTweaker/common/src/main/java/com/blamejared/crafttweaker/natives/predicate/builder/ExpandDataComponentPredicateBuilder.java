package com.blamejared.crafttweaker.natives.predicate.builder;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentType;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/predicate/builder/DataComponentPredicateBuilder")
@NativeTypeRegistration(value = DataComponentExactPredicate.Builder.class, zenCodeName = "crafttweaker.api.predicate.builder.DataComponentPredicateBuilder")
public class ExpandDataComponentPredicateBuilder {
    
    @ZenCodeType.StaticExpansionMethod
    public static DataComponentExactPredicate empty() {
        
        return DataComponentExactPredicate.EMPTY;
    }
    
    @ZenCodeType.Method
    public static <T> DataComponentExactPredicate.Builder expect(final DataComponentExactPredicate.Builder internal, Class<T> tClass, DataComponentType<? super T> type, T value) {
        
        return internal.expect(type, value);
    }
    
    @ZenCodeType.Method
    public static DataComponentExactPredicate build(final DataComponentExactPredicate.Builder internal) {
        
        return internal.build();
    }
    
}

package com.blamejared.crafttweaker.natives.util;

import com.blamejared.crafttweaker_annotations.annotations.BracketEnum;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.util.TriState;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/util/TriState")
@NativeTypeRegistration(value = TriState.class, zenCodeName = "crafttweaker.api.util.TriState")
@BracketEnum("minecraft:tristate")
public class ExpandTriState {
    
    @ZenCodeType.Getter("isFalse")
    public static boolean isFalse(TriState internal) {
        
        return internal == TriState.FALSE;
    }
    
    @ZenCodeType.Getter("isDefault")
    public static boolean isDefault(TriState internal) {
        
        return internal == TriState.DEFAULT;
    }
    
    @ZenCodeType.Getter("isTrue")
    public static boolean isTrue(TriState internal) {
        
        return internal == TriState.TRUE;
    }
    
}

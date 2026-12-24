package com.blamejared.crafttweaker.natives.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraftforge.common.util.HasResult;
import net.minecraftforge.common.util.Result;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("forge/api/event/HasResult")
@NativeTypeRegistration(value = HasResult.class, zenCodeName = "crafttweaker.forge.api.event.HasResult")
public class ExpandHasResult {
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("result")
    public static Result getResult(HasResult internal) {
        
        return internal.getResult();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Setter("result")
    public static void setResult(HasResult internal, Result result) {
        
        internal.setResult(result);
    }
    
    @ZenCodeType.Method
    public static void setAllow(HasResult internal) {
        
        internal.setResult(Result.ALLOW);
    }
    
    @ZenCodeType.Method
    public static void setDeny(HasResult internal) {
        
        internal.setResult(Result.DENY);
    }
    
    @ZenCodeType.Method
    public static void setDefault(HasResult internal) {
        
        internal.setResult(Result.DEFAULT);
    }
    
}

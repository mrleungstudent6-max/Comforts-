package com.blamejared.crafttweaker.natives.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.event.ForgeEventCancellationCarrier;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraftforge.eventbus.api.event.characteristic.Cancellable;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("forge/api/event/Cancellable")
@NativeTypeRegistration(value = Cancellable.class, zenCodeName = "crafttweaker.forge.api.event.Cancellable")
public class ExpandCancellable {
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("canceled")
    public static boolean isCanceled(Cancellable internal) {
        
        return ForgeEventCancellationCarrier.of().isCanceled(internal);
    }
    
    @ZenCodeType.Method
    public static void cancel(Cancellable internal) {
        
        ForgeEventCancellationCarrier.of().cancel(internal);
    }
    
}

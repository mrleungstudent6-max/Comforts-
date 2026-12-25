package com.blamejared.crafttweaker.natives.event.tick;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.LogicalSide;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("forge/api/event/tick/TickEvent")
@NativeTypeRegistration(value = TickEvent.class, zenCodeName = "crafttweaker.forge.api.event.tick.TickEvent")
public class ExpandTickEvent {
    
    @ZenCodeType.Getter("side")
    public static LogicalSide getSide(TickEvent internal) {
        
        return internal.side;
    }
    
    @ZenCodeType.Getter("isStart")
    public static boolean isStart(TickEvent internal) {
        
        return internal.phase == TickEvent.Phase.START;
    }
    
    @ZenCodeType.Getter("isEnd")
    public static boolean isEnd(TickEvent internal) {
        
        return !isStart(internal);
    }
    
}

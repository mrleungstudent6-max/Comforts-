package com.blamejared.crafttweaker.natives.event.anvil;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.NeoForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.neoforged.neoforge.event.entity.player.AnvilCraftEvent;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@ZenEvent
@Document("neoforge/api/event/anvil/AnvilRepairEvent")
@NativeTypeRegistration(value = AnvilCraftEvent.Post.class, zenCodeName = "crafttweaker.neoforge.api.event.anvil.AnvilRepairEvent")
public class ExpandAnvilRepairEvent {
    
    @ZenEvent.Bus
    public static final IEventBus<AnvilCraftEvent.Post> BUS = IEventBus.direct(
            AnvilCraftEvent.Post.class,
            NeoForgeEventBusWire.of()
    );
    
    @ZenCodeType.Getter("output")
    public static IItemStack getOutput(AnvilCraftEvent.Post internal) {
        
        return IItemStack.of(internal.getOutput());
    }
    
    @ZenCodeType.Getter("left")
    public static IItemStack getLeft(AnvilCraftEvent.Post internal) {
        
        return IItemStack.of(internal.getLeft());
    }
    
    @ZenCodeType.Getter("right")
    public static IItemStack getRight(AnvilCraftEvent.Post internal) {
        
        return IItemStack.of(internal.getRight());
    }
    
}

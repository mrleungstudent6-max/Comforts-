package com.blamejared.crafttweaker.natives.event.block;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.event.NeoForgeEventCancellationCarrier;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.NeoForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@ZenEvent
@Document("neoforge/api/event/block/BlockBreakEvent")
@NativeTypeRegistration(value = BreakBlockEvent.class, zenCodeName = "crafttweaker.neoforge.api.event.block.BlockBreakEvent")
public class ExpandBlockBreakEvent {
    
    @ZenEvent.Bus
    public static final IEventBus<BreakBlockEvent> BUS = IEventBus.cancelable(
            BreakBlockEvent.class,
            NeoForgeEventBusWire.of(),
            NeoForgeEventCancellationCarrier.of()
    );
    
    @ZenCodeType.Getter("player")
    public static Player getPlayer(BreakBlockEvent internal) {
        
        return internal.getPlayer();
    }
    
}

package com.blamejared.crafttweaker.natives.event.entity.teleport;

import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.event.NeoForgeEventCancellationCarrier;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.NeoForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@ZenEvent
@Document("neoforge/api/event/entity/teleport/ChorusFruitTeleportEvent")
@NativeTypeRegistration(value = EntityTeleportEvent.ItemConsumption.class, zenCodeName = "crafttweaker.neoforge.api.event.entity.teleport.ChorusFruitTeleportEvent")
public class ExpandChorusFruitTeleportEvent {
    
    @ZenEvent.Bus
    public static final IEventBus<EntityTeleportEvent.ItemConsumption> BUS = IEventBus.cancelable(
            EntityTeleportEvent.ItemConsumption.class,
            NeoForgeEventBusWire.of(),
            NeoForgeEventCancellationCarrier.of()
    );
    
    
    @ZenCodeType.Getter("livingEntity")
    public static LivingEntity getEntityLiving(EntityTeleportEvent.ItemConsumption internal) {
        
        return internal.getEntityLiving();
    }
    
    /**
     * Gets the item that teleports the entity, which is not always a chorus fruit.
     */
    @ZenCodeType.Getter("item")
    public static IItemStack getItem(EntityTeleportEvent.ItemConsumption internal) {
        
        return IItemStack.of(internal.getConsumedItem());
    }
    
}

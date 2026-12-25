package com.blamejared.crafttweaker.impl.event;

import com.blamejared.crafttweaker.api.tag.TagLoadResult;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.tag.CraftTweakerTagRegistry;
import com.blamejared.crafttweaker.impl.network.packet.ClientBoundPackets;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@EventBusSubscriber(modid = CraftTweakerConstants.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class CTModEventHandler {
    
    @SubscribeEvent
    public static void registerPackets(RegisterPayloadHandlersEvent event) {
        
        PayloadRegistrar registrar = event.registrar(CraftTweakerConstants.MOD_ID)
                .versioned(CraftTweakerConstants.NETWORK_VERSION_STRING);
        
        for(ClientBoundPackets msg : ClientBoundPackets.values()) {
            registrar.playToClient(msg.type(), msg.streamCodec(), (payload, context) -> context.enqueueWork(payload::handle));
        }
    }
    
    /**
     * Creates a fake tag registry for mods using CraftTweaker in their own DataGen.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void gatherData(GatherDataEvent event) {
        
        final List<TagLoadResult<?>> loadResults = new ArrayList<>();
        for(RegistryDataLoader.RegistryData<?> data : RegistryDataLoader.WORLDGEN_REGISTRIES) {
            loadResults.add(new TagLoadResult<>(data.key(), new HashMap<>()));
        }
        for(Registry<?> registry : BuiltInRegistries.REGISTRY) {
            loadResults.add(new TagLoadResult<>(registry.key(), new HashMap<>()));
        }
        CraftTweakerTagRegistry.INSTANCE.bind(loadResults);
    }
    
}

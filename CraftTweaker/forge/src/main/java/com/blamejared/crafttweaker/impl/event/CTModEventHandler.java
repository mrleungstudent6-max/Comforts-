package com.blamejared.crafttweaker.impl.event;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.Priority;
import com.blamejared.crafttweaker.api.tag.TagLoadResult;
import com.blamejared.crafttweaker.api.tag.CraftTweakerTagRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraftforge.data.event.GatherDataEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CTModEventHandler {
    
    public static void init(final BusGroup bus) {
        
        GatherDataEvent.getBus(bus).addListener(Priority.HIGHEST, CTModEventHandler::gatherData);
    }
    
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

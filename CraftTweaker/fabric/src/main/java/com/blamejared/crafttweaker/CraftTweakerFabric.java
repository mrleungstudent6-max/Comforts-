package com.blamejared.crafttweaker;

import java.util.Collection;
import com.tmcrashes.TmCrashes;
import com.blamejared.crafttweaker.api.item.IItemStack;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.minecraft.server.packs.PackType;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import com.blamejared.crafttweaker.impl.loot.modifier.LootModifierManagerReloadListener;
import com.blamejared.crafttweaker.impl.entity.FabricEntityData;
import com.blamejared.crafttweaker.api.util.sequence.SequenceManager;
import com.blamejared.crafttweaker.api.util.sequence.SequenceType;
import com.blamejared.crafttweaker.impl.network.packet.ClientBoundPackets;
import com.blamejared.crafttweaker.platform.FabricRegistryHelper;
import com.blamejared.crafttweaker.platform.Services;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

public class CraftTweakerFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        
        CraftTweakerCommon.init();
        FabricRegistryHelper.init();
        FabricEntityData.init();
        ResourceLoader.get(PackType.SERVER_DATA)
                .registerReloadListener(LootModifierManagerReloadListener.RELOAD_LISTENER_ID, new LootModifierManagerReloadListener());
        // Fuels do not depend on the recipe type here
        FuelValueEvents.BUILD.register((builder, context) -> Services.EVENT.getBurnTimes()
                .values()
                .stream()
                .flatMap(Collection::stream)
                .forEach(pair -> {
                    for(IItemStack stack : pair.getFirst().getItems()) {
                        builder.add(stack.getDefinition(), pair.getSecond());
                    }
                }));
        CraftTweakerCommon.getPluginManager().loadPlugins();
        
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CraftTweakerCommon.registerCommands(dispatcher, environment);
        });
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if(Services.EVENT.onBlockInteract(player, hand, hitResult)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if(Services.EVENT.onEntityInteract(player, hand, entity)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        
        ServerTickEvents.START_LEVEL_TICK.register(world -> {
            if(world.dimension() == Level.OVERWORLD) {
                SequenceManager.tick(SequenceType.SERVER_THREAD_LEVEL);
            }
        });
        
        CraftTweakerCommon.getPluginManager().broadcastSetupEnd(); // TODO("Another place?")
        
        CraftTweakerCommon.loadInitScripts();
        
        for(ClientBoundPackets packet : ClientBoundPackets.values()) {
            PayloadTypeRegistry.clientboundPlay().register(packet.type(), packet.streamCodec());
        }
        TmCrashes.init();
        
    }
    
}

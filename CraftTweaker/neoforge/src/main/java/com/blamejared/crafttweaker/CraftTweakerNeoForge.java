package com.blamejared.crafttweaker;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModLoadingContext;
import lumien.custommainmenu.loader.ForgeEntry;
import com.tmcrashes.TmCrashes;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(CraftTweakerConstants.MOD_ID)
public class CraftTweakerNeoForge {
    
    public CraftTweakerNeoForge(IEventBus bus) {
        
        CraftTweakerCommon.init();
        CraftTweakerCommon.getPluginManager().loadPlugins();
        
        bus.addListener(this::setup);
        
        CraftTweakerCommon.getPluginManager().broadcastSetupEnd(); // TODO("Another place?")
        if(FMLEnvironment.dist.isClient()) {
            ForgeEntry.init(ModLoadingContext.get());
        }
        TmCrashes.init();
    }
    
    private void setup(final FMLCommonSetupEvent event) {
        
        CraftTweakerCommon.loadInitScripts();
    }
    
}

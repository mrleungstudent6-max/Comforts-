package com.blamejared.crafttweaker;

import com.tmcrashes.TmCrashes;
import lumien.custommainmenu.loader.ForgeEntry;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.platform.NeoForgeRegistryHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(CraftTweakerConstants.MOD_ID)
public class CraftTweakerNeoForge {
    
    public CraftTweakerNeoForge(IEventBus bus) {
        
        CraftTweakerCommon.init();
        NeoForgeRegistryHelper.init(bus);
        CraftTweakerCommon.getPluginManager().loadPlugins();
        
        bus.addListener(this::setup);
        
        CraftTweakerCommon.getPluginManager().broadcastSetupEnd(); // TODO("Another place?")
        if(FMLEnvironment.dist.isClient()) {
            ForgeEntry.init(ModLoadingContext.get().getActiveContainer());
        }
        TmCrashes.init();
    }
    
    private void setup(final FMLCommonSetupEvent event) {
        
        CraftTweakerCommon.loadInitScripts();
    }
    
}

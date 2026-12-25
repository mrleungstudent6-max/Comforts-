package com.blamejared.crafttweaker;

import com.tmcrashes.TmCrashes;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.impl.event.CTClientEventHandler;
import com.blamejared.crafttweaker.impl.event.CTCommonEventHandler;
import com.blamejared.crafttweaker.impl.event.CTModEventHandler;
import com.blamejared.crafttweaker.platform.ForgeRegistryHelper;
import com.blamejared.crafttweaker.platform.network.ForgeNetworkHelper;
import lumien.custommainmenu.loader.ForgeEntry;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(CraftTweakerConstants.MOD_ID)
public class CraftTweakerForge {
    
    public CraftTweakerForge(FMLJavaModLoadingContext context) {
        
        final BusGroup bus = context.getModBusGroup();
        
        CraftTweakerCommon.init();
        ForgeRegistryHelper.init(bus);
        CraftTweakerCommon.getPluginManager().loadPlugins();
        ForgeNetworkHelper.init();
        
        FMLCommonSetupEvent.getBus(bus).addListener(this::setup);
        CTModEventHandler.init(bus);
        CTCommonEventHandler.init();
        if(FMLEnvironment.dist.isClient()) {
            CTClientEventHandler.init();
            ForgeEntry.init(ModLoadingContext.get());
        }
        
        CraftTweakerCommon.getPluginManager().broadcastSetupEnd(); // TODO("Another place?")
        TmCrashes.init();
    }
    
    private void setup(final FMLCommonSetupEvent event) {
        
        CraftTweakerCommon.loadInitScripts();
    }
    
}

package com.blamejared.crafttweaker.impl.event;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import com.blamejared.crafttweaker.CraftTweakerCommon;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.util.sequence.SequenceManager;
import com.blamejared.crafttweaker.api.util.sequence.SequenceType;
import com.blamejared.crafttweaker.impl.logging.CraftTweakerLog4jEditor;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;

import java.util.List;

public class CTCommonEventHandler {
    
    public static void init() {
        
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::worldTick);
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::blockInteract);
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::entityInteract);
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::burnTimeTweaker);
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::playerLogin);
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::playerLogout);
        MinecraftForge.EVENT_BUS.addListener(CTCommonEventHandler::registerCommands);
    }
    
    public static void worldTick(TickEvent.LevelTickEvent.Pre e) {
        
        if(e.level.dimension() == Level.OVERWORLD) {
            SequenceManager.tick(e.level.isClientSide() ? SequenceType.CLIENT_THREAD_LEVEL : SequenceType.SERVER_THREAD_LEVEL);
        }
    }
    
    public static void blockInteract(PlayerInteractEvent.RightClickBlock e) {
        
        if(Services.EVENT.onBlockInteract(e.getEntity(), e.getHand(), e.getHitVec())) {
            e.setCanceled(true);
        }
    }
    
    public static void entityInteract(PlayerInteractEvent.EntityInteractSpecific e) {
        
        if(Services.EVENT.onEntityInteract(e.getEntity(), e.getHand(), e.getTarget())) {
            e.setCanceled(true);
        }
    }
    
    public static void burnTimeTweaker(FurnaceFuelBurnTimeEvent e) {
        
        final RecipeType<?> recipeType = e.getRecipeType() != null ? e.getRecipeType() : RecipeType.SMELTING;
        Services.EVENT.getBurnTimes()
                .getOrDefault(recipeType, List.of())
                .stream()
                .filter(pair -> pair.getFirst().matches(IItemStack.of(e.getItemStack())))
                // This should use the burn time of the last matching ingredient
                .forEach(pair -> e.setBurnTime(pair.getSecond()));
    }
    
    public static void playerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        
        CraftTweakerLog4jEditor.addPlayer(event.getEntity());
    }
    
    public static void playerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        
        CraftTweakerLog4jEditor.removePlayer(event.getEntity());
    }
    
    public static void registerCommands(RegisterCommandsEvent event) {
        
        CraftTweakerCommon.registerCommands(event.getDispatcher(), event.getCommandSelection());
    }
    
}

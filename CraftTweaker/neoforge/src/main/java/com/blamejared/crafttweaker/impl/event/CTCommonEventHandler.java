package com.blamejared.crafttweaker.impl.event;

import com.blamejared.crafttweaker.CraftTweakerCommon;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.util.sequence.SequenceManager;
import com.blamejared.crafttweaker.api.util.sequence.SequenceType;
import com.blamejared.crafttweaker.impl.logging.CraftTweakerLog4jEditor;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;

@EventBusSubscriber(modid = CraftTweakerConstants.MOD_ID)
public class CTCommonEventHandler {
    
    @SubscribeEvent
    public static void worldTick(LevelTickEvent.Pre e) {
        
        if(e.getLevel().dimension() == Level.OVERWORLD) {
            SequenceManager.tick(e.getLevel().isClientSide() ? SequenceType.CLIENT_THREAD_LEVEL : SequenceType.SERVER_THREAD_LEVEL);
        }
    }
    
    @SubscribeEvent
    public static void blockInteract(PlayerInteractEvent.RightClickBlock e) {
        
        if(Services.EVENT.onBlockInteract(e.getEntity(), e.getHand(), e.getHitVec())) {
            e.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public static void entityInteract(PlayerInteractEvent.EntityInteract e) {
        
        if(Services.EVENT.onEntityInteract(e.getEntity(), e.getHand(), e.getTarget())) {
            e.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public static void burnTimeTweaker(FurnaceFuelBurnTimeEvent e) {
        
        final RecipeType<?> recipeType = e.getRecipeType() != null ? e.getRecipeType() : RecipeType.SMELTING;
        Services.EVENT.getBurnTimes()
                .getOrDefault(recipeType, List.of())
                .stream()
                .filter(pair -> pair.getFirst().matches(IItemStack.of(e.getItemStack())))
                // This should use the burn time of the last matching ingredient
                .forEach(pair -> e.setBurnTime(pair.getSecond()));
    }
    
    @SubscribeEvent
    public static void playerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        
        CraftTweakerLog4jEditor.addPlayer(event.getEntity());
    }
    
    @SubscribeEvent
    public static void playerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        
        CraftTweakerLog4jEditor.removePlayer(event.getEntity());
    }
    
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        
        CraftTweakerCommon.registerCommands(event.getDispatcher(), event.getCommandSelection());
    }
    
}

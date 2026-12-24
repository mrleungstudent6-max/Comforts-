package com.blamejared.crafttweaker.impl.event;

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
import java.util.function.Predicate;

public class CTCommonEventHandler {
    
    public static void init() {
        
        TickEvent.LevelTickEvent.Pre.BUS.addListener(CTCommonEventHandler::worldTick);
        PlayerInteractEvent.RightClickBlock.BUS.addListener((Predicate<PlayerInteractEvent.RightClickBlock>) CTCommonEventHandler::blockInteract);
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener((Predicate<PlayerInteractEvent.EntityInteractSpecific>) CTCommonEventHandler::entityInteract);
        FurnaceFuelBurnTimeEvent.BUS.addListener(CTCommonEventHandler::burnTimeTweaker);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(CTCommonEventHandler::playerLogin);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(CTCommonEventHandler::playerLogout);
        RegisterCommandsEvent.BUS.addListener(CTCommonEventHandler::registerCommands);
    }
    
    public static void worldTick(TickEvent.LevelTickEvent.Pre e) {
        
        if(e.level().dimension() == Level.OVERWORLD) {
            SequenceManager.tick(e.level().isClientSide() ? SequenceType.CLIENT_THREAD_LEVEL : SequenceType.SERVER_THREAD_LEVEL);
        }
    }
    
    public static boolean blockInteract(PlayerInteractEvent.RightClickBlock e) {
        
        return Services.EVENT.onBlockInteract(e.getEntity(), e.getHand(), e.getHitVec());
    }
    
    public static boolean entityInteract(PlayerInteractEvent.EntityInteractSpecific e) {
        
        return Services.EVENT.onEntityInteract(e.getEntity(), e.getHand(), e.getTarget());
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

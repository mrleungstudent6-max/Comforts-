package com.blamejared.crafttweaker.mixin.common.access.neoforge;

import net.neoforged.neoforge.common.NeoForgeEventHandler;
import net.neoforged.neoforge.common.loot.LootModifierManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = NeoForgeEventHandler.class, remap = false)
public interface AccessNeoForgeEventHandler {
    
    @Invoker("getLootModifierManager")
    static LootModifierManager crafttweaker$getLootModifierManager() {
        
        throw new AssertionError();
    }
    
}

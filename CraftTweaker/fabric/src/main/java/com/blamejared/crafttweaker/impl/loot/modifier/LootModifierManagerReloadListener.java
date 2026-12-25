package com.blamejared.crafttweaker.impl.loot.modifier;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.loot.LootModifierManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public final class LootModifierManagerReloadListener extends SimplePreparableReloadListener<Void> {
    
    public static final ResourceLocation RELOAD_LISTENER_ID = CraftTweakerConstants.rl("loot_modifiers");
    
    @Override
    protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        
        return null;
    }
    
    @Override
    protected void apply(Void object, ResourceManager resourceManager, ProfilerFiller profiler) {
        
        LootModifierManager.INSTANCE.modifiers().clear();
    }
    
}

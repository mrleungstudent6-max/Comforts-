package com.blamejared.crafttweaker.impl.loot;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;

import java.util.Map;

/**
 * A loot modifier manager whose modifiers can be changed by scripts.
 */
public interface ScriptedLootModifierManager {
    
    Map<ResourceLocation, IGlobalLootModifier> crafttweaker$modifiers();
    
}

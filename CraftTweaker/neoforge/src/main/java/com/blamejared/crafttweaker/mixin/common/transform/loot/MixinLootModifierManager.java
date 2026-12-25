package com.blamejared.crafttweaker.mixin.common.transform.loot;

import java.util.Collection;
import com.google.gson.JsonElement;
import com.blamejared.crafttweaker.impl.loot.CraftTweakerPrivilegedLootModifierMap;
import com.blamejared.crafttweaker.impl.loot.ScriptedLootModifierManager;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifierManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * Keeps the modifiers that scripts change next to the loaded ones, because NeoForge stores them in immutable collections.
 */
@Mixin(value = LootModifierManager.class, remap = false)
public abstract class MixinLootModifierManager implements ScriptedLootModifierManager {
    
    @Shadow
    private Map<ResourceLocation, IGlobalLootModifier> registeredLootModifiers;
    
    @Unique
    private CraftTweakerPrivilegedLootModifierMap crafttweaker$modifiers;
    
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void crafttweaker$apply(Map<ResourceLocation, JsonElement> resourceList, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        
        this.crafttweaker$modifiers = null;
    }
    
    @ModifyReturnValue(method = "getAllLootMods", at = @At("RETURN"))
    private Collection<IGlobalLootModifier> crafttweaker$getAllLootMods(Collection<IGlobalLootModifier> original) {
        
        return this.crafttweaker$modifiers == null ? original : this.crafttweaker$modifiers.sorted();
    }
    
    @Override
    public Map<ResourceLocation, IGlobalLootModifier> crafttweaker$modifiers() {
        
        if(this.crafttweaker$modifiers == null) {
            this.crafttweaker$modifiers = CraftTweakerPrivilegedLootModifierMap.of(this.registeredLootModifiers);
        }
        return this.crafttweaker$modifiers;
    }
    
}

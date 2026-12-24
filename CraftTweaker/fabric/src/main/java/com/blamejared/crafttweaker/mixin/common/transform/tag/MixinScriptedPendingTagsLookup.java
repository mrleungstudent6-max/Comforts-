package com.blamejared.crafttweaker.mixin.common.transform.tag;

import net.fabricmc.fabric.impl.tag.TagAliasEnabledRegistryLookup;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;
import java.util.Set;

/**
 * Fabric needs this interface on the lookups of all pending tags, or the server does not start.
 */
@Mixin(targets = "com.blamejared.crafttweaker.impl.script.ScriptedPendingTags$Lookup")
public abstract class MixinScriptedPendingTagsLookup implements TagAliasEnabledRegistryLookup {
    
    @Shadow
    public abstract HolderLookup.RegistryLookup<?> parent();
    
    @Override
    public void fabric_loadTagAliases(final Map<TagKey<?>, Set<TagKey<?>>> aliasGroups) {
        
        if(this.parent() instanceof TagAliasEnabledRegistryLookup lookup) {
            lookup.fabric_loadTagAliases(aliasGroups);
        }
    }
    
}

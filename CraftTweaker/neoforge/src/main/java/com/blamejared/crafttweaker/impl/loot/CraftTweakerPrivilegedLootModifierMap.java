package com.blamejared.crafttweaker.impl.loot;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;

import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class CraftTweakerPrivilegedLootModifierMap extends AbstractMap<Identifier, IGlobalLootModifier> {
    
    private final Map<Identifier, IGlobalLootModifier> defaultMap;
    private final Map<Identifier, IGlobalLootModifier> ctMap;
    
    private CraftTweakerPrivilegedLootModifierMap(final Map<Identifier, IGlobalLootModifier> clone) {
        
        if(clone instanceof final CraftTweakerPrivilegedLootModifierMap other) {
            this.defaultMap = new LinkedHashMap<>(other.defaultMap);
            this.ctMap = new LinkedHashMap<>(other.ctMap);
        } else {
            this.defaultMap = new LinkedHashMap<>();
            this.ctMap = new LinkedHashMap<>();
            this.putAll(clone);
        }
    }
    
    public static CraftTweakerPrivilegedLootModifierMap of(final Map<Identifier, IGlobalLootModifier> clone) {
        
        return new CraftTweakerPrivilegedLootModifierMap(clone);
    }
    
    private static boolean isCtModifier(final Identifier key) {
        
        return CraftTweakerConstants.MOD_ID.equals(key.getNamespace());
    }
    
    @Override
    public int size() {
        
        return this.defaultMap.size() + this.ctMap.size();
    }
    
    @Override
    public boolean containsValue(final Object value) {
        
        return this.defaultMap.containsValue(value) || this.ctMap.containsValue(value);
    }
    
    @Override
    public boolean containsKey(final Object key) {
        
        return this.defaultMap.containsKey(key) || this.ctMap.containsKey(key);
    }
    
    @Override
    public IGlobalLootModifier get(final Object key) {
        
        final IGlobalLootModifier v = this.defaultMap.get(key);
        return v == null ? this.ctMap.get(key) : v;
    }
    
    @Override
    public IGlobalLootModifier put(final Identifier key, final IGlobalLootModifier value) {
        
        if(isCtModifier(key)) {
            return this.ctMap.put(key, value);
        } else {
            return this.defaultMap.put(key, value);
        }
    }
    
    @Override
    public IGlobalLootModifier remove(final Object key) {
        
        final IGlobalLootModifier v = this.defaultMap.remove(key);
        return v == null ? this.ctMap.remove(key) : v;
    }
    
    @Override
    public void clear() {
        
        this.defaultMap.clear();
        this.ctMap.clear();
    }
    
    /**
     * Gets the modifiers in the order that they are applied: the ones from data packs by priority, then the ones from scripts.
     */
    public List<IGlobalLootModifier> sorted() {
        
        final List<IGlobalLootModifier> sorted = new ArrayList<>(this.size());
        sorted.addAll(this.defaultMap.values());
        sorted.sort(Comparator.comparingInt(modifier -> -modifier.priority()));
        sorted.addAll(this.ctMap.values());
        return sorted;
    }
    
    @Override
    public Set<Entry<Identifier, IGlobalLootModifier>> entrySet() {
        
        return CraftTweakerPrivilegedLootModifierEntrySet.wrap(this.defaultMap.entrySet(), this.ctMap.entrySet(), CraftTweakerPrivilegedLootModifierMap::isCtModifier);
    }
    
}


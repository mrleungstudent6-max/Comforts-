package com.blamejared.crafttweaker.impl.loot;

import com.blamejared.crafttweaker.api.loot.modifier.ILootModifier;
import net.minecraft.resources.Identifier;
import net.minecraftforge.common.loot.IGlobalLootModifier;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

final class ForgeLootModifierMapEntrySetAdapter extends AbstractSet<Map.Entry<Identifier, ILootModifier>> {
    
    private final Set<Map.Entry<Identifier, IGlobalLootModifier>> wrapped;
    
    private ForgeLootModifierMapEntrySetAdapter(final Set<Map.Entry<Identifier, IGlobalLootModifier>> wrapped) {
        
        this.wrapped = wrapped;
    }
    
    static Set<Map.Entry<Identifier, ILootModifier>> adapt(final Set<Map.Entry<Identifier, IGlobalLootModifier>> set) {
        
        return new ForgeLootModifierMapEntrySetAdapter(set);
    }
    
    @Override
    public boolean add(final Map.Entry<Identifier, ILootModifier> entry) {
        
        return this.wrapped.add(Map.entry(entry.getKey(), CraftTweakerLootModifierAdapter.adapt(entry.getValue())));
    }
    
    @Override
    public boolean isEmpty() {
        
        return this.wrapped.isEmpty();
    }
    
    @Override
    public boolean contains(final Object o) {
        
        if(o instanceof IGlobalLootModifier) {
            
            return this.wrapped.contains(o);
        }
        
        if(o instanceof final ForgeLootModifierAdapter wrapper) {
            
            return this.wrapped.contains(wrapper.modifier());
        }
        
        return super.contains(o);
    }
    
    @Override
    public boolean remove(Object o) {
        
        if(o instanceof IGlobalLootModifier) {
            
            return this.wrapped.remove(o);
        }
        
        if(o instanceof final ForgeLootModifierAdapter wrapper) {
            
            return this.wrapped.remove(wrapper.modifier());
        }
        
        return super.contains(o);
    }
    
    @Override
    public void clear() {
        
        this.wrapped.clear();
    }
    
    @Override
    public Iterator<Map.Entry<Identifier, ILootModifier>> iterator() {
        
        return ForgeLootModifierIteratorAdapter.adapt(this.wrapped.iterator(), entry -> Map.entry(entry.getKey(), ForgeLootModifierAdapter.adapt(entry.getValue())));
    }
    
    @Override
    public int size() {
        
        return this.wrapped.size();
    }
    
}

package com.blamejared.crafttweaker.impl.loot;

import com.blamejared.crafttweaker.api.loot.modifier.ILootModifier;
import net.minecraft.resources.Identifier;
import net.minecraftforge.common.loot.IGlobalLootModifier;

import javax.annotation.Nonnull;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

public final class ForgeLootModifierMapAdapter extends AbstractMap<Identifier, ILootModifier> {
    
    private final Map<Identifier, IGlobalLootModifier> wrapped;
    
    private ForgeLootModifierMapAdapter(final Map<Identifier, IGlobalLootModifier> wrapped) {
        
        this.wrapped = wrapped;
    }
    
    public static Map<Identifier, ILootModifier> adapt(final Map<Identifier, IGlobalLootModifier> map) {
        
        return new ForgeLootModifierMapAdapter(map);
    }
    
    @Override
    public boolean isEmpty() {
        
        return this.wrapped.isEmpty();
    }
    
    @Override
    public int size() {
        
        return this.wrapped.size();
    }
    
    @Override
    public boolean containsValue(final Object value) {
        
        if(value instanceof IGlobalLootModifier) {
            
            return this.wrapped.containsValue(value);
        }
        
        if(value instanceof final ForgeLootModifierAdapter wrapper) {
            
            return this.wrapped.containsValue(wrapper.modifier());
        }
        
        return super.containsValue(value);
    }
    
    @Override
    public boolean containsKey(final Object key) {
        
        return this.wrapped.containsKey(key);
    }
    
    @Override
    public ILootModifier get(Object key) {
        
        return ForgeLootModifierAdapter.adapt(this.wrapped.get(key));
    }
    
    @Override
    public ILootModifier put(final Identifier key, final ILootModifier value) {
        
        return ForgeLootModifierAdapter.adapt(this.wrapped.put(key, CraftTweakerLootModifierAdapter.adapt(value)));
    }
    
    @Override
    public ILootModifier remove(final Object key) {
        
        return ForgeLootModifierAdapter.adapt(this.wrapped.remove(key));
    }
    
    @Override
    public void clear() {
        
        this.wrapped.clear();
    }
    
    @Nonnull
    @Override
    public Set<Identifier> keySet() {
        
        return this.wrapped.keySet();
    }
    
    @Nonnull
    @Override
    public Collection<ILootModifier> values() {
        
        return ForgeLootModifierValuesCollectionAdapter.adapt(this.wrapped.values());
    }
    
    @Nonnull
    @Override
    public Set<Entry<Identifier, ILootModifier>> entrySet() {
        
        return ForgeLootModifierMapEntrySetAdapter.adapt(this.wrapped.entrySet());
    }
    
}

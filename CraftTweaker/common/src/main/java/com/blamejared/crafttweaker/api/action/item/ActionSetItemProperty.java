package com.blamejared.crafttweaker.api.action.item;

import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.api.zencode.IScriptLoadSource;
import com.blamejared.crafttweaker.natives.item.ExpandItem;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import java.util.Map;
import org.apache.logging.log4j.Logger;

public class ActionSetItemProperty<T> extends CraftTweakerAction implements IUndoableAction {
    
    private final Item item;
    private final DataComponentType<T> component;
    private final T newValue;
    private T oldValue;
    
    public ActionSetItemProperty(Item item, DataComponentType<T> component, T newValue) {
        
        this.item = item;
        this.component = component;
        this.newValue = newValue;
    }
    
    @Override
    public void apply() {
        final Map<DataComponentType<?>, Object> components = this.copyComponents();
        if(newValue == null) {
            oldValue = GenericUtil.uncheck(components.remove(component));
        } else {
            oldValue = GenericUtil.uncheck(components.put(component, newValue));
        }
    }
    
    @Override
    public String describe() {
        
        if(newValue == null) {
            return "Removing '" + Services.REGISTRY.keyOrThrow(Registries.DATA_COMPONENT_TYPE, component) + "' from item '" + ExpandItem.getCommandString(item) + "'";
        } else {
            return "Setting the value of '" + Services.REGISTRY.keyOrThrow(Registries.DATA_COMPONENT_TYPE, component) + "' to '" + newValue + "' on item '" + ExpandItem.getCommandString(item) + "'";
        }
    }
    
    @Override
    public void undo() {
        
        final Map<DataComponentType<?>, Object> components = this.copyComponents();
        if(oldValue == null) {
            components.remove(component);
        } else {
            components.put(component, oldValue);
        }
    }
    
    @Override
    public String describeUndo() {
        
        return "Reset the value of '" + Services.REGISTRY.keyOrThrow(Registries.DATA_COMPONENT_TYPE, component) + "' on item '" + ExpandItem.getCommandString(item) + "'";
    }
    
    @Override
    public boolean shouldApplyOn(IScriptLoadSource source, Logger logger) {
        
        return true;
    }
    
    /**
     * Gives the item its own components and gets the mutable content of them. Components are interned, so changing them directly would change
     * other items.
     */
    private Map<DataComponentType<?>, Object> copyComponents() {
        
        final DataComponentMap components = DataComponentMap.builder().addAll(item.components()).build();
        if(!(components instanceof final DataComponentMap.Builder.SimpleMap map)) {
            throw new IllegalStateException("Unknown DataComponentMap: " + components.getClass());
        }
        Services.PLATFORM.bindComponents(item, components);
        return GenericUtil.uncheck(map.map());
    }
    
}

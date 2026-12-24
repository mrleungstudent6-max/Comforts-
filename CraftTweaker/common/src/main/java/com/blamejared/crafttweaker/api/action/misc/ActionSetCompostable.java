package com.blamejared.crafttweaker.api.action.misc;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import com.blamejared.crafttweaker.impl.composter.ScriptedComposting;
import com.blamejared.crafttweaker.api.action.item.ActionSetItemProperty;
import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.zencode.IScriptLoadSource;
import org.apache.logging.log4j.Logger;


public class ActionSetCompostable extends CraftTweakerAction implements IUndoableAction {
    
    private final IItemStack stack;
    private final float newValue;
    private final String oldValue;
    @Nullable
    private final Compostable compostable;
    private final ActionSetItemProperty<Compostable> action;
    
    public ActionSetCompostable(IItemStack stack, float newValue) {
        
        final Item item = stack.getInternal().getItem();
        final Compostable current = item.components().get(DataComponents.COMPOSTABLE);
        this.stack = stack;
        this.newValue = newValue;
        this.oldValue = current == null ? "none" : ScriptedComposting.chance(current).stream().mapToObj(String::valueOf).findFirst().orElse("unknown");
        this.compostable = newValue > 0 ? ScriptedComposting.create(newValue) : null;
        this.action = new ActionSetItemProperty<>(item, DataComponents.COMPOSTABLE, this.compostable);
    }
    
    @Override
    public void apply() {
        
        this.action.apply();
    }
    
    @Override
    public String describe() {
        
        return "Setting Composter value of: " + stack.getCommandString() + ", to: " + newValue + ", from: " + oldValue;
    }
    
    @Override
    public void undo() {
        
        this.action.undo();
        if(this.compostable != null) {
            ScriptedComposting.forget(this.compostable);
        }
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing setting Composter value of: " + stack.getCommandString() + ", to: " + newValue + ", reverting to: " + oldValue;
    }
    
    @Override
    public boolean shouldApplyOn(final IScriptLoadSource source, final Logger logger) {
        
        return true;
    }
    
}

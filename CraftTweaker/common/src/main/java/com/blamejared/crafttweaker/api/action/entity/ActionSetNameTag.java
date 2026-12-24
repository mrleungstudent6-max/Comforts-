package com.blamejared.crafttweaker.api.action.entity;

import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.entity.INameTagFunction;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.api.zencode.IScriptLoadSource;
import com.blamejared.crafttweaker.natives.entity.ExpandEntityType;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.apache.logging.log4j.Logger;

import java.util.function.Predicate;

public class ActionSetNameTag extends CraftTweakerAction implements IUndoableAction {
    
    private final EntityType<?> type;
    private final INameTagFunction function;
    private final Predicate<Entity> predicate;
    
    public ActionSetNameTag(EntityType<?> type, INameTagFunction function) {
        
        this.type = type;
        this.function = function;
        this.predicate = entity -> entity.getType() == type;
    }
    
    @Override
    public void apply() {
        
        Services.CLIENT.NAMETAGS.put(this.predicate, this.function);
    }
    
    @Override
    public void undo() {
        
        Services.CLIENT.NAMETAGS.remove(this.predicate);
    }
    
    @Override
    public String describe() {
        
        return "Setting the name tag function of: " + ExpandEntityType.getCommandString(GenericUtil.uncheck(this.type));
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing setting of the name tag function of: " + ExpandEntityType.getCommandString(GenericUtil.uncheck(this.type));
    }
    
    @Override
    public boolean shouldApplyOn(final IScriptLoadSource source, final Logger logger) {
        
        return true;
    }
    
}

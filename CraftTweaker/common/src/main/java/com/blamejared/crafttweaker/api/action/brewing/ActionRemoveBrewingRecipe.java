package com.blamejared.crafttweaker.api.action.brewing;

import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.zencode.IScriptLoadSource;
import com.blamejared.crafttweaker.impl.brewing.ScriptedBrewing;
import org.apache.logging.log4j.Logger;

public class ActionRemoveBrewingRecipe extends CraftTweakerAction implements IUndoableAction {
    
    private final ScriptedBrewing.Removal removal;
    private final String description;
    
    public ActionRemoveBrewingRecipe(ScriptedBrewing.Removal removal, String description) {
        
        this.removal = removal;
        this.description = description;
    }
    
    @Override
    public void apply() {
        
        ScriptedBrewing.removals().add(this.removal);
    }
    
    @Override
    public void undo() {
        
        ScriptedBrewing.removals().remove(this.removal);
    }
    
    @Override
    public String describe() {
        
        return "Removing Brewing recipes that have " + this.description;
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing removal of Brewing recipes that have " + this.description;
    }
    
    @Override
    public boolean shouldApplyOn(final IScriptLoadSource source, final Logger logger) {
        
        return true;
    }
    
}

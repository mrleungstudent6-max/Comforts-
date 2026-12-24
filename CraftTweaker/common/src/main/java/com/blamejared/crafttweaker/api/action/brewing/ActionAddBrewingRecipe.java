package com.blamejared.crafttweaker.api.action.brewing;

import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.zencode.IScriptLoadSource;
import com.blamejared.crafttweaker.impl.brewing.ScriptedBrewing;
import org.apache.logging.log4j.Logger;

public class ActionAddBrewingRecipe extends CraftTweakerAction implements IUndoableAction {
    
    private final ScriptedBrewing.Addition recipe;
    
    public ActionAddBrewingRecipe(ScriptedBrewing.Addition recipe) {
        
        this.recipe = recipe;
    }
    
    @Override
    public void apply() {
        
        ScriptedBrewing.additions().add(this.recipe);
    }
    
    @Override
    public void undo() {
        
        ScriptedBrewing.additions().remove(this.recipe);
    }
    
    @Override
    public String describe() {
        
        return "Adding a brewing recipe. output: %s, input: %s and ingredient: %s".formatted(this.recipe.output()
                .getCommandString(), this.recipe.input().getCommandString(), this.recipe.reagent().getCommandString());
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing addition of a brewing recipe. output: %s, input: %s and ingredient: %s".formatted(this.recipe.output()
                .getCommandString(), this.recipe.input().getCommandString(), this.recipe.reagent().getCommandString());
    }
    
    @Override
    public boolean validate(final Logger logger) {
        
        if(this.recipe.output().isEmpty()) {
            logger.error("Brewing recipes cannot have an empty output!");
            return false;
        }
        return true;
    }
    
    @Override
    public boolean shouldApplyOn(final IScriptLoadSource source, final Logger logger) {
        
        return true;
    }
    
}

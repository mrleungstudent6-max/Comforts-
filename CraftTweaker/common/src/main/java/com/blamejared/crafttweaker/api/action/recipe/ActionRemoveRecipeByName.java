package com.blamejared.crafttweaker.api.action.recipe;


import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.stream.Collectors;

public class ActionRemoveRecipeByName<T extends Recipe<?>> extends ActionRecipeBase<T> {
    
    private final Identifier[] names;
    
    public ActionRemoveRecipeByName(IRecipeManager<T> manager, Identifier name) {
        
        super(manager);
        this.names = new Identifier[]{name};
    }
    
    public ActionRemoveRecipeByName(IRecipeManager<T> manager, Identifier... names) {
        
        super(manager);
        this.names = names;
    }
    
    @Override
    public void apply() {
    
        for(Identifier name : names) {
            getRecipeMutator().remove(name);
        }
    }
    
    @Override
    public String describe() {
        
        return "Removing '" + getRecipeTypeName() + "' recipe(s) with name(s): '" + Arrays.stream(names).map(Identifier::toString).collect(Collectors.joining(", ", "[", "]")) + "'";
    }
    
    @Override
    public boolean validate(Logger logger) {
        boolean containsKey = true;
        for(Identifier name : names) {
            boolean contains = getRecipeMutator().has(name);
            if(!contains) {
                logger.warn("No recipe with type: '{}' and name: '{}'", getRecipeTypeName(), name);
                containsKey = false;
            }
        }
        
       
        return containsKey;
    }
    
}

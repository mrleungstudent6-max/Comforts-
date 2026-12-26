package com.blamejared.crafttweaker.impl.actions.loot;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.actions.IRuntimeAction;

/**
 * Changes a loot table. A change that is not possible is logged and leaves the table as it was.
 */
public final class ActionTweakLootTable implements IRuntimeAction {
    
    private final String description;
    private final Runnable change;
    
    public ActionTweakLootTable(final String description, final Runnable change) {
        
        this.description = description;
        this.change = change;
    }
    
    @Override
    public void apply() {
        
        try {
            this.change.run();
        } catch(final RuntimeException e) {
            CraftTweakerAPI.logError("[LootTweaker] %s failed at %s: %s", this.description, this.getDeclaredScriptPosition(), e.getMessage());
        }
    }
    
    @Override
    public String describe() {
        
        return this.description;
    }
    
}

package com.blamejared.crafttweaker.api.action.loot;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.action.base.IRuntimeAction;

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
            CraftTweakerAPI.LOGGER.error("[LootTweaker] {} failed at {}: {}", this.description, this.getDeclaredScriptPosition(), e.getMessage());
            CraftTweakerAPI.LOGGER.debug("Details", e);
        }
    }
    
    @Override
    public String describe() {
        
        return this.description;
    }
    
}

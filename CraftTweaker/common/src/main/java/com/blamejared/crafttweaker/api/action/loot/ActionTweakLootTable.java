package com.blamejared.crafttweaker.api.action.loot;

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
            this.logger().error("{} failed at {}: {}", this.description, this.getDeclaredScriptPosition(), e.getMessage());
            this.logger().debug("Details", e);
        }
    }
    
    @Override
    public String describe() {
        
        return this.description;
    }
    
    @Override
    public String systemName() {
        
        return "LootTweaker";
    }
    
}

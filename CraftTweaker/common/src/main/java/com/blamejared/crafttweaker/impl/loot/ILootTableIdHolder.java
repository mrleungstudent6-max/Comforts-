package com.blamejared.crafttweaker.impl.loot;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import net.minecraft.resources.Identifier;

public interface ILootTableIdHolder {
    interface Mutable extends ILootTableIdHolder {
        void crafttweaker$tableId(final Identifier id);
    }
    
    Identifier CRAFTTWEAKER$UNKNOWN_TABLE_ID = CraftTweakerConstants.rl("table_id/unknown.table");
    
    Identifier crafttweaker$tableId();
}

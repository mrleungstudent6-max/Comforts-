package com.blamejared.crafttweaker.api.loot.condition;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;

/**
 * Builds a condition that checks a block and its properties. The game has no builder for this anymore.
 */
public final class BlockStatePropertyConditionBuilder implements LootItemCondition.Builder {
    
    private final Block block;
    private StatePropertiesPredicate.Builder properties = StatePropertiesPredicate.Builder.properties();
    
    public BlockStatePropertyConditionBuilder(final Block block) {
        
        this.block = block;
    }
    
    public BlockStatePropertyConditionBuilder setProperties(final StatePropertiesPredicate.Builder properties) {
        
        this.properties = properties;
        return this;
    }
    
    @Override
    public LootItemCondition build() {
        
        return MatchBlock.blockMatches(CraftTweakerAPI.getAccessibleElementsProvider().registryAccess().lookupOrThrow(Registries.BLOCK), this.block, this.properties).build();
    }
    
}

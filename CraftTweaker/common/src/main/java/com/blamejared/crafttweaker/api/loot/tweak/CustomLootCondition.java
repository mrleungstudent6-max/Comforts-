package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.world.level.storage.loot.LootContext;
import org.openzen.zencode.java.ZenCodeType;

/**
 * Decides whether a part of a loot table is used.
 */
@ZenRegister
@FunctionalInterface
@ZenCodeType.Name("mods.loottweaker.CustomLootCondition")
@Document("mods/loottweaker/CustomLootCondition")
public interface CustomLootCondition {
    
    @ZenCodeType.Method
    boolean test(LootContext context);
    
}

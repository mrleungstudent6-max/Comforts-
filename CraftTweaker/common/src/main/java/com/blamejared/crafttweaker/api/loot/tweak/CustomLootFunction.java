package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.world.level.storage.loot.LootContext;
import org.openzen.zencode.java.ZenCodeType;

/**
 * Changes a stack that a loot table drops.
 */
@ZenRegister
@FunctionalInterface
@ZenCodeType.Name("mods.loottweaker.CustomLootFunction")
@Document("mods/loottweaker/CustomLootFunction")
public interface CustomLootFunction {
    
    @ZenCodeType.Method
    IItemStack apply(IItemStack stack, LootContext context);
    
}

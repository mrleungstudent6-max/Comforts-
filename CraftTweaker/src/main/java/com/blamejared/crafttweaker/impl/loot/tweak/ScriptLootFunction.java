package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.impl.item.MCItemStack;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.loot.tweak.CustomLootFunction;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.functions.ILootFunction;
import net.minecraft.loot.LootFunctionType;

public final class ScriptLootFunction implements ILootFunction {
    
    private static final ScriptObjects<ScriptLootFunction> OBJECTS = new ScriptObjects<>();
    public static final LootFunctionType TYPE = new LootFunctionType(OBJECTS.serializer(it -> it.id));
    
    private final int id = OBJECTS.nextId();
    private final CustomLootFunction function;
    
    public ScriptLootFunction(final CustomLootFunction function) {
        
        this.function = function;
        OBJECTS.add(this.id, this);
    }
    
    public int id() {
        
        return this.id;
    }
    
    @Override
    public LootFunctionType getFunctionType() {
        
        return TYPE;
    }
    
    @Override
    public ItemStack apply(final ItemStack stack, final LootContext context) {
        
        try {
            return this.function.apply(new MCItemStack(stack), context).getInternal().copy();
        } catch(final RuntimeException | LinkageError e) {
            CraftTweakerAPI.logThrowing("[LootTweaker] A loot function of a script failed", e);
            return stack;
        }
    }
    
}

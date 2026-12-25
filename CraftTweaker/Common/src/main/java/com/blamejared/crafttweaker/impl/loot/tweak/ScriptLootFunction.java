package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.loot.tweak.CustomLootFunction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public final class ScriptLootFunction implements LootItemFunction {
    
    private static final ScriptObjects<ScriptLootFunction> OBJECTS = new ScriptObjects<>();
    public static final LootItemFunctionType TYPE = new LootItemFunctionType(OBJECTS.serializer(it -> it.id));
    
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
    public LootItemFunctionType getType() {
        
        return TYPE;
    }
    
    @Override
    public void validate(final ValidationContext context) {}
    
    @Override
    public ItemStack apply(final ItemStack stack, final LootContext context) {
        
        try {
            return this.function.apply(Services.PLATFORM.createMCItemStack(stack), context).getImmutableInternal();
        } catch(final RuntimeException | LinkageError e) {
            CraftTweakerAPI.LOGGER.error("[LootTweaker] A loot function of a script failed", e);
            return stack;
        }
    }
    
}

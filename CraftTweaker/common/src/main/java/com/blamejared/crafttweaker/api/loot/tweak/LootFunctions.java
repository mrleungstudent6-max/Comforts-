package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.impl.loot.tweak.LootJson;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker.impl.loot.tweak.ScriptLootFunction;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import org.openzen.zencode.java.ZenCodeType;

import java.util.Arrays;

/**
 * Creates the functions of loot tables.
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.Functions")
@Document("mods/loottweaker/Functions")
public final class LootFunctions {
    
    private LootFunctions() {}
    
    /**
     * Adds a random enchantment.
     *
     * @param enchantments The ids of the enchantments to choose from, by default those that loot normally has.
     */
    @ZenCodeType.Method
    public static LootFunction enchantRandomly(@ZenCodeType.Optional final String[] enchantments) {
        
        return new LootFunction(() -> {
            final JsonObject json = LootJson.function("minecraft:enchant_randomly");
            return enchantments == null || enchantments.length == 0
                    ? LootJson.with(json, "options", "#minecraft:on_random_loot")
                    : LootJson.with(json, "options", LootJson.array(Arrays.stream(enchantments).map(JsonPrimitive::new)));
        });
    }
    
    /**
     * Enchants like an enchanting table.
     *
     * @param min        The lowest level.
     * @param max        The highest level.
     * @param isTreasure Whether treasure enchantments are possible.
     */
    @ZenCodeType.Method
    public static LootFunction enchantWithLevels(final int min, final int max, @ZenCodeType.OptionalBoolean final boolean isTreasure) {
        
        return new LootFunction(() -> LootJson.with(LootJson.with(LootJson.function("minecraft:enchant_with_levels"), "levels", LootJson.range(min, max)),
                "options", isTreasure ? "#minecraft:on_random_loot" : "#minecraft:in_enchanting_table"));
    }
    
    /**
     * Drops more for each level of looting.
     *
     * @param min   The least that is added per level.
     * @param max   The most that is added per level.
     * @param limit The most that is dropped, or 0 for no limit.
     */
    @ZenCodeType.Method
    public static LootFunction lootingEnchantBonus(final float min, final float max, @ZenCodeType.OptionalInt final int limit) {
        
        return new LootFunction(() -> {
            final JsonObject json = LootJson.function("minecraft:enchanted_count_increase");
            LootJson.with(json, "enchantment", "minecraft:looting");
            LootJson.with(json, "count", LootJson.range(min, max));
            return LootJson.with(json, "limit", limit);
        });
    }
    
    /**
     * Sets the amount.
     *
     * @param min The least.
     * @param max The most.
     * @param add Whether it is added to the amount there already is.
     */
    @ZenCodeType.Method
    public static LootFunction setCount(final int min, final int max, @ZenCodeType.OptionalBoolean final boolean add) {
        
        return new LootFunction(() -> LootJson.with(LootJson.with(LootJson.function("minecraft:set_count"), "count", LootJson.range(min, max)), "add", add));
    }
    
    /**
     * Keeps the amount in a range.
     *
     * @param min The least.
     * @param max The most.
     */
    @ZenCodeType.Method
    public static LootFunction limitCount(final int min, final int max) {
        
        return new LootFunction(() -> LootJson.with(LootJson.function("minecraft:limit_count"), "limit",
                LootJson.with(LootJson.with(new JsonObject(), "min", min), "max", max)));
    }
    
    /**
     * Sets how much durability is left.
     *
     * @param min The least, from 0 (broken) to 1 (new).
     * @param max The most, from 0 (broken) to 1 (new).
     */
    @ZenCodeType.Method
    public static LootFunction setDamage(final float min, final float max) {
        
        return new LootFunction(() -> LootJson.with(LootJson.function("minecraft:set_damage"), "damage", LootJson.range(min, max)));
    }
    
    /** Smelts the item like a furnace. */
    @ZenCodeType.Method
    public static LootFunction smelt() {
        
        return new LootFunction(() -> LootJson.function("minecraft:furnace_smelt"));
    }
    
    /** Loses some of the items in an explosion. */
    @ZenCodeType.Method
    public static LootFunction explosionDecay() {
        
        return new LootFunction(() -> LootJson.function("minecraft:explosion_decay"));
    }
    
    /**
     * Sets custom data.
     *
     * @param nbt The data.
     *
     * @docParam nbt {quest: 5}
     */
    @ZenCodeType.Method
    public static LootFunction setNBT(final IData nbt) {
        
        // As text, which keeps the types of the numbers
        return new LootFunction(() -> LootJson.with(LootJson.function("minecraft:set_custom_data"), "tag", nbt.getInternal().toString()));
    }
    
    /**
     * Sets data components.
     *
     * @param components The components.
     *
     * @docParam components {"minecraft:max_stack_size": 16}
     */
    @ZenCodeType.Method
    public static LootFunction setComponents(final IData components) {
        
        return new LootFunction(() -> LootJson.with(LootJson.function("minecraft:set_components"), "components", LootJson.of(components)));
    }
    
    /** Sets the custom name. */
    @ZenCodeType.Method
    public static LootFunction setName(final Component name) {
        
        return new LootFunction(() -> LootJson.with(LootJson.function("minecraft:set_name"), "name",
                ComponentSerialization.CODEC.encodeStart(LootTableEditor.ops(), name).getOrThrow(IllegalArgumentException::new)));
    }
    
    /** Sets the potion, by its id. */
    @ZenCodeType.Method
    public static LootFunction setPotion(final String potion) {
        
        return new LootFunction(() -> LootJson.with(LootJson.function("minecraft:set_potion"), "id", potion));
    }
    
    /** Lets a function of the script change the stack. */
    @ZenCodeType.Method
    public static LootFunction zenscript(final CustomLootFunction function) {
        
        final ScriptLootFunction script = new ScriptLootFunction(function);
        return new LootFunction(() -> LootJson.with(LootJson.function("crafttweaker:script"), "id", script.id()));
    }
    
    /**
     * Any function, written as in a data pack.
     *
     * @param data The function.
     *
     * @docParam data {function: "minecraft:set_potion", id: "minecraft:swiftness"}
     */
    @ZenCodeType.Method
    public static LootFunction of(final IData data) {
        
        return new LootFunction(() -> LootJson.readFunction(LootJson.of(data)));
    }
    
}

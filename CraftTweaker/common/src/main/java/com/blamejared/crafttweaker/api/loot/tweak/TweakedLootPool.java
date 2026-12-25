package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.tag.type.KnownTag;
import com.blamejared.crafttweaker.impl.loot.tweak.LootJson;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.openzen.zencode.java.ZenCodeType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A pool of a loot table that can be changed.
 *
 * <p>Entries are named after what they drop, for example {@code minecraft:diamond}. The second one with the same name is
 * called {@code minecraft:diamond#2}, and so on.</p>
 *
 * @docParam this LootTweaker.getTable("minecraft:chests/simple_dungeon").getPool("pool0")
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.LootPool")
@Document("mods/loottweaker/LootPool")
public final class TweakedLootPool {
    
    private final TweakedLootTable table;
    private final String name;
    
    TweakedLootPool(final TweakedLootTable table, final String name) {
        
        this.table = table;
        this.name = name;
    }
    
    /** The name of the pool. */
    @ZenCodeType.Getter("name")
    public String getName() {
        
        return this.name;
    }
    
    /** The names of the entries. Empty on clients. */
    @ZenCodeType.Getter("entries")
    public List<String> getEntries() {
        
        return this.table.entries(this.name);
    }
    
    /**
     * Adds an item. The amount and the components of the stack are kept.
     *
     * @param stack      What is dropped.
     * @param weight     How likely it is, compared to the other entries.
     * @param quality    How much each point of luck changes the weight.
     * @param functions  What is done with the stack.
     * @param conditions When the entry can be chosen.
     * @param name       The name of the entry.
     *
     * @docParam stack <item:minecraft:diamond>
     * @docParam weight 5
     */
    @ZenCodeType.Method
    public TweakedLootPool addItemEntry(final IItemStack stack, final int weight, @ZenCodeType.OptionalInt final int quality,
                                        @ZenCodeType.Optional final LootFunction[] functions, @ZenCodeType.Optional final LootCondition[] conditions,
                                        @ZenCodeType.OptionalString final String name) {
        
        return this.addEntry(stack.getCommandString(), name, () -> {
            final ItemStack internal = stack.getInternal();
            if(internal.isEmpty()) {
                throw new IllegalArgumentException("An empty stack cannot be an entry, use addEmptyEntry");
            }
            final JsonObject entry = LootJson.with(LootJson.typed("minecraft:item"), "name", BuiltInRegistries.ITEM.getKey(internal.getItem()).toString());
            final List<JsonElement> own = new ArrayList<>();
            if(internal.getCount() != 1) {
                own.add(LootJson.with(LootJson.function("minecraft:set_count"), "count", internal.getCount()));
            }
            if(!internal.getComponentsPatch().isEmpty()) {
                own.add(LootJson.with(LootJson.function("minecraft:set_components"), "components",
                        DataComponentPatch.CODEC.encodeStart(LootTableEditor.ops(), internal.getComponentsPatch()).getOrThrow(IllegalArgumentException::new)));
            }
            LootJson.addFunctions(entry, own);
            return complete(entry, weight, quality, functions, conditions);
        });
    }
    
    /** Adds an item with a name for the entry. */
    @ZenCodeType.Method
    public TweakedLootPool addItemEntry(final IItemStack stack, final int weight, final String name) {
        
        return this.addItemEntry(stack, weight, 0, null, null, name);
    }
    
    /**
     * Adds the items of a tag. One of them is chosen, and each of them has the weight.
     *
     * @docParam tag <tag:item:minecraft:wool>
     * @docParam weight 5
     */
    @ZenCodeType.Method
    public TweakedLootPool addTagEntry(final KnownTag<Item> tag, final int weight, @ZenCodeType.OptionalInt final int quality,
                                       @ZenCodeType.Optional final LootFunction[] functions, @ZenCodeType.Optional final LootCondition[] conditions,
                                       @ZenCodeType.OptionalString final String name) {
        
        return this.addEntry(tag.getCommandString(), name, () -> complete(
                LootJson.with(LootJson.with(LootJson.typed("minecraft:tag"), "name", tag.id().toString()), "expand", true), weight, quality, functions, conditions));
    }
    
    /**
     * Adds everything that another loot table drops.
     *
     * @docParam id "minecraft:gameplay/fishing/treasure"
     * @docParam weight 5
     */
    @ZenCodeType.Method
    public TweakedLootPool addLootTableEntry(final String id, final int weight, @ZenCodeType.OptionalInt final int quality,
                                             @ZenCodeType.Optional final LootFunction[] functions, @ZenCodeType.Optional final LootCondition[] conditions,
                                             @ZenCodeType.OptionalString final String name) {
        
        return this.addEntry("the loot table '" + id + "'", name, () -> complete(
                LootJson.with(LootJson.typed("minecraft:loot_table"), "value", id), weight, quality, functions, conditions));
    }
    
    /**
     * Adds an entry that drops nothing.
     *
     * @docParam weight 5
     */
    @ZenCodeType.Method
    public TweakedLootPool addEmptyEntry(final int weight, @ZenCodeType.OptionalInt final int quality,
                                         @ZenCodeType.Optional final LootCondition[] conditions, @ZenCodeType.OptionalString final String name) {
        
        return this.addEntry("nothing", name, () -> complete(LootJson.typed("minecraft:empty"), weight, quality, null, conditions));
    }
    
    /**
     * Adds any entry, written as in a data pack.
     *
     * @docParam entry {type: "minecraft:item", name: "minecraft:apple", weight: 3}
     */
    @ZenCodeType.Method
    public TweakedLootPool addEntry(final IData entry, @ZenCodeType.OptionalString final String name) {
        
        return this.addEntry("custom data", name, () -> LootJson.readEntry(LootJson.of(entry).getAsJsonObject()));
    }
    
    /**
     * Removes an entry.
     *
     * @docParam entry "minecraft:golden_apple"
     */
    @ZenCodeType.Method
    public TweakedLootPool removeEntry(final String entry) {
        
        return this.change("Removing the entry '" + entry + "' from", (editor, table) -> editor.removeEntry(table, this.name, entry));
    }
    
    /** Removes all entries. */
    @ZenCodeType.Method
    public TweakedLootPool clearEntries() {
        
        return this.edit("Removing all entries from", it -> it.add("entries", new JsonArray()));
    }
    
    /**
     * Sets how likely an entry is.
     *
     * @docParam entry "minecraft:name_tag"
     * @docParam weight 50
     */
    @ZenCodeType.Method
    public TweakedLootPool setEntryWeight(final String entry, final int weight) {
        
        return this.editEntry("Setting the weight of", entry, it -> LootJson.with(it, "weight", weight));
    }
    
    /**
     * Sets how much each point of luck changes the weight of an entry.
     *
     * @docParam entry "minecraft:name_tag"
     * @docParam quality 2
     */
    @ZenCodeType.Method
    public TweakedLootPool setEntryQuality(final String entry, final int quality) {
        
        return this.editEntry("Setting the quality of", entry, it -> LootJson.with(it, "quality", quality));
    }
    
    /**
     * Adds functions to an entry, after those that it already has.
     *
     * @docParam entry "minecraft:name_tag"
     * @docParam functions Functions.setCount(2, 3)
     */
    @ZenCodeType.Method
    public TweakedLootPool addEntryFunctions(final String entry, final LootFunction... functions) {
        
        return this.editEntry("Adding functions to", entry, it -> LootJson.addFunctions(it, functions(functions)));
    }
    
    /**
     * Removes all functions of an entry.
     *
     * @docParam entry "minecraft:leather"
     */
    @ZenCodeType.Method
    public TweakedLootPool clearEntryFunctions(final String entry) {
        
        return this.editEntry("Removing the functions of", entry, it -> it.remove("functions"));
    }
    
    /**
     * Adds conditions to an entry, in addition to those that it already has.
     *
     * @docParam entry "minecraft:name_tag"
     * @docParam conditions Conditions.randomChance(0.5)
     */
    @ZenCodeType.Method
    public TweakedLootPool addEntryConditions(final String entry, final LootCondition... conditions) {
        
        return this.editEntry("Adding conditions to", entry, it -> LootJson.addConditions(it, conditions(conditions)));
    }
    
    /**
     * Removes all conditions of an entry.
     *
     * @docParam entry "minecraft:leather"
     */
    @ZenCodeType.Method
    public TweakedLootPool clearEntryConditions(final String entry) {
        
        return this.editEntry("Removing the conditions of", entry, it -> it.remove("conditions"));
    }
    
    /**
     * Sets how many entries are chosen.
     *
     * @docParam min 2
     * @docParam max 4
     */
    @ZenCodeType.Method
    public TweakedLootPool setRolls(final int min, final int max) {
        
        return this.edit("Setting the rolls of", it -> it.add("rolls", LootJson.range(min, max)));
    }
    
    /**
     * Sets how many entries are chosen in addition for each point of luck.
     *
     * @docParam min 0
     * @docParam max 1
     */
    @ZenCodeType.Method
    public TweakedLootPool setBonusRolls(final float min, final float max) {
        
        return this.edit("Setting the bonus rolls of", it -> it.add("bonus_rolls", LootJson.range(min, max)));
    }
    
    /**
     * Adds conditions to the pool, in addition to those that it already has.
     *
     * @docParam conditions Conditions.killedByPlayer()
     */
    @ZenCodeType.Method
    public TweakedLootPool addConditions(final LootCondition... conditions) {
        
        return this.edit("Adding conditions to", it -> LootJson.addConditions(it, conditions(conditions)));
    }
    
    /** Removes all conditions of the pool. */
    @ZenCodeType.Method
    public TweakedLootPool clearConditions() {
        
        return this.edit("Removing the conditions of", it -> it.remove("conditions"));
    }
    
    /**
     * Adds functions that are used on everything that the pool drops.
     *
     * @docParam functions Functions.smelt()
     */
    @ZenCodeType.Method
    public TweakedLootPool addFunctions(final LootFunction... functions) {
        
        return this.edit("Adding functions to", it -> LootJson.addFunctions(it, functions(functions)));
    }
    
    /** Removes all functions of the pool. */
    @ZenCodeType.Method
    public TweakedLootPool clearFunctions() {
        
        return this.edit("Removing the functions of", it -> it.remove("functions"));
    }
    
    private static JsonObject complete(final JsonObject entry, final int weight, final int quality, final LootFunction[] functions, final LootCondition[] conditions) {
        
        LootJson.with(entry, "weight", weight);
        LootJson.with(entry, "quality", quality);
        LootJson.addFunctions(entry, functions(functions));
        LootJson.addConditions(entry, conditions(conditions));
        return entry;
    }
    
    private static List<JsonElement> functions(final LootFunction[] functions) {
        
        return functions == null ? List.of() : Arrays.stream(functions).map(LootFunction::toJson).toList();
    }
    
    private static List<JsonElement> conditions(final LootCondition[] conditions) {
        
        return conditions == null ? List.of() : Arrays.stream(conditions).map(LootCondition::toJson).toList();
    }
    
    private TweakedLootPool addEntry(final String what, final String entryName, final Supplier<JsonObject> entry) {
        
        return this.change("Adding " + what + " to", (editor, table) -> editor.addEntry(table, this.name, entry.get(), entryName));
    }
    
    private TweakedLootPool editEntry(final String description, final String entry, final Consumer<JsonObject> edit) {
        
        return this.change(description + " the entry '" + entry + "' in", (editor, table) -> editor.editEntry(table, this.name, entry, edit));
    }
    
    private TweakedLootPool edit(final String description, final Consumer<JsonObject> edit) {
        
        return this.change(description, (editor, table) -> editor.editPool(table, this.name, edit));
    }
    
    private TweakedLootPool change(final String description, final BiConsumer<LootTableEditor, LootTable> change) {
        
        this.table.change(description + " the pool '" + this.name + "' of", change);
        return this;
    }
    
}

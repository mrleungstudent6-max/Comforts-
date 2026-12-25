package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.impl.loot.tweak.LootJson;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker.impl.loot.tweak.ScriptLootCondition;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonObject;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.openzen.zencode.java.ZenCodeType;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Creates the conditions of loot tables.
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.Conditions")
@Document("mods/loottweaker/Conditions")
public final class LootConditionFactory {
    
    private static final String LOOTING = "minecraft:looting";
    
    private LootConditionFactory() {}
    
    /** Met when a player killed the entity. */
    @ZenCodeType.Method
    public static LootCondition killedByPlayer() {
        
        return new LootCondition(() -> LootJson.condition("minecraft:killed_by_player"));
    }
    
    /** Met when the entity was not killed by a player. */
    @ZenCodeType.Method
    public static LootCondition killedByNonPlayer() {
        
        return not(killedByPlayer());
    }
    
    /**
     * Met at random.
     *
     * @param chance The chance from 0 to 1.
     */
    @ZenCodeType.Method
    public static LootCondition randomChance(final float chance) {
        
        return new LootCondition(() -> LootJson.with(LootJson.condition("minecraft:random_chance"), "chance", chance));
    }
    
    /**
     * Met at random, with a better chance for each level of looting.
     *
     * @param chance            The chance from 0 to 1 without looting.
     * @param lootingMultiplier The chance that each level of looting adds.
     */
    @ZenCodeType.Method
    public static LootCondition randomChanceWithLooting(final float chance, final float lootingMultiplier) {
        
        return new LootCondition(() -> {
            final JsonObject enchanted = LootJson.typed("minecraft:linear");
            LootJson.with(enchanted, "base", chance + lootingMultiplier);
            LootJson.with(enchanted, "per_level_above_first", lootingMultiplier);
            final JsonObject json = LootJson.condition("minecraft:random_chance_with_enchanted_bonus");
            LootJson.with(json, "unenchanted_chance", chance);
            LootJson.with(json, "enchanted_chance", enchanted);
            return LootJson.with(json, "enchantment", LOOTING);
        });
    }
    
    /** Met unless an explosion destroys the drop. */
    @ZenCodeType.Method
    public static LootCondition survivesExplosion() {
        
        return new LootCondition(() -> LootJson.condition("minecraft:survives_explosion"));
    }
    
    /** Met when the other condition is not. */
    @ZenCodeType.Method
    public static LootCondition not(final LootCondition condition) {
        
        return new LootCondition(() -> LootJson.with(LootJson.condition("minecraft:inverted"), "term", condition.toJson()));
    }
    
    /** Met when at least one of the conditions is. */
    @ZenCodeType.Method
    public static LootCondition anyOf(final LootCondition... conditions) {
        
        return new LootCondition(() -> LootJson.with(LootJson.condition("minecraft:any_of"), "terms", LootJson.array(Arrays.stream(conditions).map(LootCondition::toJson))));
    }
    
    /** Met when all the conditions are. */
    @ZenCodeType.Method
    public static LootCondition allOf(final LootCondition... conditions) {
        
        return new LootCondition(() -> LootJson.with(LootJson.condition("minecraft:all_of"), "terms", LootJson.array(Arrays.stream(conditions).map(LootCondition::toJson))));
    }
    
    /** Met when the function of the script says so. */
    @ZenCodeType.Method
    public static LootCondition zenscript(final Predicate<LootContext> condition) {
        
        final ScriptLootCondition script = new ScriptLootCondition(condition);
        return new LootCondition(() -> LootJson.with(LootJson.condition("crafttweaker:script"), "id", script.id()));
    }
    
    /**
     * Any condition, written as in a data pack.
     *
     * @param data The condition.
     *
     * @docParam data {condition: "minecraft:weather_check", raining: true}
     */
    @ZenCodeType.Method
    public static LootCondition of(final IData data) {
        
        return new LootCondition(() -> LootJson.readCondition(LootJson.of(data)));
    }
    
    /** Uses a condition of {@code crafttweaker.api.loot.condition}. */
    @ZenCodeType.Method
    public static LootCondition of(final LootItemCondition condition) {
        
        return new LootCondition(() -> LootItemCondition.DIRECT_CODEC.encodeStart(LootTableEditor.ops(), condition).getOrThrow(IllegalArgumentException::new));
    }
    
    /** Uses a condition of {@code crafttweaker.api.loot.condition}. */
    @ZenCodeType.Method
    public static LootCondition of(final LootItemCondition.Builder condition) {
        
        return of(condition.build());
    }
    
}

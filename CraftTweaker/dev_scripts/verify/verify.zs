/*
    Used together with the commands in verify.txt to check on a dedicated server that the changes really work.
*/
import crafttweaker.api.data.MapData;
import crafttweaker.api.loot.condition.BlockStatePropertyLootCondition;
import crafttweaker.api.loot.condition.LootConditions;
import crafttweaker.api.loot.modifier.CommonLootModifiers;
import crafttweaker.api.text.Component;

// Sticks can no longer be made of planks
craftingTable.remove(<item:minecraft:stick>);
// A shapeless recipe whose tool stays in the grid
craftingTable.addShapeless("verify_reuse", <item:minecraft:diamond> * 2, [<item:minecraft:dirt>, <item:minecraft:iron_pickaxe>.reuse()]);
// A shaped recipe with a tag and a component on the output
craftingTable.addShaped("verify_shaped", <item:minecraft:paper>.withCustomName(Component.literal("verified")), [
    [<tag:item:minecraft:wool>, <item:minecraft:air>],
    [<item:minecraft:air>, <item:minecraft:emerald>]
]);
// A recipe function
craftingTable.addShapeless("verify_function", <item:minecraft:stick>, [<item:minecraft:ghast_tear>], (usualOut, inputs) => {
    return usualOut * 7;
});
// A damaged ingredient that is damaged further
craftingTable.addShapeless("verify_damage", <item:minecraft:gravel>, [<item:minecraft:cobblestone>, <item:minecraft:iron_shovel>.anyDamage().transformDamage(3)]);

furnace.addRecipe("verify_furnace", <item:minecraft:netherite_scrap>, <item:minecraft:ghast_tear>, 1.0, 20);
<item:minecraft:wheat_seeds>.burnTime = 400;
stoneCutter.addRecipe("verify_stonecutter", <item:minecraft:apple>, <item:minecraft:stone>);
smithing.addTransformRecipe("verify_smithing", <item:minecraft:elytra>, <item:minecraft:diamond>, <item:minecraft:stick>, <item:minecraft:paper>);

<tag:block:c:verify>.add(<block:minecraft:sponge>);
<tag:item:c:verify>.add(<item:minecraft:sponge>);
<item:minecraft:egg>.definition.maxStackSize = 33;
loot.modifiers.register("verify_loot", LootConditions.only(BlockStatePropertyLootCondition.create(<block:minecraft:sponge>)), CommonLootModifiers.add(<item:minecraft:nether_star>));
composter.setValue(<item:minecraft:diamond>, 1.0);
brewing.addRecipe(<item:minecraft:golden_apple>, <item:minecraft:stick>, <item:minecraft:glass_bottle>);
brewing.removeRecipeByOutputPotion(<potion:minecraft:awkward>);

println("verify: " + (<item:minecraft:sponge> in <tag:item:c:verify>.asIIngredient()));

// Copies of data are independent
val original = {value: 1} as MapData;
val copied = original.copy();
copied.put("value", 2);
println("verify: copy " + original.getAsString() + " " + copied.getAsString());

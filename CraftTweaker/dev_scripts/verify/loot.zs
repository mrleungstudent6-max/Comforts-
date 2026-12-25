// Checks of the LootTweaker features, see loot.txt for the commands. Only for servers, clients do not have loot tables
import mods.loottweaker.LootTweaker;
import mods.loottweaker.Functions;
import mods.loottweaker.Conditions;
import crafttweaker.api.loot.condition.RandomChanceLootCondition;

// Every pool of every table can be written and read again
var pools = 0;
for id in loot.tables.ids {
    val table = LootTweaker.getTable(id as string);
    for name in table.pools {
        table.getPool(name).addConditions();
        pools += 1;
    }
}
println("CTTEST all pools " + (pools > 1000));

// Loaded table
val dungeon = LootTweaker.getTable("minecraft:chests/simple_dungeon");
println("CTTEST pools " + dungeon.pools.length + " " + dungeon.pools[0]);
dungeon.removePool("pool2");
dungeon.getPool("pool0").removeEntry("minecraft:golden_apple").setEntryWeight("minecraft:name_tag", 50).setRolls(2, 4).setBonusRolls(0.0, 1.0);
println("CTTEST removed " + (("minecraft:golden_apple" in dungeon.getPool("pool0").entries) ? "no" : "yes") + " " + dungeon.pools.length);

// Entries inside of other entries
val leaves = LootTweaker.getTable("minecraft:blocks/oak_leaves").getPool("pool0");
leaves.removeEntry("minecraft:oak_sapling");
println("CTTEST nested " + leaves.entries.length);

// New table, one pool for each kind of entry
val reward = LootTweaker.newTable("cttest:reward", "minecraft:chest");
reward.addPool("stack", 1, 1).addItemEntry(<item:minecraft:diamond> * 3, 1);
reward.addPool("components", 1, 1).addItemEntry(<item:minecraft:stick>.withCustomName("Magic stick"), 1, "magic");
reward.addPool("functions", 1, 1).addItemEntry(<item:minecraft:iron_sword>, 1, 0, [Functions.setDamage(0.5, 0.5), Functions.enchantWithLevels(30, 30)]);
reward.addPool("smelt", 1, 1).addItemEntry(<item:minecraft:raw_gold>, 1, 0, [Functions.setCount(5, 5), Functions.smelt()]);
reward.addPool("nbt", 1, 1).addItemEntry(<item:minecraft:paper>, 1, 0, [Functions.setNBT({quest: 5}), Functions.setName("Quest")]);
reward.addPool("never", 1, 1).addItemEntry(<item:minecraft:bedrock>, 1, 0, null, [Conditions.randomChance(0.0)]);
reward.addPool("always", 1, 1).addItemEntry(<item:minecraft:emerald>, 1, 0, null, [Conditions.of(RandomChanceLootCondition.create(1.0)), Conditions.not(Conditions.killedByPlayer())]);
reward.addPool("script", 1, 1).addItemEntry(<item:minecraft:apple>, 1, 0, [Functions.zenscript((stack, context) => stack * 7)], [Conditions.zenscript(context => true)]);
reward.addPool("scriptno", 1, 1).addItemEntry(<item:minecraft:barrier>, 1, 0, null, [Conditions.zenscript(context => false)]);
reward.addPool("tag", 1, 1).addTagEntry(<tag:item:minecraft:beds>, 1);
reward.addPool("table", 1, 1).addLootTableEntry("minecraft:entities/sheep/white", 1);
reward.addPool("empty", 1, 1).addEmptyEntry(1);
reward.addPool("raw", 2, 2).addEntry({type: "minecraft:item", name: "minecraft:clay_ball"}).addFunctions(Functions.of({type: "minecraft:set_count", count: 4}));
reward.addPool("when", 1, 1).addItemEntry(<item:minecraft:arrow>, 1, 0, [Functions.setCount(9, 9).when(Conditions.randomChance(0.0)), Functions.of([{"function": "minecraft:set_count", count: 2}]).when(Conditions.randomChance(1.0)), Functions.of([{"function": "minecraft:set_count", count: 5}]).when(Conditions.randomChance(0.0))]);
reward.getPool("when").addFunctions(Functions.zenscript((stack, context) => stack * 9).when(Conditions.randomChance(0.0)));
reward.getPool("when").addFunctions(Functions.of([{"function": "minecraft:set_count", count: 9}]).when(Conditions.randomChance(0.0)));
reward.addPool("whenyes", 1, 1).addItemEntry(<item:minecraft:bow>, 1, 0, [Functions.zenscript((stack, context) => stack * 2).when(Conditions.randomChance(1.0))]);
reward.addPool("bool", 1, 1).addItemEntry(<item:minecraft:flint>, 1, 0, [Functions.setCount(3, 3), Functions.of({"function": "minecraft:set_count", count: 2, add: true})]);
println("CTTEST new " + LootTweaker.hasTable("cttest:reward") + " " + reward.pools.length);

// Mistakes are reported, and the rest still works
println("CTTEST 7 errors follow");
LootTweaker.getTable("cttest:missing").clear();
dungeon.getPool("nope").clearEntries();
dungeon.getPool("pool0").removeEntry("minecraft:nope");
dungeon.getPool("pool0").addEntry({type: "minecraft:nope"});
dungeon.addPool("pool0", 1, 1);
dungeon.getPool("pool0").setRolls(5, 1);
LootTweaker.newTable("cttest:reward");
println("CTTEST end " + dungeon.pools.length + " " + dungeon.getPool("pool0").entries.length);

/*
    Things that only a client shows, so connect to the server to look at them.
*/
import crafttweaker.api.text.Component;

<item:minecraft:diamond>.addTooltip(Component.literal("verify tooltip"));
<item:minecraft:emerald>.modifyTooltip((stack, tooltip, context, flag) => {
    tooltip.add(Component.literal("verify function " + stack.amount));
});
<entitytype:minecraft:cow>.setNameTag((entity, result) => {
    result.content = Component.literal("verify name tag");
    result.alwaysRender();
});
craftingTable.removeAll();
craftingTable.addShapeless("verify_client", <item:minecraft:netherite_ingot>, [<item:minecraft:diamond>]);

// A farmer has a normal trade and one from a function
import crafttweaker.api.villager.ItemCost;
import crafttweaker.api.villager.MerchantOffer;

villagerTrades.removeAllTrades(<profession:minecraft:farmer>, 1);
villagerTrades.addTrade(<profession:minecraft:farmer>, 1, <item:minecraft:diamond> * 2, <item:minecraft:sponge> * 3, 12, 1);
villagerTrades.addTrade(<profession:minecraft:farmer>, 1, (entity, random) => MerchantOffer.of(ItemCost.of(<item:minecraft:emerald>), <item:minecraft:nether_star>, 4, 1, 0.05));

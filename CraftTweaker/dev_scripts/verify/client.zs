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

// Basic CraftTweaker features, see basic.txt for the commands
craftingTable.addShapeless("verify_shapeless", <item:minecraft:diamond> * 2, [<item:minecraft:dirt>, <item:minecraft:iron_pickaxe>.reuse()]);
craftingTable.addShaped("verify_shaped", <item:minecraft:paper>, [[<tag:items:minecraft:wool>, <item:minecraft:air>], [<item:minecraft:air>, <item:minecraft:emerald>]]);
craftingTable.removeRecipe(<item:minecraft:ladder>);
furnace.addRecipe("verify_furnace", <item:minecraft:netherite_scrap>, <item:minecraft:ghast_tear>, 1.0, 20);
stoneCutter.addRecipe("verify_stonecutter", <item:minecraft:apple>, <item:minecraft:stone>);
<tag:blocks:minecraft:logs>.add(<block:minecraft:sponge>);
println("VERIFY ladder " + craftingTable.getRecipesByOutput(<item:minecraft:ladder>).length);
println("VERIFY shaped " + craftingTable.getRecipesByOutput(<item:minecraft:paper>).length);
craftingTable.remove(<item:minecraft:oak_button>);
println("VERIFY button " + craftingTable.getRecipesByOutput(<item:minecraft:oak_button>).length);

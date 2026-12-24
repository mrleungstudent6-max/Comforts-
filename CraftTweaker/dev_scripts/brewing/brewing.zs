// Turns arrows into dirt, with an apple as the reagent
brewing.addRecipe(<item:minecraft:dirt>, <item:minecraft:apple>, <item:minecraft:arrow>);

// Removes a potion recipe
brewing.removeRecipe(<potion:minecraft:thick>, <item:minecraft:glowstone_dust>, <potion:minecraft:water>);

// Removes every recipe that makes a potion, every recipe that uses a potion and every recipe that uses a reagent
brewing.removeRecipeByOutputPotion(<potion:minecraft:night_vision>);
brewing.removeRecipeByInputPotion(<potion:minecraft:swiftness>);
brewing.removeRecipeByReagent(<item:minecraft:dragon_breath>);

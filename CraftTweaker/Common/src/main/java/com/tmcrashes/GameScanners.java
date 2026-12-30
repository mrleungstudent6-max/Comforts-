package com.tmcrashes;

import com.blamejared.crafttweaker.api.recipe.type.CTShapedRecipeBase;
import com.blamejared.crafttweaker.mixin.common.access.recipe.AccessUpgradeRecipe;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.tmcrashes.core.CommandOverlapAnalyzer;
import com.tmcrashes.core.RecipeData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.UpgradeRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;

final class GameScanners {
   private GameScanners() {
   }

   static List<CommandOverlapAnalyzer.CommandEntry> commands(CommandDispatcher<CommandSourceStack> d, ModIndex index) {
      List<CommandOverlapAnalyzer.CommandEntry> out = new ArrayList<>();
      Map<CommandNode<?>, Boolean> seen = new IdentityHashMap<>();
      Map<String, String> tracked = CommandTracker.owners(d);

      for (CommandNode<CommandSourceStack> child : d.getRoot().getChildren()) {
         walk(child, "/" + child.getName(), index, tracked, out, seen, 0);
      }

      return out;
   }

   private static void walk(
      CommandNode<CommandSourceStack> node,
      String path,
      ModIndex index,
      Map<String, String> tracked,
      List<CommandOverlapAnalyzer.CommandEntry> out,
      Map<CommandNode<?>, Boolean> seen,
      int depth
   ) {
      if (depth <= 32 && seen.put(node, Boolean.TRUE) == null) {
         if (node.getCommand() != null) {
            String owner = tracked.get(path);
            out.add(new CommandOverlapAnalyzer.CommandEntry(path, owner != null ? owner : index.ownerOf(node.getCommand().getClass())));
         }

         for (CommandNode<CommandSourceStack> c : node.getChildren()) {
            String part = c instanceof ArgumentCommandNode ? "<" + c.getName() + ">" : c.getName();
            walk(c, path + " " + part, index, tracked, out, seen, depth + 1);
         }
      }
   }

   static GameScanners.RecipeScan recipes(MinecraftServer server) {
      List<RecipeData> out = new ArrayList<>();
      int skipped = 0;

      for (Recipe<?> recipe : server.getRecipeManager().getRecipes()) {
         try {
            RecipeData d = convert(recipe, server);
            if (d == null) {
               skipped++;
            } else {
               out.add(d);
            }
         } catch (Throwable e) {
            skipped++;
         }
      }

      return new GameScanners.RecipeScan(out, skipped);
   }

   private static RecipeData convert(Recipe<?> recipe, MinecraftServer server) {
      if (recipe.isSpecial() && !(recipe instanceof UpgradeRecipe)) {
         return null;
      }

      ResourceLocation typeKey = Registry.RECIPE_TYPE.getKey(recipe.getType());
      String type = typeKey == null ? "unknown" : typeKey.toString();
      if (type.startsWith("minecraft:")) {
         type = type.substring("minecraft:".length());
      }

      List<Ingredient> inputs = recipe.getIngredients();
      boolean shaped = true;
      int w = 1;
      int h = 1;
      if (recipe instanceof ShapedRecipe r) {
         w = r.getWidth();
         h = r.getHeight();
      } else if (recipe instanceof CTShapedRecipeBase r) {
         // CraftTweaker's own shaped recipes are not a ShapedRecipe here
         w = r.getRecipeWidth();
         h = r.getRecipeHeight();
      } else if (recipe instanceof CraftingRecipe) {
         shaped = false;
         w = inputs.size();
      } else if (recipe instanceof StonecutterRecipe) {
         type = type + RecipeData.PICK_OUTPUT;
      } else if (recipe instanceof UpgradeRecipe) {
         AccessUpgradeRecipe r = (AccessUpgradeRecipe) recipe;
         inputs = List.of(r.crafttweaker$getBase(), r.crafttweaker$getAddition());
         w = 2;
      } else if (!(recipe instanceof AbstractCookingRecipe)) {
         return null;
      }

      if (inputs.isEmpty() || inputs.size() != w * h) {
         return null;
      }

      List<Set<String>> slots = new ArrayList<>();
      for (Ingredient ingredient : inputs) {
         Set<String> items = new HashSet<>();
         for (ItemStack stack : ingredient.getItems()) {
            if (!stack.isEmpty()) {
               items.add(Registry.ITEM.getKey(stack.getItem()).toString());
            }
         }

         if (ingredient != Ingredient.EMPTY && RecipeData.unresolved(items)) {
            return null;
         }

         slots.add(items);
      }

      ItemStack result = recipe.getResultItem();
      String res = result.isEmpty() ? "?" : Registry.ITEM.getKey(result.getItem()).toString();
      return new RecipeData(recipe.getId().toString(), type, shaped, w, h, slots, res, result.getCount());
   }

   record RecipeScan(List<RecipeData> recipes, int skipped) {
   }
}

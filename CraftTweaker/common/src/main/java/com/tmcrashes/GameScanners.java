package com.tmcrashes;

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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Empty;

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
      ContextMap ctx = SlotDisplayContext.fromLevel(server.overworld());
      List<RecipeData> out = new ArrayList<>();
      int skipped = 0;

      for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
         try {
            RecipeData d = convert(holder, ctx);
            if (d == null) {
               skipped++;
            } else {
               out.add(d);
            }
         } catch (Throwable var7) {
            skipped++;
         }
      }

      return new GameScanners.RecipeScan(out, skipped);
   }

   private static RecipeData convert(RecipeHolder<?> holder, ContextMap ctx) {
      String id = holder.id().location().toString();
      Recipe<?> recipe = holder.value();
      List<RecipeDisplay> displays = recipe.display();
      if (displays.isEmpty()) {
         return null;
      } else {
         RecipeDisplay display = displays.get(0);
         ResourceLocation typeKey = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
         String type = typeKey == null ? "unknown" : typeKey.toString();
         if (type.startsWith("minecraft:")) {
            type = type.substring("minecraft:".length());
         }

         boolean shaped = true;
         List<SlotDisplay> inputs;
         int w;
         int h;
         if (display instanceof ShapedCraftingRecipeDisplay d) {
            inputs = d.ingredients();
            w = d.width();
            h = d.height();
         } else if (display instanceof ShapelessCraftingRecipeDisplay d) {
            inputs = d.ingredients();
            shaped = false;
            w = inputs.size();
            h = 1;
         } else if (display instanceof FurnaceRecipeDisplay d) {
            inputs = List.of(d.ingredient());
            w = 1;
            h = 1;
         } else if (display instanceof StonecutterRecipeDisplay d) {
            inputs = List.of(d.input());
            type = type + " (pick output)";
            w = 1;
            h = 1;
         } else {
            if (!(display instanceof SmithingRecipeDisplay d)) {
               return null;
            }

            inputs = List.of(d.template(), d.base(), d.addition());
            w = 3;
            h = 1;
         }

         if (inputs.size() != w * h) {
            return null;
         } else {
            List<Set<String>> slots = new ArrayList<>();

            for (SlotDisplay s : inputs) {
               Set<String> items = new HashSet<>();

               for (ItemStack st : s.resolveForStacks(ctx)) {
                  if (!st.isEmpty()) {
                     items.add(BuiltInRegistries.ITEM.getKey(st.getItem()).toString());
                  }
               }

               if (!(s instanceof Empty) && RecipeData.unresolved(items)) {
                  return null;
               }

               slots.add(items);
            }

            ItemStack result = display.result().resolveForFirstStack(ctx);
            String res = result.isEmpty() ? "?" : BuiltInRegistries.ITEM.getKey(result.getItem()).toString();
            return new RecipeData(id, type, shaped, w, h, slots, res, result.getCount());
         }
      }
   }

   record RecipeScan(List<RecipeData> recipes, int skipped) {
   }
}

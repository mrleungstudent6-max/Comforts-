package com.flanks255.simplylight.util;

import cozyhome.CozyNamespaces;
import com.flanks255.simplylight.SimplyLightCommon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;

public class RecipeUnlocker {
    private static String modTag;
    private static int version;

    public static void register(String modId, int recipeVersion) {
        modTag = modId + "_unlocked";
        version = recipeVersion;
        MinecraftForge.EVENT_BUS.addListener(RecipeUnlocker::onPlayerLoggedIn);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        CompoundTag tag = player.getPersistentData();
        if (tag.contains(modTag) && tag.getIntOr(modTag, 0) >= version) {
            return;
        }

        if (player instanceof ServerPlayer) {
            MinecraftServer server = player.level().getServer();
            if (server != null) {
                var recipes = new ArrayList<>(server.getRecipeManager().getRecipes());
                recipes.removeIf((recipe -> !CozyNamespaces.of(recipe.id().location()).equals(SimplyLightCommon.MODID)));
                player.awardRecipes(recipes);
                tag.putInt(modTag, version);
            }
        }
    }
}

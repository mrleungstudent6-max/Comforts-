package com.modpackresolve.workshop;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker.api.recipe.type.CTShapedRecipeBase;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import lumien.custommainmenu.loader.LoaderHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.storage.LevelResource;

/** Everything of the workshop that depends on the Minecraft version, except input and drawing. */
public final class WorkCompat {

    private WorkCompat() {}

    public static Path configDir() {
        return LoaderHooks.configDir();
    }

    public static Path scriptsDir() {
        return CraftTweakerConstants.SCRIPT_DIR.toPath();
    }

    public static Path scriptLog() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("logs").resolve("crafttweaker.log");
    }

    public static boolean isModLoaded(String id) {
        return Services.PLATFORM.isModLoaded(id);
    }

    public static MinecraftServer server() {
        return Minecraft.getInstance().getSingleplayerServer();
    }

    /** The open screen, or null. */
    public static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    public static boolean inGame() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.player != null;
    }

    public static Path worldFolder(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
    }

    public static boolean worldExists(String folder) {
        return Minecraft.getInstance().getLevelSource().levelExists(folder);
    }

    /** A flat creative world without monsters. */
    public static void createWorld(Screen parent, String folder, String name) {
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), DataPackConfig.DEFAULT);
        RegistryAccess.RegistryHolder registries = RegistryAccess.builtin();
        FlatLevelSource flat = new FlatLevelSource(FlatLevelGeneratorSettings.getDefault(registries.registryOrThrow(Registry.BIOME_REGISTRY)));
        Registry<DimensionType> types = registries.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY);
        Minecraft.getInstance().createLevel(folder, settings, registries, new WorldGenSettings(0, false, false, WorldGenSettings.withOverworld(types,
                DimensionType.defaultDimensions(types, registries.registryOrThrow(Registry.BIOME_REGISTRY), registries.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY), 0), flat)));
    }

    public static void leaveWorld() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.level.disconnect();
        minecraft.clearLevel(new net.minecraft.client.gui.screens.GenericDirtMessageScreen(new TranslatableComponent("menu.savingLevel")));
        minecraft.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
    }

    /** Runs the scripts again, like /reload. The result is null, or what went wrong. Called on the client thread. */
    public static void reload(java.util.function.Consumer<Throwable> done) {
        MinecraftServer server = server();
        server.execute(() -> server.reloadResources(server.getPackRepository().getSelectedIds())
                .whenComplete((nothing, error) -> Minecraft.getInstance().execute(() -> done.accept(error))));
    }

    /** Asks the server thread, which owns recipes and loot tables. */
    private static <T> T ask(Supplier<T> question, T fallback) {
        MinecraftServer server = server();
        if (server == null) return fallback;
        try {
            return server.submit(question).get(20, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            Workshop.LOG.error("The world did not answer", e);
            return fallback;
        }
    }

    /** Items are not drawn with the position of everything else yet. */
    public static void drawItem(lumien.custommainmenu.compat.Gfx gfx, ItemStack stack, int x, int y) {
        com.mojang.blaze3d.vertex.PoseStack view = com.mojang.blaze3d.systems.RenderSystem.getModelViewStack();
        view.pushPose();
        view.mulPoseMatrix(gfx.pose.last().pose());
        com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
        Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(stack, x, y);
        view.popPose();
        com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
    }

    // Items

    private static final Map<String, List<ItemStack>> STACKS = new HashMap<>();

    /** Also works before a world is open, when there are no item stacks yet. */
    public static boolean itemExists(String id) {
        ResourceLocation name = ResourceLocation.tryParse(id);
        return name != null && Registry.ITEM.containsKey(name);
    }

    public static ItemStack stack(String id) {
        ResourceLocation name = ResourceLocation.tryParse(id);
        return name == null ? ItemStack.EMPTY : Registry.ITEM.getOptional(name).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    /** What to show for item IDs and #tags, separated by commas. */
    public static List<ItemStack> stacks(String ingredient) {
        return STACKS.computeIfAbsent(ingredient, all -> {
            List<ItemStack> stacks = new ArrayList<>();
            for (String id : all.split(",")) {
                if (!id.startsWith("#")) {
                    if (!stack(id).isEmpty()) stacks.add(stack(id));
                    continue;
                }
                net.minecraft.tags.Tag<Item> tag = net.minecraft.tags.ItemTags.getAllTags().getTag(ResourceLocation.tryParse(id.substring(1)));
                if (tag != null) for (Item item : tag.getValues()) stacks.add(new ItemStack(item));
            }
            return stacks;
        });
    }

    public static ItemStack icon(String ingredient) {
        List<ItemStack> stacks = stacks(ingredient);
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get((int) (System.currentTimeMillis() / 1000 % stacks.size()));
    }

    /** Tags can change with every reload. */
    public static void forgetTags() {
        STACKS.clear();
    }

    public static List<String> itemIds() {
        List<String> ids = new ArrayList<>();
        for (Item item : Registry.ITEM) if (item != Items.AIR) ids.add(Registry.ITEM.getKey(item).toString());
        return ids;
    }

    public static List<String> tagIds() {
        List<String> ids = new ArrayList<>();
        net.minecraft.tags.ItemTags.getAllTags().getAllTags().forEach((id, tag) -> {
            if (!tag.getValues().isEmpty()) ids.add("#" + id);
        });
        Collections.sort(ids);
        return ids;
    }

    public static String name(String ingredient) {
        if (ingredient.isEmpty()) return "";
        if (ingredient.startsWith("#") || ingredient.contains(",")) return ingredient.replace(",", ", ");
        ItemStack stack = stack(ingredient);
        return stack.isEmpty() ? ingredient : stack.getHoverName().getString();
    }

    public static String translate(String key) {
        return Language.getInstance().getOrDefault(key);
    }

    public static EditBox textBox(int x, int y, int width, String hint, String value, int length) {
        EditBox box = new EditBox(Minecraft.getInstance().font, x, y, width, 18, new TextComponent(hint)) {
            @Override
            public void renderButton(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float partialTick) {
                super.renderButton(pose, mouseX, mouseY, partialTick);
                if (getValue().isEmpty() && !isFocused()) Minecraft.getInstance().font.drawShadow(pose, hint, this.x + 4, this.y + 5, 0xFF707070);
            }
        };
        box.setMaxLength(length);
        box.setValue(value);
        return box;
    }

    // Recipes

    public static final class RecipeInfo {
        public String id = "";
        public String type = "";
        public String output = "";
        public int count = 1;
        /** As in a data pack, or null when it cannot be written. */
        public JsonObject json;
    }

    public static List<RecipeInfo> recipes() {
        return ask(() -> {
            MinecraftServer server = server();
            List<RecipeInfo> result = new ArrayList<>();
            for (Recipe<?> holder : server.getRecipeManager().getRecipes()) {
                Recipe<?> recipe = holder;
                RecipeInfo info = new RecipeInfo();
                info.id = holder.getId().toString();
                info.type = String.valueOf(Registry.RECIPE_TYPE.getKey(recipe.getType()));
                try {
                    ItemStack output = recipe.getResultItem();
                    if (output != null && !output.isEmpty()) {
                        info.output = Registry.ITEM.getKey(output.getItem()).toString();
                        info.count = output.getCount();
                        info.json = describe(recipe, output);
                    }
                } catch (RuntimeException e) {
                    Workshop.LOG.debug("Cannot show the recipe {}", info.id, e);
                }
                result.add(info);
            }
            result.sort(Comparator.comparing((RecipeInfo it) -> !it.id.startsWith("crafttweaker:")).thenComparing(it -> it.id));
            return result;
        }, Collections.<RecipeInfo>emptyList());
    }

    /** The recipe as in a data pack, as far as the workshop needs it. */
    private static JsonObject describe(Recipe<?> recipe, ItemStack output) {
        String type = String.valueOf(Registry.RECIPE_SERIALIZER.getKey(recipe.getSerializer()));
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        JsonObject result = new JsonObject();
        result.addProperty("id", Registry.ITEM.getKey(output.getItem()).toString());
        if (output.hasTag()) result.addProperty("nbt", true);
        json.add("result", result);
        List<Ingredient> ingredients = recipe.getIngredients();
        // CraftTweaker's own shaped recipes are not a ShapedRecipe here
        int width = recipe instanceof ShapedRecipe ? ((ShapedRecipe) recipe).getWidth() : recipe instanceof CTShapedRecipeBase ? ((CTShapedRecipeBase) recipe).getRecipeWidth() : 0;
        if (width > 0) {
            JsonArray pattern = new JsonArray();
            JsonObject keys = new JsonObject();
            StringBuilder row = new StringBuilder();
            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ingredient = ingredients.get(i);
                char key = ingredient.isEmpty() ? ' ' : (char) ('a' + i);
                if (key != ' ') keys.add(String.valueOf(key), ingredient.toJson());
                row.append(key);
                if (row.length() < width) continue;
                pattern.add(row.toString());
                row.setLength(0);
            }
            json.add("pattern", pattern);
            json.add("key", keys);
        } else if (type.equals("minecraft:crafting_shapeless")) {
            JsonArray all = new JsonArray();
            for (Ingredient ingredient : ingredients) all.add(ingredient.toJson());
            json.add("ingredients", all);
        } else if (!ingredients.isEmpty()) json.add("ingredient", ingredients.get(0).toJson());
        if (recipe instanceof AbstractCookingRecipe) {
            json.addProperty("experience", ((AbstractCookingRecipe) recipe).getExperience());
            json.addProperty("cookingtime", ((AbstractCookingRecipe) recipe).getCookingTime());
        }
        return json;
    }

    /** Fills the change with the recipe; false when it needs something that only a script can do. */
    public static boolean copyRecipe(RecipeInfo recipe, JsonObject change) {
        JsonObject json = recipe.json;
        if (json == null || recipe.output.isEmpty()) return false;
        JsonElement result = json.get("result");
        if (result == null) return false;
        if (result.isJsonObject() && (result.getAsJsonObject().has("components") || result.getAsJsonObject().has("nbt"))) return false;
        String type = Changes.string(json, "type");
        String[] grid = new String[9];
        java.util.Arrays.fill(grid, "");
        String kind;
        switch (type) {
            case "minecraft:crafting_shaped": {
                kind = "shaped";
                JsonArray pattern = json.getAsJsonArray("pattern");
                Map<Character, String> keys = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> key : json.getAsJsonObject("key").entrySet()) keys.put(key.getKey().charAt(0), ingredient(key.getValue()));
                if (keys.containsValue(null) || pattern.size() > 3) return false;
                for (int y = 0; y < pattern.size(); y++) {
                    String row = pattern.get(y).getAsString();
                    if (row.length() > 3) return false;
                    for (int x = 0; x < row.length(); x++) grid[y * 3 + x] = keys.getOrDefault(row.charAt(x), "");
                }
                break;
            }
            case "minecraft:crafting_shapeless": {
                kind = "shapeless";
                JsonArray all = json.getAsJsonArray("ingredients");
                if (all.size() > 9) return false;
                for (int i = 0; i < all.size(); i++) grid[i] = ingredient(all.get(i));
                break;
            }
            case "minecraft:smelting": kind = "furnace"; break;
            case "minecraft:blasting": kind = "blastFurnace"; break;
            case "minecraft:smoking": kind = "smoker"; break;
            case "minecraft:campfire_cooking": kind = "campfire"; break;
            case "minecraft:stonecutting": kind = "stoneCutter"; break;
            default: return false;
        }
        if (!type.startsWith("minecraft:crafting")) grid[4] = ingredient(json.get("ingredient"));
        JsonArray slots = new JsonArray();
        for (String slot : grid) {
            if (slot == null) return false;
            slots.add(slot);
        }
        change.addProperty("kind", kind);
        change.add("grid", slots);
        change.addProperty("output", recipe.output);
        change.addProperty("count", recipe.count);
        change.addProperty("xp", Changes.number(json, "experience", 0));
        change.addProperty("time", Changes.integer(json, "cookingtime", kind.equals("furnace") ? 200 : kind.equals("campfire") ? 600 : 100));
        return true;
    }

    /** IDs and #tags separated by commas, or null when it is something else. */
    private static String ingredient(JsonElement json) {
        if (json == null) return null;
        if (json.isJsonPrimitive()) return json.getAsString();
        if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            if (object.size() != 1) return null;
            return object.has("item") ? object.get("item").getAsString() : object.has("tag") ? "#" + object.get("tag").getAsString() : null;
        }
        List<String> parts = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
            String part = ingredient(element);
            if (part == null) return null;
            parts.add(part);
        }
        return String.join(",", parts);
    }

    // Loot tables

    public static List<String> lootTables() {
        return ask(() -> {
            List<String> ids = new ArrayList<>();
            for (ResourceLocation id : server().getLootTables().getIds()) ids.add(id.toString());
            Collections.sort(ids);
            return ids;
        }, Collections.<String>emptyList());
    }

    /** The pools of a loot table by name, as in a data pack; entries have their name as crafttweaker:name. */
    public static Map<String, JsonObject> lootTable(String id) {
        return ask(() -> {
            Map<String, JsonObject> pools = new LinkedHashMap<>();
            LootTableEditor editor = LootTableEditor.of(LootTableEditor.get(new ResourceLocation(id)));
            for (String pool : editor.poolNames()) {
                try {
                    pools.put(pool, editor.describe(pool));
                } catch (RuntimeException e) {
                    Workshop.LOG.warn("Cannot show the pool {} of {}", pool, id, e);
                }
            }
            return pools;
        }, Collections.<String, JsonObject>emptyMap());
    }
}

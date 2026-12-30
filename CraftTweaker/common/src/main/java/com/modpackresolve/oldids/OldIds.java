package com.modpackresolve.oldids;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Replaces the IDs that mods renamed, so blocks, items, and entities of older worlds are kept.
 * Based on BMC Pale Garden Patcher by MuonR (MIT). A rule is only active while the mod that owns the new IDs is
 * installed. This runs while classes are transformed, so it must not touch any Minecraft class.
 */
public final class OldIds {

    private static final Logger LOG = LogManager.getLogger("OldIds");
    /** The rules for Minecraft 1.20.6 and older differ from those for newer versions. */
    private static final boolean LEGACY = false;

    // Old path, new ID
    private static final String[] DTKUPD = {
            "pale_garden", "palegarden:pale_garden",
            "super_birch_biom", "minecraft:birch_forest",
            "pale_oak_log", "palegarden:pale_log",
            "syruped_pale_oak_log", "palegarden:pale_log",
            "stripped_oak_wood_log", "palegarden:pale_log",
            "pale_oak_wood", "palegarden:pale_wood",
            "stripped_pale_oak_wood", "palegarden:pale_wood",
            "pale_oak_leaves", "palegarden:pale_leaves",
            "pale_heart", "palegarden:creaking_heart",
            "pale_heart_active", "palegarden:creaking_heart",
            "pale_oak_planks", "palegarden:pale_plank",
            "pale_oak_button", "palegarden:pale_oak_button",
            "pale_wood_door", "palegarden:pale_oak_door",
            "pale_oak_fence", "palegarden:pale_oak_fence",
            "pale_oak_fence_gate", "palegarden:pale_oak_fence_gate",
            "pale_wood_trapdoor", "palegarden:pale_oak_trapdoor",
            "pale_oak_stairs", "palegarden:pale_oak_stairs",
            "pale_oak_slab", "palegarden:pale_oak_slab",
            "pale_vine", "palegarden:pale_vine",
            "pale_moss_carpet", "palegarden:pale_moss_carpet",
            "pale_moss", "palegarden:pale_moss_block",
            "green_birch_leaves", "minecraft:birch_leaves"
    };
    // Old path, new path
    private static final String[] PALE_GARDEN = {
            "pale_garden", "pale_garden",
            "pale_log", "pale_oak_log",
            "stripped_pale_log", "stripped_pale_oak_log",
            "pale_wood", "pale_oak_wood",
            "pale_leaves", "pale_oak_leaves",
            "creaking_heart", "creaking_heart",
            "pale_plank", "pale_oak_planks",
            "pale_oak_button", "pale_oak_button",
            "pale_oak_door", "pale_oak_door",
            "pale_oak_fence", "pale_oak_fence",
            "pale_oak_fence_gate", "pale_oak_fence_gate",
            "pale_wood_trapdoor", "pale_oak_trapdoor",
            "pale_oak_stairs", "pale_oak_stairs",
            "pale_oak_slab", "pale_oak_slab",
            "pale_vine", "pale_hanging_moss",
            "pale_moss_carpet", "pale_moss_carpet",
            "pale_moss_block", "pale_moss_block",
            "resin_block", "resin_block",
            "resin_bricks", "resin_brick",
            "resin_bricks_slab", "resin_brick_slab",
            "resin_brick_stairs", "resin_brick_stairs",
            "resin_brick_wall", "resin_brick_wall",
            "chiseled_resin_brick", "chiseled_resin_bricks",
            "eye_blossom", "closed_eyeblossom",
            "resin_clump", "resin_clump",
            "resin_brick", "resin_bricks",
            "creaking_spawn_egg", "creaking_spawn_egg",
            "creaking", "creaking"
    };
    private static final String[] WETLAND_WHIMSY = {
            "limestone", "lemonstone",
            "polished_limestone", "polished_lemonstone",
            "limestone_bricks", "lemonstone_bricks",
            "limestone_stairs", "lemonstone_stairs",
            "polished_limestone_stairs", "polished_lemonstone_stairs",
            "limestone_brick_stairs", "lemonstone_brick_stairs",
            "limestone_slab", "lemonstone_slab",
            "polished_limestone_slab", "polished_lemonstone_slab",
            "limestone_brick_slab", "lemonstone_brick_slab",
            "limestone_wall", "lemonstone_wall",
            "polished_limestone_wall", "polished_lemonstone_wall",
            "limestone_brick_wall", "lemonstone_brick_wall",
            "limestone_pillar", "lemonstone_pillar",
            "limestone_brazier", "lemonstone_brazier",
            "limestone_blob_swamp", "lemonstone_blob_swamp",
            "limestone_blob_marsh", "lemonstone_blob_marsh",
            "blemish", "filth",
            "blemish_spawn_egg", "filth_spawn_egg",
            "blemish_rod", "filth_rod",
            "bloodcap_mushroom", "fellcap_mushroom",
            "bloodcap_mushroom_block", "fellcap_mushroom_block",
            "potted_bloodcap_mushroom", "potted_fellcap_mushroom",
            "bloodcap_spores", "fellcap_spores",
            "bloodcap_surface", "fellcap_surface",
            "bloodcap_immune", "fellcap_immune",
            "bloodcap_patch", "fellcap_patch",
            "bloodcap_patch_surface", "fellcap_patch_surface",
            "huge_bloodcap_mushroom", "huge_fellcap_mushroom",
            "disc", "music_disc_nuke_the_swamps",
            "swamp_spider", "infected_spider",
            "swamp_spider_spawn_egg", "infected_spider_spawn_egg",
            "swamp_spider_sheared", "infected_spider_sheared",
            "swamp_spider_shearing", "infected_spider_shearing"
    };
    /** Wetland Whimsy 2.0 for Minecraft 1.20.1 did not rename these, or does not have them. */
    private static final Set<String> NOT_RENAMED_ON_1_20 = new HashSet<>(Arrays.asList(
            "blemish_rod",
            "potted_bloodcap_mushroom",
            "bloodcap_spores",
            "bloodcap_surface",
            "bloodcap_immune",
            "disc",
            "bloodcap_mushroom",
            "bloodcap_mushroom_block",
            "bloodcap_patch",
            "bloodcap_patch_surface",
            "huge_bloodcap_mushroom"
    ));

    /** Old namespace to old path to the parts of the new ID. */
    private static final Map<String, Map<String, String[]>> RULES = new HashMap<>();

    static {
        try {
            if(modVersion("bmcpalegardenpatcher") == null) {
                addRules();
            } else {
                LOG.info("The standalone BMC Pale Garden Patcher is installed, the built-in copy stays off");
            }
        } catch(final Throwable e) {
            RULES.clear();
            LOG.warn("Could not look up the installed mods, old IDs are not replaced", e);
        }
        if(!RULES.isEmpty()) {
            LOG.info("Replacing old IDs of {}", RULES.keySet());
        }
    }

    private OldIds() {}

    static boolean active() {

        return !RULES.isEmpty();
    }

    /** Old namespace to the number of IDs that are replaced. */
    public static Map<String, Integer> summary() {

        final Map<String, Integer> result = new java.util.TreeMap<>();
        RULES.forEach((namespace, paths) -> result.put(namespace, paths.size()));
        return result;
    }

    /** Called from the constructor of the ID class. */
    public static String[] replace(final String[] id) {

        return id.length == 2 ? replace(id[0], id[1]) : id;
    }

    /** Called from the methods that parse IDs. */
    public static String[] replace(final String namespace, final String path) {

        final Map<String, String[]> paths = RULES.get(namespace);
        final String[] id = paths == null ? null : paths.get(path);
        return id == null ? new String[] {namespace, path} : id.clone();
    }

    private static void addRules() throws ReflectiveOperationException {

        final String biomesWeveGone = modVersion("biomeswevegone");
        // Every line of versions renamed it on its own: 1.7 for Minecraft 1.20.1, 2.5 for 1.21.1, 3.2 for 1.21.4, 4.1 for 1.21.8
        if(atLeast(biomesWeveGone, 4, 1) || within(biomesWeveGone, 3, 2) || within(biomesWeveGone, 2, 5) || within(biomesWeveGone, 1, 7)) {
            add("biomeswevegone", "skyrise_vale", "biomeswevegone:skyris_vale");
        }
        if(atLeast(modVersion("wetland_whimsy"), 2, 0, 0)) {
            for(int i = 0; i < WETLAND_WHIMSY.length; i += 2) {
                if(!LEGACY || !NOT_RENAMED_ON_1_20.contains(WETLAND_WHIMSY[i])) {
                    add("wetland_whimsy", WETLAND_WHIMSY[i], "wetland_whimsy:" + WETLAND_WHIMSY[i + 1]);
                }
            }
        }
        if(!LEGACY) {
            return;
        }
        final boolean paleGarden = modVersion("palegarden") != null;
        final String vanillaBackport = modVersion("vanillabackport");
        if(!paleGarden && vanillaBackport != null) {
            // Vanilla Backport 1.1.5 moved its blocks and items to the minecraft namespace
            final String namespace = atLeast(vanillaBackport, 1, 1, 5) ? "minecraft:" : "vanillabackport:";
            for(int i = 0; i < PALE_GARDEN.length; i += 2) {
                add("palegarden", PALE_GARDEN[i], namespace + PALE_GARDEN[i + 1]);
            }
        }
        if(modVersion("dtkupd") == null && (paleGarden || vanillaBackport != null)) {
            for(int i = 0; i < DTKUPD.length; i += 2) {
                final String[] id = DTKUPD[i + 1].split(":");
                add("dtkupd", DTKUPD[i], String.join(":", replace(id[0], id[1])));
            }
        }
    }

    private static void add(final String namespace, final String path, final String id) {

        RULES.computeIfAbsent(namespace, it -> new HashMap<>()).put(path, id.split(":"));
    }

    /** Compares versions such as 2.5.1, 2.0.lite-1.20.1, and 1.20.1-1.1.5, the last one starts with the Minecraft version. */
    static boolean atLeast(final String version, final int... minimum) {

        if(version == null) {
            return false;
        }
        final String[] parts = version.replaceFirst("^(1\\.(1[6-9]|2[0-9])|2[6-9]\\.[0-9]+)(\\.[0-9]+)?-(?=[0-9])", "").split("[-+]")[0].split("\\.");
        if(!parts[0].matches("[0-9]{1,6}")) {
            LOG.warn("Cannot read the version '{}', its old IDs are not replaced", version);
            return false;
        }
        for(int i = 0; i < minimum.length; i++) {
            final int part = i < parts.length && parts[i].matches("[0-9]{1,6}") ? Integer.parseInt(parts[i]) : 0;
            if(part != minimum[i]) {
                return part > minimum[i];
            }
        }
        return true;
    }

    /** At least this minor version, but not a newer major version. */
    private static boolean within(final String version, final int major, final int minor) {

        return atLeast(version, major, minor) && !atLeast(version, major + 1);
    }

    /** The version of a mod, or null when it is not installed. The mod loaders differ too much for a direct call. */
    private static String modVersion(final String id) throws ReflectiveOperationException {

        final boolean neoForge = find("net.neoforged.fml.loading.LoadingModList") != null;
        if(!neoForge && find("net.minecraftforge.fml.loading.LoadingModList") == null) {
            final Class<?> fabric = Class.forName("net.fabricmc.loader.api.FabricLoader");
            final Object container = ((Optional<?>) fabric.getMethod("getModContainer", String.class)
                    .invoke(fabric.getMethod("getInstance").invoke(null), id)).orElse(null);
            if(container == null) {
                return null;
            }
            final Object metadata = find("net.fabricmc.loader.api.ModContainer").getMethod("getMetadata").invoke(container);
            final Object version = find("net.fabricmc.loader.api.metadata.ModMetadata").getMethod("getVersion").invoke(metadata);
            return (String) find("net.fabricmc.loader.api.Version").getMethod("getFriendlyString").invoke(version);
        }
        final String loader = neoForge ? "net.neoforged" : "net.minecraftforge";
        final Class<?> list = Class.forName(loader + ".fml.loading.LoadingModList");
        final Method byId = list.getMethod("getModFileById", String.class);
        Object instance = null;
        if(!Modifier.isStatic(byId.getModifiers())) {
            try {
                instance = list.getMethod("get").invoke(null);
            } catch(final NoSuchMethodException e) {
                final Class<?> fml = Class.forName(loader + ".fml.loading.FMLLoader");
                instance = fml.getMethod("getLoadingModList").invoke(fml.getMethod("getCurrent").invoke(null));
            }
        }
        final Object file = byId.invoke(instance, id);
        if(file != null) {
            for(final Object mod : (List<?>) file.getClass().getMethod("getMods").invoke(file)) {
                if(id.equals(mod.getClass().getMethod("getModId").invoke(mod))) {
                    return String.valueOf(mod.getClass().getMethod("getVersion").invoke(mod));
                }
            }
        }
        return null;
    }

    private static Class<?> find(final String name) {

        try {
            return Class.forName(name);
        } catch(final ClassNotFoundException e) {
            return null;
        }
    }

}

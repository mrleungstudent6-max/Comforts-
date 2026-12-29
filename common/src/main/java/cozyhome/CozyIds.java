/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package cozyhome;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gives everything of the nine mods an id that starts with "cozyhome:".
 * The code of the mods, data packs and old worlds go on using the old ids: these are rewritten when they are read.
 * The idea is from BMC Pale Garden Patcher by MuonR.
 * <p>
 * It is only active in the combined jars: tools/merge_doors.py adds the mixin, and moves the files with the same rules.
 * Runs while the classes of Minecraft load, so it must not use any of them.
 */
public final class CozyIds {

    public static final String NAMESPACE = "cozyhome";
    private static final Logger LOGGER = LoggerFactory.getLogger(NAMESPACE);
    private static final Set<String> OLD = Set.of("comforts", "decorative_blocks", "simplylight", "upper", "ultimatedoors", "malisiscore", "malisisdoors", "mcwdoors", "dramaticdoors", "extradoors", "door_knocking");
    /** Names which are not only used for something in the game: saved player data, network channels, and the ability sold by Fast Trade. */
    private static final Set<String> KEEP = Set.of("sleep_tracker", "sleep_data", "main", "red_sandstone_wall_elevator");
    /** The folders of files which are named after a block, item, recipe or tag. */
    private static final Set<String> FOLDERS = Set.of("item", "blocks", "blockstates", "items", "models", "models/item", "textures/item", "sounds", "particles",
            "recipe", "recipes", "advancement", "advancements", "loot_table/blocks", "loot_tables/blocks", "tags/block",
            "tags/blocks", "tags/item", "tags/items", "tags/fluid", "tags/fluids", "timeline", "tags/timeline");
    /** new path -> old namespace */
    private static final Map<String, String> ORIGINS = new ConcurrentHashMap<>();

    static {
        try (InputStream in = CozyIds.class.getResourceAsStream("/META-INF/cozyhome-origins.txt")) {
            if (in != null) {
                new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().map(line -> line.split(" "))
                        .forEach(line -> ORIGINS.put(line[1], line[0]));
            }
        } catch (IOException e) {
            LOGGER.warn("Cannot read the list of the original mods", e);
        }
    }

    private CozyIds() {
    }

    /** The new path in the namespace cozyhome, or null when the id stays as it is. */
    public static String remap(String namespace, String path) {
        if (!OLD.contains(namespace)) return null;
        int slash = path.lastIndexOf('/');
        if (slash >= 0 && !FOLDERS.contains(path.substring(0, slash))) return null;
        String name = path.substring(slash + 1);
        if (KEEP.contains(name)) return null;
        // "recipes/name" without an extension is the advancement which unlocks a recipe, not a recipe file
        if (slash >= 0 && name.indexOf('.') < 0 && path.startsWith("recipes/")) return null;
        String renamed = rename(namespace, name);
        if (slash >= 0) return path.substring(0, slash + 1) + renamed;
        ORIGINS.putIfAbsent(renamed, namespace);
        return renamed;
    }

    /** Extra Doors and Malisis Doors have nine doors with the same name as a door of Macaw's Doors. */
    private static String rename(String namespace, String name) {
        int dot = name.indexOf('.');
        String base = dot < 0 ? name : name.substring(0, dot);
        if (namespace.equals("extradoors") && base.endsWith("_glass_door")) return "extra_" + name;
        if (namespace.equals("malisisdoors") && base.equals("jail_door")) return "malisis_" + name;
        return name;
    }

    /** The mod which something of ours comes from; other ids keep their namespace. */
    public static String origin(String namespace, String path) {
        return namespace.equals(NAMESPACE) ? ORIGINS.getOrDefault(path, namespace) : namespace;
    }
}

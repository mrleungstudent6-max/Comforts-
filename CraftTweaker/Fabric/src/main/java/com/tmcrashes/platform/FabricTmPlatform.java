package com.tmcrashes.platform;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.ModOrigin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class FabricTmPlatform implements TmPlatform {

    @Override
    public String loaderName() {
        return "Fabric";
    }

    @Override
    public boolean isDedicatedServer() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    }

    @Override
    public Path gameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public List<ScannedMod> mods() {
        return FabricLoader.getInstance().getAllMods().stream()
                .map(FabricTmPlatform::scanned)
                .sorted(Comparator.comparing(ScannedMod::id))
                .toList();
    }

    private static ScannedMod scanned(ModContainer mod) {
        ModMetadata meta = mod.getMetadata();
        ScannedMod.Files files = new ModFiles(mod);
        return new ScannedMod(meta.getId(), meta.getName(), meta.getVersion().getFriendlyString(), source(mod), topId(mod), mixinConfigs(files), files);
    }

    private static String topId(ModContainer mod) {
        ModContainer current = mod;
        for(int guard = 0; guard < 16 && current.getContainingMod().isPresent(); guard++) {
            current = current.getContainingMod().get();
        }
        return current.getMetadata().getId();
    }

    private static String source(ModContainer mod) {
        try {
            ModOrigin origin = mod.getOrigin();
            return switch(origin.getKind()) {
                case PATH -> origin.getPaths().isEmpty() ? "?" : origin.getPaths().get(0).getFileName().toString();
                case NESTED -> "inside " + origin.getParentModId() + " (" + origin.getParentSubLocation() + ")";
                default -> "unknown origin";
            };
        } catch(RuntimeException e) {
            return "origin unavailable";
        }
    }

    private static List<String> mixinConfigs(ScannedMod.Files files) {
        List<String> configs = new ArrayList<>();
        try {
            byte[] json = files.read("fabric.mod.json");
            if(json == null) {
                return configs;
            }
            JsonObject meta = new JsonParser().parse(new String(json, StandardCharsets.UTF_8)).getAsJsonObject();
            if(meta.has("mixins")) {
                for(JsonElement element : meta.getAsJsonArray("mixins")) {
                    if(element.isJsonPrimitive()) {
                        configs.add(element.getAsString());
                    } else if(element.isJsonObject() && element.getAsJsonObject().has("config")) {
                        configs.add(element.getAsJsonObject().get("config").getAsString());
                    }
                }
            }
        } catch(IOException | RuntimeException e) {
            com.tmcrashes.TmCrashes.LOG.warn("[TmCrashes] Unable to read the metadata of a mod", e);
        }
        return configs;
    }

    private record ModFiles(ModContainer mod) implements ScannedMod.Files {

        @Override
        public boolean has(String path) {
            try {
                return mod.findPath(path).filter(Files::exists).isPresent();
            } catch(RuntimeException e) {
                return false;
            }
        }

        @Override
        public byte[] read(String path) throws IOException {
            Optional<Path> found = mod.findPath(path);
            return found.isPresent() ? Files.readAllBytes(found.get()) : null;
        }
    }
}

package com.tmcrashes.platform;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.moddiscovery.ModFile;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.locating.IModFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public final class NeoForgeTmPlatform implements TmPlatform {

    @Override
    public String loaderName() {
        return "NeoForge";
    }

    @Override
    public boolean isDedicatedServer() {
        return FMLEnvironment.dist.isDedicatedServer();
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public List<ScannedMod> mods() {
        return ModList.get().getModFiles().stream()
                .filter(info -> !info.getMods().isEmpty())
                .map(info -> scanned(info.getFile()))
                .sorted(Comparator.comparing(ScannedMod::id))
                .toList();
    }

    private static ScannedMod scanned(IModFile file) {
        IModInfo mod = file.getModInfos().getFirst();
        IModFile top = file;
        for(int guard = 0; guard < 16; guard++) {
            IModFile parent = top.getDiscoveryAttributes().parent();
            // A parent without a mod is just a container, for example a language provider
            if(parent == null || parent.getModInfos().isEmpty()) {
                break;
            }
            top = parent;
        }
        String source = top == file ? file.getFileName() : "inside " + top.getModInfos().getFirst().getModId() + " (" + file.getFileName() + ")";
        List<String> mixins = file instanceof ModFile modFile
                ? ((List<?>) modFile.getMixinConfigs()).stream().map(NeoForgeTmPlatform::configName).toList()
                : List.of();
        return new ScannedMod(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString(), source,
                top.getModInfos().getFirst().getModId(), mixins, new ModFiles(file));
    }

    // Later NeoForge versions for 1.21.1 list records with a config name, and earlier ones list the names themselves
    private static String configName(Object config) {
        if(config instanceof String name) {
            return name;
        }
        try {
            return (String) config.getClass().getMethod("config").invoke(config);
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to read a mixin config of a mod", e);
        }
    }

    private record ModFiles(IModFile file) implements ScannedMod.Files {

        @Override
        public boolean has(String path) {
            return Files.exists(file.findResource(path.split("/")));
        }

        @Override
        public byte[] read(String path) throws IOException {
            Path found = file.findResource(path.split("/"));
            return Files.exists(found) ? Files.readAllBytes(found) : null;
        }
    }
}

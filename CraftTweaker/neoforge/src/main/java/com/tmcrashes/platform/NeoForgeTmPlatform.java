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

    // This NeoForge does not tell which mod a nested file came with, so every file stands for itself
    private static ScannedMod scanned(IModFile file) {
        IModInfo mod = file.getModInfos().get(0);
        List<String> mixins = file instanceof ModFile modFile
                ? List.copyOf(modFile.getMixinConfigs())
                : List.of();
        return new ScannedMod(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString(), file.getFileName(),
                mod.getModId(), mixins, new ModFiles(file));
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

package com.tmcrashes.platform;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.locating.IModFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class ForgeTmPlatform implements TmPlatform {

    @Override
    public String loaderName() {
        return "Forge";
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

    // Forge does not tell which mod a nested file came with, so every file stands for itself
    private static ScannedMod scanned(IModFile file) {
        IModInfo mod = file.getModInfos().get(0);
        return new ScannedMod(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString(), file.getFileName(),
                mod.getModId(), mixinConfigs(file), new ModFiles(file));
    }

    private static List<String> mixinConfigs(IModFile file) {
        String configs = file.getSecureJar().moduleDataProvider().getManifest().getMainAttributes().getValue("MixinConfigs");
        return configs == null ? List.of() : Arrays.stream(configs.split(",")).map(String::trim).filter(it -> !it.isEmpty()).toList();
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

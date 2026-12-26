package com.tmcrashes.platform;

import java.util.Collections;
import java.util.stream.Collectors;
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
                .collect(Collectors.toList());
    }

    // Forge does not tell which mod a nested file came with, so every file stands for itself
    private static ScannedMod scanned(IModFile file) {
        IModInfo mod = file.getModInfos().get(0);
        return new ScannedMod(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString(), file.getFileName(),
                mod.getModId(), mixinConfigs(file), new ModFiles(file));
    }

    private static List<String> mixinConfigs(IModFile file) {
        String configs = file.getLocator().findManifest(file.getFilePath()).map(it -> it.getMainAttributes().getValue("MixinConfigs")).orElse(null);
        return configs == null ? Collections.emptyList() : Arrays.stream(configs.split(",")).map(String::trim).filter(it -> !it.isEmpty()).collect(Collectors.toList());
    }

    private static final class ModFiles implements ScannedMod.Files {
       private final IModFile file;

       private ModFiles(IModFile file) {
          this.file = file;
       }

       public IModFile file() {
          return this.file;
       }

        @Override
        public boolean has(String path) {
            return Files.exists(file.findResource(path));
        }

        @Override
        public byte[] read(String path) throws IOException {
            Path found = file.findResource(path);
            return Files.exists(found) ? Files.readAllBytes(found) : null;
        }
    }
}

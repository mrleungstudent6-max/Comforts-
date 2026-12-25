package com.tmcrashes.platform;

import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;

/** Everything the scanner needs to know about the mod loader. */
public interface TmPlatform {

    TmPlatform INSTANCE = ServiceLoader.load(TmPlatform.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No TmCrashes platform found"));

    String loaderName();

    boolean isDedicatedServer();

    Path gameDir();

    /** Every loaded mod file, nested ones included, sorted by id. */
    List<ScannedMod> mods();
}

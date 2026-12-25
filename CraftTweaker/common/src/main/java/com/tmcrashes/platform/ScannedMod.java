package com.tmcrashes.platform;

import java.io.IOException;
import java.util.List;

/**
 * A loaded mod file.
 *
 * @param id           the id of the (first) mod in the file
 * @param topId        the id of the outermost mod that brings this one along
 * @param source       where the file comes from, for the report
 * @param mixinConfigs the names of the mixin configs that the file declares
 * @param files        access to the files inside
 */
public record ScannedMod(String id, String name, String version, String source, String topId, List<String> mixinConfigs, Files files) {

    public interface Files {

        boolean has(String path);

        /** The contents of a file, or null when it does not exist. */
        byte[] read(String path) throws IOException;
    }
}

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
public final class ScannedMod {
   private final String id;
   private final String name;
   private final String version;
   private final String source;
   private final String topId;
   private final List<String> mixinConfigs;
   private final Files files;

   public ScannedMod(String id, String name, String version, String source, String topId, List<String> mixinConfigs, Files files) {
      this.id = id;
      this.name = name;
      this.version = version;
      this.source = source;
      this.topId = topId;
      this.mixinConfigs = mixinConfigs;
      this.files = files;
   }

   public String id() {
      return this.id;
   }

   public String name() {
      return this.name;
   }

   public String version() {
      return this.version;
   }

   public String source() {
      return this.source;
   }

   public String topId() {
      return this.topId;
   }

   public List<String> mixinConfigs() {
      return this.mixinConfigs;
   }

   public Files files() {
      return this.files;
   }

    public interface Files {

        boolean has(String path);

        /** The contents of a file, or null when it does not exist. */
        byte[] read(String path) throws IOException;
    }
}

package com.tmcrashes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tmcrashes.core.MixinClassParser;
import com.tmcrashes.core.MixinInjection;
import com.tmcrashes.core.MixinRefmap;
import com.tmcrashes.platform.ScannedMod;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class MixinScanner {
   /** The scanner's own hooks; the other mixins of this mod are checked like those of any mod. */
   private static final String OWN_CONFIG = "tmcrashes.mixins.json";

   private MixinScanner() {
   }

   static MixinScanner.Result scan(ModIndex index) {
      List<MixinInjection> out = new ArrayList<>();
      List<String> errors = new ArrayList<>();
      int[] counts = new int[2];

      for (ScannedMod mod : index.all()) {
         for (String cfg : mod.mixinConfigs()) {
            if (!cfg.equals(OWN_CONFIG)) {
               try {
                  scanConfig(mod, cfg, out, errors, counts);
               } catch (Throwable e) {
                  errors.add(mod.id() + ": scan of " + cfg + " failed (" + e + ")");
               }
            }
         }
      }

      return new MixinScanner.Result(out, counts[0], counts[1], errors);
   }

   private static void scanConfig(ScannedMod mod, String cfg, List<MixinInjection> out, List<String> errors, int[] counts) throws Exception {
      byte[] bytes = mod.files().read(cfg);
      if (bytes == null) {
         errors.add(mod.id() + ": mixin config " + cfg + " not found");
         return;
      }

      counts[0]++;
      JsonObject conf = new JsonParser().parse(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
      String pkg = conf.has("package") ? conf.get("package").getAsString() : "";
      MixinRefmap refmap = MixinRefmap.EMPTY;
      if (conf.has("refmap")) {
         try {
            byte[] map = mod.files().read(conf.get("refmap").getAsString());
            if (map != null) {
               refmap = MixinRefmap.parse(new String(map, StandardCharsets.UTF_8));
            }
         } catch (Throwable e) {
            errors.add(mod.id() + ": cannot read refmap (" + e + ")");
         }
      }

      for (String key : new String[]{"mixins", "client", "server"}) {
         if (conf.has(key) && conf.get(key).isJsonArray()) {
            for (JsonElement m : conf.getAsJsonArray(key)) {
               if (!m.isJsonNull()) {
                  String cls = (pkg.isEmpty() ? "" : pkg + ".") + m.getAsString();

                  try {
                     byte[] code = mod.files().read(cls.replace('.', '/') + ".class");
                     if (code == null) {
                        errors.add(mod.id() + ": mixin class " + cls + " not found");
                     } else {
                        out.addAll(MixinClassParser.parse(code, mod.topId(), refmap));
                        counts[1]++;
                     }
                  } catch (Throwable e) {
                     errors.add(mod.id() + ": cannot read " + cls + " (" + e + ")");
                  }
               }
            }
         }
      }
   }

   static final class Result {
      private final List<MixinInjection> injections;
      private final int configs;
      private final int classes;
      private final List<String> errors;

      Result(List<MixinInjection> injections, int configs, int classes, List<String> errors) {
         this.injections = injections;
         this.configs = configs;
         this.classes = classes;
         this.errors = errors;
      }

      public List<MixinInjection> injections() {
         return this.injections;
      }

      public int configs() {
         return this.configs;
      }

      public int classes() {
         return this.classes;
      }

      public List<String> errors() {
         return this.errors;
      }
   }
}

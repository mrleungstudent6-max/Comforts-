package com.tmcrashes;

import java.util.stream.Collectors;
import com.tmcrashes.core.ReportWriter;
import com.tmcrashes.platform.ScannedMod;
import com.tmcrashes.platform.TmPlatform;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModIndex {
   private final List<ScannedMod> mods = TmPlatform.INSTANCE.mods();
   private final Map<String, String> classOwner = new HashMap<>();

   public List<ScannedMod> all() {
      return this.mods;
   }

   public List<ReportWriter.ModInfo> infos() {
      return this.mods.stream().map(m -> new ReportWriter.ModInfo(m.id(), m.name(), m.version(), m.source())).collect(Collectors.toList());
   }

   public String ownerOf(Class<?> cls) {
      String name = cls.getName();
      int lambda = name.indexOf("$$Lambda");
      if (lambda > 0) {
         name = name.substring(0, lambda);
      }

      int slash = name.indexOf('/');
      if (slash > 0) {
         name = name.substring(0, slash);
      }

      return this.ownerOf(name);
   }

   public synchronized String ownerOf(String className) {
      return this.classOwner.computeIfAbsent(className, name -> {
         String file = name.replace('.', '/') + ".class";

         for (ScannedMod m : this.mods) {
            if (m.files().has(file)) {
               return m.topId();
            }
         }

         return "unknown";
      });
   }
}

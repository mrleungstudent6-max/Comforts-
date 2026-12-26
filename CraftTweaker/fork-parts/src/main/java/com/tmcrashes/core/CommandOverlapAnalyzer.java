package com.tmcrashes.core;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;

public final class CommandOverlapAnalyzer {
   private CommandOverlapAnalyzer() {
   }

   public static List<Finding> overrides(Collection<String[]> overrides) {
      List<Finding> out = new ArrayList<>();

      for (String[] o : overrides) {
         out.add(
            new Finding(
               Finding.Severity.CONFIRMED,
               "Command / Same path replaced",
               new ArrayList<>(new TreeSet<>(Arrays.asList(o[1], o[2]))),
               o[0],
               "Both mods register this exact command path. Brigadier keeps only the last one, so the first mod's version of this command no longer runs.",
               Arrays.asList(o[1] + ": registered " + o[0] + " first", o[2] + ": registered the same path later and replaced it (seen at registration time)")
            )
         );
      }

      return out;
   }

   public static List<Finding> analyze(Collection<CommandOverlapAnalyzer.CommandEntry> entries) {
      Map<String, List<CommandOverlapAnalyzer.CommandEntry>> byRoot = new TreeMap<>();

      for (CommandOverlapAnalyzer.CommandEntry e : entries) {
         byRoot.computeIfAbsent(e.root(), k -> new ArrayList<>()).add(e);
      }

      List<Finding> out = new ArrayList<>();

      for (Entry<String, List<CommandOverlapAnalyzer.CommandEntry>> r : byRoot.entrySet()) {
         Set<String> mods = new TreeSet<>();

         for (CommandOverlapAnalyzer.CommandEntry e : r.getValue()) {
            mods.add(e.modId());
         }

         if (mods.size() >= 2) {
            Set<String> nonVanilla = new TreeSet<>(mods);
            nonVanilla.remove("minecraft");
            nonVanilla.remove("unknown");
            boolean twoMods = nonVanilla.size() >= 2;
            List<String> ev = new ArrayList<>();

            for (CommandOverlapAnalyzer.CommandEntry e : r.getValue()) {
               ev.add(e.modId() + ": " + e.path());
            }

            if (ev.size() > 40) {
               int more = ev.size() - 40;
               ev = new ArrayList<>(ev.subList(0, 40));
               ev.add("... " + more + " more paths");
            }

            String reason = twoMods
               ? "Several mods register code under the same root command. Different sub-commands can coexist, but if two mods registered the same path, the one registered last silently replaces the other."
               : "A mod adds or replaces parts of this command next to vanilla. Check that vanilla behaviour of these paths is still as expected.";
            out.add(
               new Finding(
                  twoMods ? Finding.Severity.POTENTIAL : Finding.Severity.INFORMATION,
                  "Command / Shared root command",
                  new ArrayList<>(mods),
                  "/" + r.getKey(),
                  reason,
                  ev
               )
            );
         }
      }

      return out;
   }

   public static final class CommandEntry {
      private final String path;
      private final String modId;

      public CommandEntry(String path, String modId) {
         this.path = path;
         this.modId = modId;
      }

      public String path() {
         return this.path;
      }

      public String modId() {
         return this.modId;
      }
      public String root() {
         String p = this.path.startsWith("/") ? this.path.substring(1) : this.path;
         int sp = p.indexOf(32);
         return sp < 0 ? p : p.substring(0, sp);
      }
   }
}

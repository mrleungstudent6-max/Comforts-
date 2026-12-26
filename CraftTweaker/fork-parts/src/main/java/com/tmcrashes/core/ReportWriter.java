package com.tmcrashes.core;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ReportWriter {
   private ReportWriter() {
   }

   public static String write(String header, List<ReportWriter.ModInfo> mods, List<String> notes, List<Finding> findings) {
      StringBuilder sb = new StringBuilder();
      sb.append("==== TmCrashes report ====\n").append(header).append("\n\n");
      Map<Finding.Severity, List<Finding>> by = group(findings);
      sb.append("Summary:\n");

      for (Finding.Severity s : Finding.Severity.values()) {
         sb.append(String.format("  %-12s %d%n", s.name(), by.get(s).size()));
      }

      sb.append("\nSeverity meaning:\n")
         .append("  CONFIRMED   - direct evidence that one mod blocks or replaces another.\n")
         .append("  HIGH_RISK   - same target changed in a clearly overlapping way; result not proven.\n")
         .append("  POTENTIAL   - code paths or conditions may overlap.\n")
         .append("  INFORMATION - related, but no strong reason to expect a conflict.\n");
      if (!notes.isEmpty()) {
         sb.append("\nScan notes:\n");

         for (String n : notes) {
            sb.append("  - ").append(n).append('\n');
         }
      }

      for (Finding.Severity s : Finding.Severity.values()) {
         List<Finding> list = by.get(s);
         if (!list.isEmpty()) {
            sb.append("\n==== ").append(s.name()).append(" (").append(list.size()).append(") ====\n");
            int i = 1;

            for (Finding f : list) {
               sb.append('\n').append(i++).append(". [").append(f.category()).append("] ").append(f.subject()).append('\n');
               sb.append("   Mods: ").append(String.join(", ", f.mods())).append('\n');
               sb.append("   Why: ").append(f.reason()).append('\n');
               sb.append("   Evidence:\n");

               for (String e : f.evidence()) {
                  sb.append("     - ").append(e).append('\n');
               }
            }
         }
      }

      sb.append("\n==== Installed mods (").append(mods.size()).append(") ====\n");

      for (ReportWriter.ModInfo m : mods) {
         sb.append("  ").append(m.id()).append("  ").append(m.version()).append("  \"").append(m.name()).append("\"  ").append(m.source()).append('\n');
      }

      return sb.toString();
   }

   public static Map<Finding.Severity, List<Finding>> group(List<Finding> findings) {
      Map<Finding.Severity, List<Finding>> by = new EnumMap<>(Finding.Severity.class);

      for (Finding.Severity s : Finding.Severity.values()) {
         by.put(s, new ArrayList<>());
      }

      for (Finding f : findings) {
         by.get(f.severity()).add(f);
      }

      return by;
   }

   public static final class ModInfo {
      private final String id;
      private final String name;
      private final String version;
      private final String source;

      public ModInfo(String id, String name, String version, String source) {
         this.id = id;
         this.name = name;
         this.version = version;
         this.source = source;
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
   }
}

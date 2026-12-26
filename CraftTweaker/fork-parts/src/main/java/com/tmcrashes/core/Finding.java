package com.tmcrashes.core;

import java.util.List;

public final class Finding {
   private final Finding.Severity severity;
   private final String category;
   private final List<String> mods;
   private final String subject;
   private final String reason;
   private final List<String> evidence;

   public Finding(Finding.Severity severity, String category, List<String> mods, String subject, String reason, List<String> evidence) {
      this.severity = severity;
      this.category = category;
      this.mods = mods;
      this.subject = subject;
      this.reason = reason;
      this.evidence = evidence;
   }

   public Finding.Severity severity() {
      return this.severity;
   }

   public String category() {
      return this.category;
   }

   public List<String> mods() {
      return this.mods;
   }

   public String subject() {
      return this.subject;
   }

   public String reason() {
      return this.reason;
   }

   public List<String> evidence() {
      return this.evidence;
   }
   public static enum Severity {
      CONFIRMED,
      HIGH_RISK,
      POTENTIAL,
      INFORMATION;
   }
}

package com.tmcrashes.core;

import java.util.List;

public record Finding(Finding.Severity severity, String category, List<String> mods, String subject, String reason, List<String> evidence) {
   public static enum Severity {
      CONFIRMED,
      HIGH_RISK,
      POTENTIAL,
      INFORMATION;
   }
}

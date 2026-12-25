package com.tmcrashes.core;

import java.util.List;
import java.util.Set;

public record RecipeData(String id, String station, boolean shaped, int width, int height, List<Set<String>> slots, String result, int count) {
   public static final String PICK_OUTPUT = " (pick output)";

   public static boolean unresolved(Set<String> items) {
      return items.isEmpty() || items.size() == 1 && items.contains("minecraft:barrier");
   }

   public String namespace() {
      int i = this.id.indexOf(58);
      return i < 0 ? "minecraft" : this.id.substring(0, i);
   }

   public int filled() {
      int n = 0;

      for (Set<String> s : this.slots) {
         if (!s.isEmpty()) {
            n++;
         }
      }

      return n;
   }

   public Set<String> slot(int x, int y) {
      return this.slots.get(y * this.width + x);
   }
}

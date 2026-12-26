package com.tmcrashes.core;

import java.util.List;
import java.util.Set;

public final class RecipeData {
   private final String id;
   private final String station;
   private final boolean shaped;
   private final int width;
   private final int height;
   private final List<Set<String>> slots;
   private final String result;
   private final int count;

   public RecipeData(String id, String station, boolean shaped, int width, int height, List<Set<String>> slots, String result, int count) {
      this.id = id;
      this.station = station;
      this.shaped = shaped;
      this.width = width;
      this.height = height;
      this.slots = slots;
      this.result = result;
      this.count = count;
   }

   public String id() {
      return this.id;
   }

   public String station() {
      return this.station;
   }

   public boolean shaped() {
      return this.shaped;
   }

   public int width() {
      return this.width;
   }

   public int height() {
      return this.height;
   }

   public List<Set<String>> slots() {
      return this.slots;
   }

   public String result() {
      return this.result;
   }

   public int count() {
      return this.count;
   }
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

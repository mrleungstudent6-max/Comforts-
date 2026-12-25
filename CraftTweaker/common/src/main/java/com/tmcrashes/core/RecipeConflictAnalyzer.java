package com.tmcrashes.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class RecipeConflictAnalyzer {
   private RecipeConflictAnalyzer() {
   }

   public static RecipeConflictAnalyzer.Result analyze(Collection<RecipeData> recipes) {
      Map<String, List<RecipeData>> buckets = new HashMap<>();

      for (RecipeData r : recipes) {
         if (r.filled() != 0) {
            buckets.computeIfAbsent(r.station() + "|" + r.filled(), k -> new ArrayList<>()).add(r);
         }
      }

      List<Finding> out = new ArrayList<>();
      int compared = 0;
      int partial = 0;

      for (List<RecipeData> list : buckets.values()) {
         int n = list.size();
         String[] namespaces = new String[n];
         List<List<String>> keys = new ArrayList<>(n);
         List<Set<String>> items = new ArrayList<>(n);
         Map<String, BitSet> byItem = new HashMap<>();
         Map<String, Integer> sameNamespace = new HashMap<>();

         for (int i = 0; i < n; i++) {
            RecipeData rx = list.get(i);
            namespaces[i] = rx.namespace();
            int same = sameNamespace.merge(namespaces[i], 1, Integer::sum) - 1;
            compared += i - same;
            keys.add(keys(nonEmpty(rx)));
            Set<String> all = new HashSet<>();

            for (Set<String> s : rx.slots()) {
               all.addAll(s);
            }

            items.add(all);

            for (String item : all) {
               byItem.computeIfAbsent(item, k -> new BitSet(n)).set(i);
            }
         }

         BitSet candidates = new BitSet(n);

         for (int i = 0; i < n; i++) {
            RecipeData a = list.get(i);
            candidates.clear();

            for (String item : items.get(i)) {
               candidates.or(byItem.get(item));
            }

            for (int j = candidates.nextSetBit(i + 1); j >= 0; j = candidates.nextSetBit(j + 1)) {
               if (!namespaces[i].equals(namespaces[j])) {
                  RecipeData b = list.get(j);
                  RecipeConflictAnalyzer.Overlap o = overlap(a, b);
                  if (o == RecipeConflictAnalyzer.Overlap.NONE) {
                     if (keys.get(i).equals(keys.get(j))) {
                        out.add(
                           finding(
                              Finding.Severity.INFORMATION,
                              "Recipe / Same ingredients, different arrangement",
                              a,
                              b,
                              "Both recipes use the same ingredients but in a different layout, so they never match the same input. Listed only for reference."
                           )
                        );
                     } else {
                        partial++;
                     }
                  } else {
                     boolean sameResult = a.result().equals(b.result()) && a.count() == b.count();
                     if (sameResult || !a.station().endsWith(" (pick output)")) {
                        if (sameResult) {
                           out.add(
                              finding(
                                 Finding.Severity.INFORMATION,
                                 "Recipe / Duplicate recipe",
                                 a,
                                 b,
                                 "Same input gives the same result in both recipes. Harmless, but one of them is redundant."
                              )
                           );
                        } else if (o == RecipeConflictAnalyzer.Overlap.IDENTICAL) {
                           out.add(
                              finding(
                                 Finding.Severity.CONFIRMED,
                                 "Recipe / Exact match, different result",
                                 a,
                                 b,
                                 "Identical input matches both recipes but they give different results. The game only uses one, so the other result cannot be crafted with this input."
                              )
                           );
                        } else {
                           out.add(
                              finding(
                                 Finding.Severity.HIGH_RISK,
                                 "Recipe / Overlapping input, different result",
                                 a,
                                 b,
                                 "Some item combinations (shared items inside tags or alternatives) match both recipes, which give different results. For those combinations only one recipe can be used."
                              )
                           );
                        }
                     }
                  }
               }
            }
         }
      }

      return new RecipeConflictAnalyzer.Result(out, new RecipeConflictAnalyzer.Stats(recipes.size(), compared, partial));
   }

   static RecipeConflictAnalyzer.Overlap overlap(RecipeData a, RecipeData b) {
      boolean freeA = isShapeless(a);
      boolean freeB = isShapeless(b);
      if (!freeA && !freeB) {
         if (a.width() == b.width() && a.height() == b.height()) {
            RecipeConflictAnalyzer.Overlap normal = grid(a, b, false);
            RecipeConflictAnalyzer.Overlap mirror = a.station().equals("crafting") ? grid(a, b, true) : RecipeConflictAnalyzer.Overlap.NONE;
            return max(normal, mirror);
         } else {
            return RecipeConflictAnalyzer.Overlap.NONE;
         }
      } else {
         List<Set<String>> xa = nonEmpty(a);
         List<Set<String>> xb = nonEmpty(b);
         if (xa.size() == xb.size() && matchable(xa, xb)) {
            return keys(xa).equals(keys(xb)) ? RecipeConflictAnalyzer.Overlap.IDENTICAL : RecipeConflictAnalyzer.Overlap.INTERSECT;
         } else {
            return RecipeConflictAnalyzer.Overlap.NONE;
         }
      }
   }

   private static boolean isShapeless(RecipeData r) {
      return r.station().equals("crafting") && !r.shaped();
   }

   private static RecipeConflictAnalyzer.Overlap grid(RecipeData a, RecipeData b, boolean mirror) {
      boolean identical = true;

      for (int y = 0; y < a.height(); y++) {
         for (int x = 0; x < a.width(); x++) {
            Set<String> sa = a.slot(x, y);
            Set<String> sb = b.slot(mirror ? b.width() - 1 - x : x, y);
            if (sa.isEmpty() != sb.isEmpty()) {
               return RecipeConflictAnalyzer.Overlap.NONE;
            }

            if (!sa.isEmpty()) {
               if (!intersects(sa, sb)) {
                  return RecipeConflictAnalyzer.Overlap.NONE;
               }

               if (!sa.equals(sb)) {
                  identical = false;
               }
            }
         }
      }

      return identical ? RecipeConflictAnalyzer.Overlap.IDENTICAL : RecipeConflictAnalyzer.Overlap.INTERSECT;
   }

   private static RecipeConflictAnalyzer.Overlap max(RecipeConflictAnalyzer.Overlap x, RecipeConflictAnalyzer.Overlap y) {
      return x.ordinal() >= y.ordinal() ? x : y;
   }

   static boolean matchable(List<Set<String>> a, List<Set<String>> b) {
      int[] matchB = new int[b.size()];
      Arrays.fill(matchB, -1);

      for (int i = 0; i < a.size(); i++) {
         if (!augment(i, a, b, matchB, new boolean[b.size()])) {
            return false;
         }
      }

      return true;
   }

   private static boolean augment(int i, List<Set<String>> a, List<Set<String>> b, int[] matchB, boolean[] seen) {
      for (int j = 0; j < b.size(); j++) {
         if (!seen[j] && intersects(a.get(i), b.get(j))) {
            seen[j] = true;
            if (matchB[j] < 0 || augment(matchB[j], a, b, matchB, seen)) {
               matchB[j] = i;
               return true;
            }
         }
      }

      return false;
   }

   private static List<Set<String>> nonEmpty(RecipeData r) {
      List<Set<String>> out = new ArrayList<>();

      for (Set<String> s : r.slots()) {
         if (!s.isEmpty()) {
            out.add(s);
         }
      }

      return out;
   }

   private static List<String> keys(List<Set<String>> slots) {
      List<String> k = new ArrayList<>();

      for (Set<String> s : slots) {
         k.add(new TreeSet<>(s).toString());
      }

      k.sort(null);
      return k;
   }

   static boolean intersects(Set<String> a, Set<String> b) {
      Set<String> small = a.size() <= b.size() ? a : b;
      Set<String> big = small == a ? b : a;

      for (String s : small) {
         if (big.contains(s)) {
            return true;
         }
      }

      return false;
   }

   private static Finding finding(Finding.Severity sev, String cat, RecipeData a, RecipeData b, String reason) {
      List<String> mods = new ArrayList<>(new TreeSet<>(Arrays.asList(a.namespace(), b.namespace())));
      List<String> ev = new ArrayList<>();
      ev.add(describe(a));
      ev.add(describe(b));
      if (a.station().equals("crafting") && a.shaped() && b.shaped()) {
         ev.add("Note: shaped crafting recipes also match their left-right mirror; this was included in the comparison.");
      }

      return new Finding(sev, cat, mods, a.id() + "  <->  " + b.id(), reason, ev);
   }

   static String describe(RecipeData r) {
      StringBuilder sb = new StringBuilder();
      sb.append(r.id()).append(" [").append(r.station());
      if (r.station().equals("crafting")) {
         sb.append(r.shaped() ? " shaped " + r.width() + "x" + r.height() : " shapeless");
      }

      sb.append("] -> ").append(r.count()).append("x ").append(r.result()).append(" | inputs: ");
      List<String> parts = new ArrayList<>();

      for (Set<String> s : r.slots()) {
         if (s.isEmpty()) {
            parts.add("_");
         } else if (s.size() <= 3) {
            parts.add(String.join("/", new TreeSet<>(s)));
         } else {
            parts.add(new TreeSet<>(s).first() + "/...(" + s.size() + " options)");
         }
      }

      sb.append(String.join(", ", parts));
      return sb.toString();
   }

   static enum Overlap {
      NONE,
      INTERSECT,
      IDENTICAL;
   }

   public static final class Result {
      private final List<Finding> findings;
      private final RecipeConflictAnalyzer.Stats stats;

      public Result(List<Finding> findings, RecipeConflictAnalyzer.Stats stats) {
         this.findings = findings;
         this.stats = stats;
      }

      public List<Finding> findings() {
         return this.findings;
      }

      public RecipeConflictAnalyzer.Stats stats() {
         return this.stats;
      }
   }

   public static final class Stats {
      private final int recipes;
      private final int pairsCompared;
      private final int partialOverlaps;

      public Stats(int recipes, int pairsCompared, int partialOverlaps) {
         this.recipes = recipes;
         this.pairsCompared = pairsCompared;
         this.partialOverlaps = partialOverlaps;
      }

      public int recipes() {
         return this.recipes;
      }

      public int pairsCompared() {
         return this.pairsCompared;
      }

      public int partialOverlaps() {
         return this.partialOverlaps;
      }
   }
}

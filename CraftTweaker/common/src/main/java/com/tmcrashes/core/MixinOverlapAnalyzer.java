package com.tmcrashes.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public final class MixinOverlapAnalyzer {
   private static final Set<String> VALUE_CHANGERS = Collections.unmodifiableSet(
      new HashSet<>(Arrays.asList("ModifyArg", "ModifyArgs", "ModifyConstant", "ModifyVariable", "ModifyExpressionValue", "ModifyReturnValue"))
   );

   private MixinOverlapAnalyzer() {
   }

   public static List<Finding> analyze(Collection<MixinInjection> all) {
      Map<String, List<MixinInjection>> byTarget = groupByMethod(all);
      List<Finding> out = new ArrayList<>();

      for (Entry<String, List<MixinInjection>> e : byTarget.entrySet()) {
         List<MixinInjection> list = e.getValue();
         Set<String> mods = new TreeSet<>();

         for (MixinInjection m : list) {
            mods.add(m.modId());
         }

         if (mods.size() >= 2) {
            String target = e.getKey();
            boolean reported = false;

            for (MixinInjection ow : list) {
               if (ow.kind().equals("Overwrite")) {
                  List<MixinInjection> others = otherMods(list, ow.modId());
                  if (!others.isEmpty()) {
                     out.add(
                        make(
                           Finding.Severity.HIGH_RISK,
                           "Mixin / Overwrite overlap",
                           target,
                           ow,
                           others,
                           "One mod replaces the whole method (@Overwrite) while another mod also modifies it. Depending on mixin order the other mod's change is lost or fails to apply."
                        )
                     );
                     reported = true;
                  }
               }
            }

            Map<String, List<MixinInjection>> byAt = new TreeMap<>();

            for (MixinInjection m : list) {
               if (!m.kind().equals("Overwrite")) {
                  byAt.computeIfAbsent(m.at(), k -> new ArrayList<>()).add(m);
               }
            }

            for (Entry<String, List<MixinInjection>> a : byAt.entrySet()) {
               List<MixinInjection> same = a.getValue();
               if (countMods(same) >= 2) {
                  List<MixinInjection> redirects = same.stream().filter(mx -> mx.kind().equals("Redirect")).collect(Collectors.toList());
                  if (countMods(redirects) >= 2) {
                     out.add(
                        make(
                           Finding.Severity.HIGH_RISK,
                           "Mixin / Redirect conflict",
                           target,
                           redirects.get(0),
                           otherMods(redirects, redirects.get(0).modId()),
                           "Two mods @Redirect the same call. Only one redirect can apply to a call site; the other normally fails with a mixin apply error or is skipped."
                        )
                     );
                     reported = true;
                  } else {
                     MixinInjection risky = null;
                     String why = null;
                     Iterator var16 = same.iterator();

                     while (true) {
                        if (var16.hasNext()) {
                           MixinInjection mx = (MixinInjection)var16.next();
                           if (!mx.cancellable()) {
                              if (VALUE_CHANGERS.contains(mx.kind()) || mx.kind().equals("Redirect")) {
                                 risky = mx;
                                 why = "Mods change the same value or call at the same point. The final value depends on mixin order, so one mod's change may override the other.";
                              }
                              continue;
                           }

                           risky = mx;
                           why = "Mods inject at the same point and at least one can cancel the method. If it cancels, the other mod's code at that point never runs.";
                        }

                        if (risky != null) {
                           out.add(make(Finding.Severity.POTENTIAL, "Mixin / Same injection point", target, risky, otherMods(same, risky.modId()), why));
                           reported = true;
                        }
                        break;
                     }
                  }
               }
            }

            if (!reported) {
               out.add(
                  new Finding(
                     Finding.Severity.INFORMATION,
                     "Mixin / Same target method",
                     new ArrayList<>(mods),
                     target,
                     "Several mods modify this method at different points. This usually works, but it is a place to look if these mods misbehave together.",
                     list.stream().map(MixinInjection::describe).collect(Collectors.toList())
                  )
               );
            }
         }
      }

      return out;
   }

   private static Map<String, List<MixinInjection>> groupByMethod(Collection<MixinInjection> all) {
      Map<String, List<MixinInjection>> byName = new TreeMap<>();

      for (MixinInjection m : all) {
         byName.computeIfAbsent(m.targetKey(), k -> new ArrayList<>()).add(m);
      }

      Map<String, List<MixinInjection>> out = new TreeMap<>();

      for (Entry<String, List<MixinInjection>> e : byName.entrySet()) {
         Set<String> descs = new TreeSet<>();

         for (MixinInjection m : e.getValue()) {
            if (!m.targetDesc().isEmpty()) {
               descs.add(m.targetDesc());
            }
         }

         if (descs.size() < 2) {
            out.put(e.getKey(), e.getValue());
         } else {
            for (String desc : descs) {
               out.put(
                  e.getKey() + desc, e.getValue().stream().filter(mx -> mx.targetDesc().isEmpty() || mx.targetDesc().equals(desc)).collect(Collectors.toList())
               );
            }
         }
      }

      return out;
   }

   private static int countMods(List<MixinInjection> list) {
      Set<String> s = new TreeSet<>();

      for (MixinInjection m : list) {
         s.add(m.modId());
      }

      return s.size();
   }

   private static List<MixinInjection> otherMods(List<MixinInjection> list, String mod) {
      return list.stream().filter(m -> !m.modId().equals(mod)).collect(Collectors.toList());
   }

   private static Finding make(Finding.Severity sev, String cat, String target, MixinInjection main, List<MixinInjection> others, String reason) {
      Set<String> mods = new TreeSet<>();
      mods.add(main.modId());
      List<String> ev = new ArrayList<>();
      ev.add(main.describe());

      for (MixinInjection o : others) {
         mods.add(o.modId());
         ev.add(o.describe());
      }

      return new Finding(sev, cat, new ArrayList<>(mods), target, reason, ev);
   }
}

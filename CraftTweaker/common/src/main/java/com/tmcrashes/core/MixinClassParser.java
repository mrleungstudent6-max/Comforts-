package com.tmcrashes.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public final class MixinClassParser {
   private static final String MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;";
   private static final String OVERWRITE = "Lorg/spongepowered/asm/mixin/Overwrite;";
   private static final Map<String, String> INJECTORS;

   private MixinClassParser() {
   }

   public static List<MixinInjection> parse(byte[] bytes, String modId) {
      return parse(bytes, modId, MixinRefmap.EMPTY);
   }

   public static List<MixinInjection> parse(byte[] bytes, String modId, MixinRefmap refmap) {
      ClassNode cn = new ClassNode();
      new ClassReader(bytes).accept(cn, 5);
      String mixinClass = cn.name.replace('/', '.');
      List<String> targets = new ArrayList<>();

      for (AnnotationNode an : annotations(cn.invisibleAnnotations, cn.visibleAnnotations)) {
         if (an.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")) {
            for (Object v : values(an, "value")) {
               if (v instanceof Type) {
                  targets.add(((Type)v).getClassName());
               }
            }

            for (Object vx : values(an, "targets")) {
               if (vx instanceof String) {
                  targets.add(className(refmap.resolve(cn.name, (String)vx)));
               }
            }
         }
      }

      List<MixinInjection> out = new ArrayList<>();
      if (targets.isEmpty()) {
         return out;
      } else if (cn.methods == null) {
         return out;
      } else {
         for (MethodNode mn : cn.methods) {
            for (AnnotationNode anx : annotations(mn.invisibleAnnotations, mn.visibleAnnotations)) {
               if (anx.desc.equals("Lorg/spongepowered/asm/mixin/Overwrite;")) {
                  for (String t : targets) {
                     out.add(new MixinInjection(modId, mixinClass, mn.name, "Overwrite", t, mn.name, mn.desc, "-", false));
                  }
               } else {
                  String kind = INJECTORS.get(anx.desc);
                  if (kind != null) {
                     boolean cancellable = Boolean.TRUE.equals(single(anx, "cancellable"));
                     String at = describeAt(anx, cn.name, refmap);

                     for (Object m : values(anx, "method")) {
                        if (m instanceof String) {
                           String sel = refmap.resolve(cn.name, (String)m);
                           String name = methodName(sel);

                           for (String t : ownerOrTargets(sel, targets)) {
                              out.add(new MixinInjection(modId, mixinClass, mn.name, kind, t, name, methodDesc(sel), at, cancellable));
                           }
                        }
                     }
                  }
               }
            }
         }

         return out;
      }
   }

   static String methodName(String selector) {
      String s = selector;
      int semi = selector.indexOf(59);
      if (selector.startsWith("L") && semi > 0) {
         s = selector.substring(semi + 1);
      }

      int p = s.indexOf(40);
      if (p >= 0) {
         s = s.substring(0, p);
      }

      int colon = s.indexOf(58);
      if (colon >= 0) {
         s = s.substring(0, colon);
      }

      while (s.endsWith("*") || s.endsWith("+")) {
         s = s.substring(0, s.length() - 1);
      }

      return s.isEmpty() ? selector : s;
   }

   static String methodDesc(String selector) {
      int p = selector.indexOf(40);
      return p < 0 ? "" : selector.substring(p);
   }

   private static String className(String s) {
      if (s.startsWith("L") && s.endsWith(";")) {
         s = s.substring(1, s.length() - 1);
      }

      return s.replace('/', '.');
   }

   private static List<String> ownerOrTargets(String selector, List<String> targets) {
      int semi = selector.indexOf(59);
      if (selector.startsWith("L") && semi > 0) {
         String owner = selector.substring(1, semi).replace('/', '.');
         if (targets.contains(owner)) {
            return Collections.singletonList(owner);
         }
      }

      return targets;
   }

   private static String describeAt(AnnotationNode an, String mixinClass, MixinRefmap refmap) {
      List<String> parts = new ArrayList<>();

      for (Object v : values(an, "at")) {
         if (v instanceof AnnotationNode) {
            parts.add(oneAt((AnnotationNode)v, mixinClass, refmap));
         }
      }

      if (!parts.isEmpty()) {
         return String.join(" | ", parts);
      } else if (an.desc.contains("ModifyConstant")) {
         return "CONSTANT";
      } else if (an.desc.contains("ModifyReturnValue")) {
         return "RETURN";
      } else {
         return an.desc.contains("WrapMethod") ? "WHOLE_METHOD" : "?";
      }
   }

   private static String oneAt(AnnotationNode at, String mixinClass, MixinRefmap refmap) {
      Object value = single(at, "value");
      Object target = single(at, "target");
      Object ordinal = single(at, "ordinal");
      StringBuilder sb = new StringBuilder(value == null ? "?" : value.toString());
      if (target != null) {
         sb.append(' ').append(refmap.resolve(mixinClass, target.toString()));
      }

      if (ordinal != null && !Integer.valueOf(-1).equals(ordinal)) {
         sb.append(" #").append(ordinal);
      }

      return sb.toString();
   }

   private static List<AnnotationNode> annotations(List<AnnotationNode> a, List<AnnotationNode> b) {
      List<AnnotationNode> out = new ArrayList<>();
      if (a != null) {
         out.addAll(a);
      }

      if (b != null) {
         out.addAll(b);
      }

      return out;
   }

   private static Object single(AnnotationNode an, String key) {
      if (an.values == null) {
         return null;
      } else {
         for (int i = 0; i + 1 < an.values.size(); i += 2) {
            if (key.equals(an.values.get(i))) {
               return an.values.get(i + 1);
            }
         }

         return null;
      }
   }

   private static List<Object> values(AnnotationNode an, String key) {
      Object v = single(an, key);
      if (v == null) {
         return Collections.emptyList();
      } else {
         return (List<Object>)(v instanceof List ? new ArrayList<>((List)v) : Collections.singletonList(v));
      }
   }

   static {
      Map<String, String> m = new HashMap<>();
      m.put("Lorg/spongepowered/asm/mixin/injection/Inject;", "Inject");
      m.put("Lorg/spongepowered/asm/mixin/injection/Redirect;", "Redirect");
      m.put("Lorg/spongepowered/asm/mixin/injection/ModifyArg;", "ModifyArg");
      m.put("Lorg/spongepowered/asm/mixin/injection/ModifyArgs;", "ModifyArgs");
      m.put("Lorg/spongepowered/asm/mixin/injection/ModifyVariable;", "ModifyVariable");
      m.put("Lorg/spongepowered/asm/mixin/injection/ModifyConstant;", "ModifyConstant");
      m.put("Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;", "ModifyExpressionValue");
      m.put("Lcom/llamalad7/mixinextras/injector/ModifyReturnValue;", "ModifyReturnValue");
      m.put("Lcom/llamalad7/mixinextras/injector/WrapWithCondition;", "WrapWithCondition");
      m.put("Lcom/llamalad7/mixinextras/injector/v2/WrapWithCondition;", "WrapWithCondition");
      m.put("Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;", "WrapOperation");
      m.put("Lcom/llamalad7/mixinextras/injector/wrapmethod/WrapMethod;", "WrapMethod");
      INJECTORS = Collections.unmodifiableMap(m);
   }
}

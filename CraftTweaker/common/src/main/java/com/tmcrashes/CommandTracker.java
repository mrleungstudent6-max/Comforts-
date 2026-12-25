package com.tmcrashes;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.lang.StackWalker.Option;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

public final class CommandTracker {
   private static final Map<CommandDispatcher<?>, CommandTracker.State> STATES = Collections.synchronizedMap(new WeakHashMap<>());
   private static final StackWalker WALKER = StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE);
   private static ModIndex index;

   private CommandTracker() {
   }

   private static synchronized ModIndex index() {
      if (index == null) {
         index = new ModIndex();
      }

      return index;
   }

   public static void onRegister(CommandDispatcher<?> dispatcher, LiteralArgumentBuilder<?> builder) {
      try {
         String owner = callerMod();
         CommandTracker.State st = STATES.computeIfAbsent(dispatcher, d -> new CommandTracker.State());
         CommandNode<?> existing = dispatcher.getRoot().getChild(builder.getLiteral());
         String root = "/" + builder.getLiteral();
         record(st, existing, root, builder.getCommand() != null, owner);

         for (CommandNode<?> c : builder.getArguments()) {
            walk(st, existing == null ? null : existing.getChild(c.getName()), c, root, owner, 0);
         }
      } catch (Throwable var8) {
         TmCrashes.LOG.debug("[TmCrashes] command tracking failed", var8);
      }
   }

   private static void walk(CommandTracker.State st, CommandNode<?> existing, CommandNode<?> node, String parent, String owner, int depth) {
      if (depth <= 32) {
         String path = parent + " " + part(node);
         record(st, existing, path, node.getCommand() != null, owner);

         for (CommandNode<?> c : node.getChildren()) {
            walk(st, existing == null ? null : existing.getChild(c.getName()), c, path, owner, depth + 1);
         }
      }
   }

   private static void record(CommandTracker.State st, CommandNode<?> existing, String path, boolean executes, String owner) {
      if (executes) {
         String before = st.owners.get(path);
         if (existing != null && existing.getCommand() != null && before != null && !before.equals(owner)) {
            st.overrides.add(new CommandTracker.Override(path, before, owner));
         }

         st.owners.put(path, owner);
      }
   }

   static String part(CommandNode<?> n) {
      return n instanceof ArgumentCommandNode ? "<" + n.getName() + ">" : n.getName();
   }

   public static Map<String, String> owners(CommandDispatcher<?> d) {
      CommandTracker.State st = STATES.get(d);
      return st == null ? Map.of() : Map.copyOf(st.owners);
   }

   public static List<CommandTracker.Override> overrides(CommandDispatcher<?> d) {
      CommandTracker.State st = STATES.get(d);
      return st == null ? List.of() : List.copyOf(st.overrides);
   }

   private static String callerMod() {
      ModIndex idx = index();
      return WALKER.walk(frames -> frames.filter(f -> !skip(f.getClassName())).map(f -> {
         Class<?> cls = f.getDeclaringClass();
         String merged = mixinOf(cls, f.getMethodName(), f.getMethodType().parameterArray());
         return merged != null ? idx.ownerOf(merged) : idx.ownerOf(cls);
      }).findFirst().orElse("unknown"));
   }

   private static boolean skip(String cls) {
      return cls.startsWith("com.mojang.brigadier.")
         || cls.startsWith("com.tmcrashes.")
         || cls.startsWith("net.fabricmc.fabric.")
         || cls.startsWith("net.neoforged.bus.")
         || cls.startsWith("net.neoforged.fml.")
         || cls.startsWith("net.neoforged.neoforge.event.")
         || cls.startsWith("net.minecraftforge.eventbus.")
         || cls.startsWith("net.minecraftforge.fml.")
         || cls.startsWith("net.minecraftforge.event.")
         || cls.startsWith("java.")
         || cls.startsWith("jdk.");
   }

   private static String mixinOf(Class<?> cls, String name, Class<?>[] params) {
      try {
         Method m = cls.getDeclaredMethod(name, params);
         MixinMerged mm = m.getAnnotation(MixinMerged.class);
         return mm == null ? null : mm.mixin();
      } catch (Throwable var5) {
         return null;
      }
   }

   public record Override(String path, String before, String after) {
   }

   private static final class State {
      final Map<String, String> owners = new LinkedHashMap<>();
      final List<CommandTracker.Override> overrides = new ArrayList<>();
   }
}

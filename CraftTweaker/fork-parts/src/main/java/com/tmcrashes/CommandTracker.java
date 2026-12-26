package com.tmcrashes;

import java.util.HashMap;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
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
   private static final Callers CALLERS = new Callers();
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
      return st == null ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<>(st.owners));
   }

   public static List<CommandTracker.Override> overrides(CommandDispatcher<?> d) {
      CommandTracker.State st = STATES.get(d);
      return st == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(st.overrides));
   }

   private static String callerMod() {
      Map<String, Class<?>> classes = new HashMap<>();
      for (Class<?> cls : CALLERS.classes()) {
         classes.putIfAbsent(cls.getName(), cls);
      }

      for (StackTraceElement frame : new Throwable().getStackTrace()) {
         if (!skip(frame.getClassName())) {
            Class<?> cls = classes.get(frame.getClassName());
            if (cls == null) {
               return index().ownerOf(frame.getClassName());
            }

            String merged = mixinOf(cls, frame.getMethodName());
            return merged != null ? index().ownerOf(merged) : index().ownerOf(cls);
         }
      }

      return "unknown";
   }

   /** Java 8 has no StackWalker. */
   private static final class Callers extends SecurityManager {
      Class<?>[] classes() {
         return this.getClassContext();
      }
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
         || cls.startsWith("sun.")
         || cls.startsWith("jdk.");
   }

   // The stack does not tell the parameters. Methods that mixins add have names of their own
   private static String mixinOf(Class<?> cls, String name) {
      try {
         for (Method m : cls.getDeclaredMethods()) {
            MixinMerged mm = m.getName().equals(name) ? m.getAnnotation(MixinMerged.class) : null;
            if (mm != null) {
               return mm.mixin();
            }
         }
      } catch (Throwable e) {
         TmCrashes.LOG.debug("[TmCrashes] cannot read the methods of {}", cls, e);
      }

      return null;
   }

   public static final class Override {
      private final String path;
      private final String before;
      private final String after;

      public Override(String path, String before, String after) {
         this.path = path;
         this.before = before;
         this.after = after;
      }

      public String path() {
         return this.path;
      }

      public String before() {
         return this.before;
      }

      public String after() {
         return this.after;
      }
   }

   private static final class State {
      final Map<String, String> owners = new LinkedHashMap<>();
      final List<CommandTracker.Override> overrides = new ArrayList<>();
   }
}

package com.tmcrashes;

import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.core.CommandOverlapAnalyzer;
import com.tmcrashes.core.Finding;
import com.tmcrashes.core.MixinOverlapAnalyzer;
import com.tmcrashes.core.RecipeConflictAnalyzer;
import com.tmcrashes.core.ReportWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.tmcrashes.platform.TmPlatform;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

public final class TmCrashes {
   public static final Logger LOG = LogManager.getLogger("TmCrashes");
   public static volatile TmCrashes.Summary last;
   private static MixinScanner.Result mixins;

   private TmCrashes() {
   }

   /** Called once by the mod while it is loading. */
   public static void init() {
      try {
         TmCrashes.Summary s = scan(null);
         LOG.info("[TmCrashes] Startup scan: {} -> {}", s.line(), s.file());
      } catch (Throwable var2) {
         LOG.error("[TmCrashes] Startup scan failed", var2);
      }
   }

   public static synchronized TmCrashes.Summary scan(MinecraftServer server) throws Exception {
      long t0 = System.currentTimeMillis();
      ModIndex index = new ModIndex();
      List<String> notes = new ArrayList<>();
      List<Finding> findings = new ArrayList<>();
      if (mixins == null) {
         mixins = MixinScanner.scan(index);
      }

      MixinScanner.Result mx = mixins;
      findings.addAll(MixinOverlapAnalyzer.analyze(mx.injections()));
      notes.add("Mixins: " + mx.configs() + " configs, " + mx.classes() + " mixin classes, " + mx.injections().size() + " injections read from bytecode.");

      for (String e : mx.errors()) {
         notes.add("Mixin read problem: " + e);
      }

      if (server != null) {
         CommandDispatcher<CommandSourceStack> dispatcher = ((CommandsAccess)server.getCommands()).tmcrashes$dispatcher();
         List<CommandOverlapAnalyzer.CommandEntry> cmds = GameScanners.commands(dispatcher, index);
         findings.addAll(CommandOverlapAnalyzer.analyze(cmds));
         List<String[]> ovr = CommandTracker.overrides(dispatcher).stream().map(o -> new String[]{o.path(), o.before(), o.after()}).toList();
         findings.addAll(CommandOverlapAnalyzer.overrides(ovr));
         notes.add(
            "Commands: "
               + cmds.size()
               + " executable command paths checked; owners recorded at registration ("
               + CommandTracker.owners(dispatcher).size()
               + " paths), including commands registered from inside mixins."
         );
         GameScanners.RecipeScan rs = GameScanners.recipes(server);
         RecipeConflictAnalyzer.Result rr = RecipeConflictAnalyzer.analyze(rs.recipes());
         findings.addAll(rr.findings());
         notes.add(
            "Recipes: "
               + rs.recipes().size()
               + " recipes compared ("
               + rs.skipped()
               + " special/unsupported skipped), "
               + rr.stats().pairsCompared()
               + " cross-mod pairs, "
               + rr.stats().partialOverlaps()
               + " pairs only share some ingredients (normal, not listed)."
         );
         notes.add("Recipes: duplicate recipe IDs cannot be seen after loading (the later file replaces the earlier one).");
      } else {
         notes.add("Commands and recipes are checked after a world is loaded, or with /tmcrashes scan.");
      }

      String header = "Generated "
         + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
         + " | Minecraft "
         + SharedConstants.getCurrentVersion().getName()
         + " "
         + TmPlatform.INSTANCE.loaderName()
         + " | "
         + (server == null ? "startup scan (mods + mixins)" : "full scan")
         + " | "
         + (System.currentTimeMillis() - t0)
         + " ms";
      String text = ReportWriter.write(header, index.infos(), notes, findings);
      Path dir = TmPlatform.INSTANCE.gameDir().resolve("tmcrashes");
      Files.createDirectories(dir);
      Path file = dir.resolve("report.txt");
      Files.writeString(file, text, StandardCharsets.UTF_8);
      Map<Finding.Severity, List<Finding>> by = ReportWriter.group(findings);
      String line = by.get(Finding.Severity.CONFIRMED).size()
         + " confirmed, "
         + by.get(Finding.Severity.HIGH_RISK).size()
         + " high risk, "
         + by.get(Finding.Severity.POTENTIAL).size()
         + " potential, "
         + by.get(Finding.Severity.INFORMATION).size()
         + " info";
      TmCrashes.Summary s = new TmCrashes.Summary(by, file, line, header, List.copyOf(notes), server != null);
      last = s;
      return s;
   }

   public static void onServerLoaded(MinecraftServer server) {
      if (!"false".equals(System.getProperty("tmcrashes.autoscan"))) {
         try {
            TmCrashes.Summary s = scan(server);
            LOG.info("[TmCrashes] Full scan: {} -> {}", s.line(), s.file());
         } catch (Throwable var2) {
            LOG.error("[TmCrashes] Full scan failed", var2);
         }

         if ("true".equals(System.getProperty("tmcrashes.exitAfterScan"))) {
            LOG.info("[TmCrashes] exitAfterScan set, stopping server");
            server.halt(false);
         }
      }
   }

   public record Summary(Map<Finding.Severity, List<Finding>> bySeverity, Path file, String line, String header, List<String> notes, boolean full) {
   }
}

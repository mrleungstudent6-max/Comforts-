package com.tmcrashes;

import net.minecraft.util.text.StringTextComponent;
import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.core.Finding;
import com.tmcrashes.platform.TmPlatform;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.util.text.ITextComponent;

public final class ScanCommand {
   private ScanCommand() {
   }

   public static void register(CommandDispatcher<CommandSource> d) {
      d.register(
         Commands.literal("tmcrashes")
               .requires(
                  source -> source.hasPermission(
                     TmPlatform.INSTANCE.isDedicatedServer()
                        ? 2
                        : 0
                  )
               )
            .then(
               Commands.literal("scan")
                  .executes(
                     c -> {
                        CommandSource src = c.getSource();

                        try {
                           TmCrashes.Summary s = TmCrashes.scan(src.getServer());
                           src.sendSuccess(new StringTextComponent("[TmCrashes] " + s.line()), false);
                           int shown = 0;

                           for (Finding.Severity sev : new Finding.Severity[]{
                              Finding.Severity.CONFIRMED, Finding.Severity.HIGH_RISK, Finding.Severity.POTENTIAL
                           }) {
                              for (Finding f : s.bySeverity().get(sev)) {
                                 if (shown++ >= 8) {
                                    break;
                                 }

                                 TextFormatting color = sev == Finding.Severity.CONFIRMED
                                    ? TextFormatting.RED
                                    : (sev == Finding.Severity.HIGH_RISK ? TextFormatting.GOLD : TextFormatting.YELLOW);
                                 ITextComponent line = new StringTextComponent(sev.name() + " ")
                                    .withStyle(color)
                                    .append(
                                       new StringTextComponent(f.category() + ": " + f.subject() + " (" + String.join(", ", f.mods()) + ")")
                                          .withStyle(TextFormatting.GRAY)
                                    );
                                 src.sendSuccess(line, false);
                              }
                           }

                           src.sendSuccess(new StringTextComponent("Full report: " + s.file() + "  (or press Esc and click TmCrashes)"), false);
                           return 1;
                        } catch (Exception var13) {
                           src.sendFailure(new StringTextComponent("[TmCrashes] Scan failed: " + var13));
                           TmCrashes.LOG.error("[TmCrashes] Scan failed", var13);
                           return 0;
                        }
                     }
                  )
            )
      );
   }
}

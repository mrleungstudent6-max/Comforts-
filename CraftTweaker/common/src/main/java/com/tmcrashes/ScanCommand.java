package com.tmcrashes;

import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.core.Finding;
import com.tmcrashes.platform.TmPlatform;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class ScanCommand {
   private ScanCommand() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> d) {
      d.register(
         Commands.literal("tmcrashes")
               .requires(
                  Commands.hasPermission(
                     TmPlatform.INSTANCE.isDedicatedServer()
                        ? CommandPermissionLevels.LEVEL_GAMEMASTERS
                        : CommandPermissionLevels.LEVEL_ALL
                  )
               )
            .then(
               Commands.literal("scan")
                  .executes(
                     c -> {
                        CommandSourceStack src = c.getSource();

                        try {
                           TmCrashes.Summary s = TmCrashes.scan(src.getServer());
                           src.sendSuccess(() -> Component.literal("[TmCrashes] " + s.line()), false);
                           int shown = 0;

                           for (Finding.Severity sev : new Finding.Severity[]{
                              Finding.Severity.CONFIRMED, Finding.Severity.HIGH_RISK, Finding.Severity.POTENTIAL
                           }) {
                              for (Finding f : s.bySeverity().get(sev)) {
                                 if (shown++ >= 8) {
                                    break;
                                 }

                                 ChatFormatting color = sev == Finding.Severity.CONFIRMED
                                    ? ChatFormatting.RED
                                    : (sev == Finding.Severity.HIGH_RISK ? ChatFormatting.GOLD : ChatFormatting.YELLOW);
                                 Component line = Component.literal(sev.name() + " ")
                                    .withStyle(color)
                                    .append(
                                       Component.literal(f.category() + ": " + f.subject() + " (" + String.join(", ", f.mods()) + ")")
                                          .withStyle(ChatFormatting.GRAY)
                                    );
                                 src.sendSuccess(() -> line, false);
                              }
                           }

                           src.sendSuccess(() -> Component.literal("Full report: " + s.file() + "  (or press Esc and click TmCrashes)"), false);
                           return 1;
                        } catch (Exception var13) {
                           src.sendFailure(Component.literal("[TmCrashes] Scan failed: " + var13));
                           TmCrashes.LOG.error("[TmCrashes] Scan failed", var13);
                           return 0;
                        }
                     }
                  )
            )
      );
   }
}

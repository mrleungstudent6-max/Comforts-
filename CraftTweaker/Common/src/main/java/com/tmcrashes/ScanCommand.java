package com.tmcrashes;

import net.minecraft.network.chat.TextComponent;
import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.core.Finding;
import com.tmcrashes.platform.TmPlatform;
import net.minecraft.ChatFormatting;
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
                  source -> source.hasPermission(
                     TmPlatform.INSTANCE.isDedicatedServer()
                        ? Commands.LEVEL_GAMEMASTERS
                        : Commands.LEVEL_ALL
                  )
               )
            .then(
               Commands.literal("scan")
                  .executes(
                     c -> {
                        CommandSourceStack src = c.getSource();

                        try {
                           TmCrashes.Summary s = TmCrashes.scan(src.getServer());
                           src.sendSuccess(new TextComponent("[TmCrashes] " + s.line()), false);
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
                                 Component line = new TextComponent(sev.name() + " ")
                                    .withStyle(color)
                                    .append(
                                       new TextComponent(f.category() + ": " + f.subject() + " (" + String.join(", ", f.mods()) + ")")
                                          .withStyle(ChatFormatting.GRAY)
                                    );
                                 src.sendSuccess(line, false);
                              }
                           }

                           src.sendSuccess(new TextComponent("Full report: " + s.file() + "  (or press Esc and click TmCrashes)"), false);
                           return 1;
                        } catch (Exception var13) {
                           src.sendFailure(new TextComponent("[TmCrashes] Scan failed: " + var13));
                           TmCrashes.LOG.error("[TmCrashes] Scan failed", var13);
                           return 0;
                        }
                     }
                  )
            )
      );
   }
}

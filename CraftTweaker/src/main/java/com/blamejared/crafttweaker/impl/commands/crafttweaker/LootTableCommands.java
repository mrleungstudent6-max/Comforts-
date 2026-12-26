package com.blamejared.crafttweaker.impl.commands.crafttweaker;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.impl.commands.CommandUtilities;
import com.blamejared.crafttweaker.impl.loot.tweak.LoadedLootTables;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import org.apache.logging.log4j.util.TriConsumer;

/**
 * Shows the names that scripts use to change a loot table.
 */
public final class LootTableCommands {
    
    private LootTableCommands() {}
    
    public static void registerLootTableCommands(final TriConsumer<LiteralArgumentBuilder<CommandSource>, String, String> registerCustomCommand) {
        
        registerCustomCommand.accept(
                Commands.literal("loot_table").requires(source -> source.hasPermissionLevel(2))
                        .then(Commands.argument("table", ResourceLocationArgument.resourceLocation())
                                .suggests((context, suggestions) -> ISuggestionProvider.suggestIterable(LoadedLootTables.ids(), suggestions))
                                .executes(LootTableCommands::show)),
                "loot_table",
                "Shows the pools and entries of a loot table, for LootTweaker scripts"
        );
    }
    
    private static int show(final CommandContext<CommandSource> context) {
        
        final CommandSource source = context.getSource();
        final ResourceLocation id = ResourceLocationArgument.getResourceLocation(context, "table");
        try {
            final LootTableEditor editor = LootTableEditor.of(LootTableEditor.get(id));
            line(source, id.toString(), TextFormatting.GREEN, id.toString());
            for(final String pool : editor.poolNames()) {
                line(source, "- " + pool, TextFormatting.AQUA, pool);
                for(final String entry : editor.describeEntries(pool)) {
                    line(source, "    " + entry, TextFormatting.WHITE, entry.trim().replaceFirst(" \\(weight .*", ""));
                }
            }
            return Command.SINGLE_SUCCESS;
        } catch(final IllegalArgumentException | IllegalStateException e) {
            source.sendErrorMessage(new StringTextComponent(e.getMessage()));
            return 0;
        }
    }
    
    private static void line(final CommandSource source, final String line, final TextFormatting color, final String name) {
        
        final StringTextComponent text = new StringTextComponent(line);
        text.mergeStyle(color);
        CraftTweakerAPI.logDump("%s", line);
        source.sendFeedback(CommandUtilities.copy(text, name), false);
    }
    
}

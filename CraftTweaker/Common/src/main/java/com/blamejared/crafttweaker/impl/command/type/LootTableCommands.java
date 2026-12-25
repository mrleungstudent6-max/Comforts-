package com.blamejared.crafttweaker.impl.command.type;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.command.boilerplate.CommandImpl;
import com.blamejared.crafttweaker.impl.command.CTCommands;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.chat.TextComponent;
import com.blamejared.crafttweaker.api.command.CommandUtilities;
import com.blamejared.crafttweaker.impl.loot.tweak.LoadedLootTables;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Shows the names that scripts use to change a loot table.
 */
public final class LootTableCommands {
    
    private LootTableCommands() {}
    
    public static void registerCommands() {
        
        CTCommands.registerCommand(new CommandImpl(
                "loot_table",
                new TranslatableComponent("crafttweaker.command.description.loot_table"),
                builder -> builder.requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("table", ResourceLocationArgument.id())
                                .suggests((context, suggestions) -> SharedSuggestionProvider.suggestResource(LoadedLootTables.ids(), suggestions))
                                .executes(LootTableCommands::show))
        ));
    }
    
    private static int show(final CommandContext<CommandSourceStack> context) {
        
        final CommandSourceStack source = context.getSource();
        final ResourceLocation id = ResourceLocationArgument.getId(context, "table");
        try {
            final LootTableEditor editor = LootTableEditor.of(LootTableEditor.get(id));
            line(source, new TextComponent(id.toString()).withStyle(ChatFormatting.GREEN), id.toString());
            for(final String pool : editor.poolNames()) {
                line(source, new TextComponent("- " + pool).withStyle(ChatFormatting.AQUA), pool);
                for(final String entry : editor.describeEntries(pool)) {
                    line(source, new TextComponent("    " + entry), entry.strip().replaceFirst(" \\(weight .*", ""));
                }
            }
            return Command.SINGLE_SUCCESS;
        } catch(final IllegalArgumentException | IllegalStateException e) {
            source.sendFailure(new TextComponent(e.getMessage()));
            return 0;
        }
    }
    
    private static void line(final CommandSourceStack source, final net.minecraft.network.chat.MutableComponent text, final String name) {
        
        CraftTweakerAPI.LOGGER.info(text.getString());
        source.sendSuccess(CommandUtilities.copy(text, name), false);
    }
    
}

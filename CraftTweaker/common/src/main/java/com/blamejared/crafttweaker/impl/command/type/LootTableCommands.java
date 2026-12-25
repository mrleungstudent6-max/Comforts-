package com.blamejared.crafttweaker.impl.command.type;

import com.blamejared.crafttweaker.api.command.CommandUtilities;
import com.blamejared.crafttweaker.api.plugin.ICommandRegistrationHandler;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;

/**
 * Shows the names that scripts use to change a loot table.
 */
public final class LootTableCommands {
    
    private LootTableCommands() {}
    
    public static void registerCommands(final ICommandRegistrationHandler handler) {
        
        handler.registerRootCommand(
                "loot_table",
                Component.translatable("crafttweaker.command.description.loot_table"),
                builder -> builder.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("table", ResourceLocationArgument.id())
                                .suggests((context, suggestions) -> SharedSuggestionProvider.suggestResource(context.getSource().getServer().reloadableRegistries()
                                        .lookup()
                                        .lookupOrThrow(Registries.LOOT_TABLE)
                                        .listElementIds()
                                        .map(ResourceKey::location), suggestions))
                                .executes(LootTableCommands::show))
        );
    }
    
    private static int show(final CommandContext<CommandSourceStack> context) {
        
        final CommandSourceStack source = context.getSource();
        final ResourceLocation id = ResourceLocationArgument.getId(context, "table");
        try {
            final LootTableEditor editor = LootTableEditor.of(LootTableEditor.get(id));
            line(source, Component.literal(id.toString()).withStyle(ChatFormatting.GREEN), id.toString());
            for(final String pool : editor.poolNames()) {
                line(source, Component.literal("- " + pool).withStyle(ChatFormatting.AQUA), pool);
                for(final String entry : editor.describeEntries(pool)) {
                    line(source, Component.literal("    " + entry), entry.strip().replaceFirst(" \\(weight .*", ""));
                }
            }
            return Command.SINGLE_SUCCESS;
        } catch(final IllegalArgumentException | IllegalStateException e) {
            source.sendFailure(Component.literal(e.getMessage()));
            return 0;
        }
    }
    
    private static void line(final CommandSourceStack source, final net.minecraft.network.chat.MutableComponent text, final String name) {
        
        CommandUtilities.COMMAND_LOGGER.info(text.getString());
        source.sendSuccess(() -> CommandUtilities.copy(text, name), false);
    }
    
}

package com.blamejared.crafttweaker.impl.command.type;

import net.minecraft.commands.CommandPermissionLevels;
import com.blamejared.crafttweaker.api.command.CommandUtilities;
import com.blamejared.crafttweaker.api.command.argument.IItemStackArgument;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.plugin.ICommandRegistrationHandler;
import com.blamejared.crafttweaker.natives.entity.type.player.ExpandPlayer;
import com.blamejared.crafttweaker.platform.services.IEventHelper;
import com.mojang.brigadier.Command;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.stream.Stream;

public final class MiscCommands {
    
    private static final String DOCS = "https://docs.blamejared.com";
    private static final String ISSUES = "https://github.com/mrleungstudent6-max/Comforts-/issues";
    private static final String PATREON = "https://patreon.com/jaredlll08";
    
    // The short version of NOTICE.md
    private static final List<String> CREDITS = List.of(
            "Modpack Change & Resolve 5-in-1, an unofficial fork that is not supported by the CraftTweaker team",
            "CraftTweaker - Copyright (c) 2024 CraftTweaker - MIT",
            "ZenCode - Copyright (c) 2022 ZenCode language team - MIT",
            "ZenCode StdLibs - Copyright (c) 2018 Stan Hebben - MIT",
            "LootTweaker (design) - Copyright (c) 2019 Daomephsta - MIT",
            "Custom Main Menu - Copyright 2019 lumien - MIT",
            "BMC Pale Garden Patcher (tables) - Copyright (c) MuonR - MIT",
            "TmCrashes (Too Many Crashes) - Copyright (c) 2026 mrleungstudent6-max - All Rights Reserved, allowed in modpacks",
            "The full texts are in NOTICE.md and the licenses folder of the mod file"
    );
    
    private MiscCommands() {}
    
    public static void registerCommands(final ICommandRegistrationHandler handler) {
        
        handler.registerRootCommand(
                "give",
                Component.translatable("crafttweaker.command.description.give"),
                builder -> builder.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)) // TODO("Permission API")
                        .then(Commands.argument("item", IItemStackArgument.get().toBrigadier())
                                .executes(context -> {
                                    ExpandPlayer.give(context.getSource()
                                            .getPlayerOrException(), context.getArgument("item", IItemStack.class), -1);
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
        );
        
        handler.registerRootCommand(
                "reload",
                Component.translatable("crafttweaker.command.description.reload"),
                builder -> builder.executes(context -> {
                    CommandUtilities.send(
                            context.getSource(),
                            CommandUtilities.run(
                                    Component.translatable("crafttweaker.command.misc.reload.info")
                                            .withStyle(ChatFormatting.AQUA),
                                    "/reload"
                            )
                    );
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "license",
                Component.translatable("crafttweaker.command.description.license"),
                builder -> builder.executes(context -> {
                    CREDITS.forEach(line -> CommandUtilities.send(context.getSource(), Component.literal(line)));
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "issues",
                Component.translatable("crafttweaker.command.description.issues"),
                builder -> builder.executes(context -> {
                    CommandUtilities.send(context.getSource(), CommandUtilities.openingUrl(Component.translatable("crafttweaker.command.misc.link", CommandUtilities.makeNoticeable(ISSUES))
                            .withStyle(ChatFormatting.GREEN), ISSUES));
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "patreon",
                Component.translatable("crafttweaker.command.description.patreon"),
                builder -> builder.executes(context -> {
                    CommandUtilities.send(context.getSource(), CommandUtilities.openingUrl(Component.translatable("crafttweaker.command.misc.link", CommandUtilities.makeNoticeable(PATREON))
                            .withStyle(ChatFormatting.GREEN), PATREON));
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        Stream.of("wiki", "docs", "examples").forEach(id -> handler.registerRootCommand(
                id,
                Component.translatable("crafttweaker.command.description.docs"),
                builder -> builder.executes(context -> {
                    CommandUtilities.send(context.getSource(), CommandUtilities.openingUrl(Component.translatable("crafttweaker.command.misc.link", CommandUtilities.makeNoticeable(DOCS))
                            .withStyle(ChatFormatting.GREEN), DOCS));
                    return Command.SINGLE_SUCCESS;
                })
        ));
        
        handler.registerRootCommand(
                "ctgui",
                Component.translatable("crafttweaker.command.description.docs"),
                builder -> builder.executes(context -> {
                    CommandUtilities.send(context.getSource(), Component.translatable("crafttweaker.command.misc.ctgui"));
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "block_info",
                Component.translatable("crafttweaker.command.description.info.block"),
                builder -> builder.executes(context -> {
                    CommandSourceStack source = context.getSource();
                    final ServerPlayer player = source.getPlayerOrException();
                    
                    if(IEventHelper.BLOCK_INFO_PLAYERS.contains(player)) {
                        IEventHelper.BLOCK_INFO_PLAYERS.remove(player);
                        CommandUtilities.send(source, Component.translatable("crafttweaker.command.info.block.deactivated"));
                    } else {
                        IEventHelper.BLOCK_INFO_PLAYERS.add(player);
                        CommandUtilities.send(source, Component.translatable("crafttweaker.command.info.block.activated"));
                    }
                    
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "entity_info",
                Component.translatable("crafttweaker.command.description.info.entity"),
                builder -> builder.executes(context -> {
                    CommandSourceStack source = context.getSource();
                    final ServerPlayer player = source.getPlayerOrException();
                    if(IEventHelper.ENTITY_INFO_PLAYERS.contains(player)) {
                        IEventHelper.ENTITY_INFO_PLAYERS.remove(player);
                        CommandUtilities.send(source, Component.translatable("crafttweaker.command.info.entity.deactivated"));
                    } else {
                        IEventHelper.ENTITY_INFO_PLAYERS.add(player);
                        CommandUtilities.send(source, Component.translatable("crafttweaker.command.info.entity.activated"));
                    }
                    
                    return Command.SINGLE_SUCCESS;
                })
        );
    }
    
}

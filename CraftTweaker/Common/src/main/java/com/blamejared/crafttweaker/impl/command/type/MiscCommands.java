package com.blamejared.crafttweaker.impl.command.type;

import net.minecraft.network.chat.TextComponent;
import com.blamejared.crafttweaker.api.command.CommandUtilities;
import com.blamejared.crafttweaker.api.command.argument.IItemStackArgument;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.plugin.ICommandRegistrationHandler;
import com.blamejared.crafttweaker.natives.entity.type.player.ExpandPlayer;
import com.blamejared.crafttweaker.platform.services.IEventHelper;
import com.mojang.brigadier.Command;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TranslatableComponent;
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
                new TranslatableComponent("crafttweaker.command.description.give"),
                builder -> builder.requires((source) -> source.hasPermission(2)) // TODO("Permission API")
                        .then(Commands.argument("item", IItemStackArgument.get())
                                .executes(context -> {
                                    ExpandPlayer.give(context.getSource()
                                            .getPlayerOrException(), context.getArgument("item", IItemStack.class), -1);
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
        );
        
        handler.registerRootCommand(
                "reload",
                new TranslatableComponent("crafttweaker.command.description.reload"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    CommandUtilities.send(
                            CommandUtilities.run(
                                    new TranslatableComponent("crafttweaker.command.misc.reload.info").withStyle(ChatFormatting.AQUA),
                                    "/reload"
                            ),
                            player
                    );
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "license",
                new TranslatableComponent("crafttweaker.command.description.license"),
                builder -> builder.executes(context -> {
                    CREDITS.forEach(line -> context.getSource().sendSuccess(new TextComponent(line), false));
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "issues",
                new TranslatableComponent("crafttweaker.command.description.issues"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    CommandUtilities.send(CommandUtilities.openingUrl(new TranslatableComponent("crafttweaker.command.misc.link", CommandUtilities.makeNoticeable(ISSUES)).withStyle(ChatFormatting.GREEN), ISSUES), player);
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "patreon",
                new TranslatableComponent("crafttweaker.command.description.patreon"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    CommandUtilities.send(CommandUtilities.openingUrl(new TranslatableComponent("crafttweaker.command.misc.link", CommandUtilities.makeNoticeable(PATREON)).withStyle(ChatFormatting.GREEN), PATREON), player);
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        Stream.of("wiki", "docs").forEach(id -> handler.registerRootCommand(
                id,
                new TranslatableComponent("crafttweaker.command.description.docs"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    CommandUtilities.send(CommandUtilities.openingUrl(new TranslatableComponent("crafttweaker.command.misc.link", CommandUtilities.makeNoticeable(DOCS)).withStyle(ChatFormatting.GREEN), DOCS), player);
                    return Command.SINGLE_SUCCESS;
                })
        ));
        
        handler.registerRootCommand(
                "ctgui",
                new TranslatableComponent("crafttweaker.command.description.docs"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    CommandUtilities.send(new TranslatableComponent("crafttweaker.command.misc.ctgui"), player);
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "block_info",
                new TranslatableComponent("crafttweaker.command.description.info.block"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    
                    if(IEventHelper.BLOCK_INFO_PLAYERS.contains(player)) {
                        IEventHelper.BLOCK_INFO_PLAYERS.remove(player);
                        CommandUtilities.send(new TranslatableComponent("crafttweaker.command.info.block.deactivated"), player);
                    } else {
                        IEventHelper.BLOCK_INFO_PLAYERS.add(player);
                        CommandUtilities.send(new TranslatableComponent("crafttweaker.command.info.block.activated"), player);
                    }
                    
                    return Command.SINGLE_SUCCESS;
                })
        );
        
        handler.registerRootCommand(
                "entity_info",
                new TranslatableComponent("crafttweaker.command.description.info.entity"),
                builder -> builder.executes(context -> {
                    final ServerPlayer player = context.getSource().getPlayerOrException();
                    
                    if(IEventHelper.ENTITY_INFO_PLAYERS.contains(player)) {
                        IEventHelper.ENTITY_INFO_PLAYERS.remove(player);
                        CommandUtilities.send(new TranslatableComponent("crafttweaker.command.info.entity.deactivated"), player);
                    } else {
                        IEventHelper.ENTITY_INFO_PLAYERS.add(player);
                        CommandUtilities.send(new TranslatableComponent("crafttweaker.command.info.entity.activated"), player);
                    }
                    
                    return Command.SINGLE_SUCCESS;
                })
        );
    }
    
}

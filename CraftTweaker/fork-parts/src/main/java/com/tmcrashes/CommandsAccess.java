package com.tmcrashes;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandSource;

public interface CommandsAccess {
   CommandDispatcher<CommandSource> tmcrashes$dispatcher();
}

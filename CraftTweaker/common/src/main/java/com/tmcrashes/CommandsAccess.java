package com.tmcrashes;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

public interface CommandsAccess {
   CommandDispatcher<CommandSourceStack> tmcrashes$dispatcher();
}

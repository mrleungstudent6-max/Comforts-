package com.tmcrashes;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

/**
 * Remembers who registers which command. A subclass, because NeoForge and Forge do not let mods change Brigadier itself.
 */
public final class TrackedDispatcher<S> extends CommandDispatcher<S> {

   @Override
   public LiteralCommandNode<S> register(LiteralArgumentBuilder<S> command) {
      CommandTracker.onRegister(this, command);
      return super.register(command);
   }
}

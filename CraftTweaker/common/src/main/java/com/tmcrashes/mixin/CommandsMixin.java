package com.tmcrashes.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.CommandsAccess;
import com.tmcrashes.ScanCommand;
import com.tmcrashes.TrackedDispatcher;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Commands.class)
public abstract class CommandsMixin implements CommandsAccess {
   @Unique
   private CommandDispatcher<CommandSourceStack> tmcrashes$tree;

   @Redirect(method = "<init>", at = @At(value = "NEW", target = "()Lcom/mojang/brigadier/CommandDispatcher;"), require = 0)
   private CommandDispatcher<CommandSourceStack> tmcrashes$trackRegistrations() {
      return new TrackedDispatcher<>();
   }

   @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
   private void tmcrashes$register(Consumer<Object> vanilla, Object dispatcher) {
      vanilla.accept(dispatcher);
      this.tmcrashes$tree = (CommandDispatcher<CommandSourceStack>)dispatcher;
      ScanCommand.register(this.tmcrashes$tree);
   }

   @Override
   public CommandDispatcher<CommandSourceStack> tmcrashes$dispatcher() {
      return this.tmcrashes$tree;
   }
}

package com.tmcrashes.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.CommandsAccess;
import com.tmcrashes.ScanCommand;
import com.tmcrashes.TrackedDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin implements CommandsAccess {
   @Unique
   private CommandDispatcher<CommandSourceStack> tmcrashes$tree;

   @Redirect(method = "<init>", at = @At(value = "NEW", target = "()Lcom/mojang/brigadier/CommandDispatcher;"), require = 0)
   private CommandDispatcher<CommandSourceStack> tmcrashes$trackRegistrations() {
      return new TrackedDispatcher<>();
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void tmcrashes$register(CallbackInfo ci) {
      this.tmcrashes$tree = ((Commands)(Object)this).getDispatcher();
      ScanCommand.register(this.tmcrashes$tree);
   }

   @Override
   public CommandDispatcher<CommandSourceStack> tmcrashes$dispatcher() {
      return this.tmcrashes$tree;
   }
}

package com.tmcrashes.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.tmcrashes.CommandsAccess;
import com.tmcrashes.ScanCommand;
import com.tmcrashes.TrackedDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin implements CommandsAccess {
   @Shadow
   @Final
   private CommandDispatcher<CommandSourceStack> dispatcher;

   @Redirect(method = "<init>", at = @At(value = "NEW", target = "()Lcom/mojang/brigadier/CommandDispatcher;"), require = 0)
   private CommandDispatcher<CommandSourceStack> tmcrashes$trackRegistrations() {
      return new TrackedDispatcher<>();
   }

   // Vanilla and the events of the mod loaders have registered everything by now
   @Inject(method = "<init>", at = @At("TAIL"))
   private void tmcrashes$register(CallbackInfo ci) {
      ScanCommand.register(this.dispatcher);
   }

   @Override
   public CommandDispatcher<CommandSourceStack> tmcrashes$dispatcher() {
      return this.dispatcher;
   }
}

package com.tmcrashes.mixin;

import net.minecraft.network.chat.TextComponent;
import com.tmcrashes.client.ReportScreen;
import lumien.custommainmenu.config.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
   protected TitleScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void tmcrashes$addButton(CallbackInfo ci) {
      if (!Options.TMCRASHES_BUTTON.get()) return;
      this.addRenderableWidget(
         new Button(4, 4, 90, 20, new TextComponent("TmCrashes"), b -> this.minecraft.setScreen(new ReportScreen(this)))
      );
   }
}

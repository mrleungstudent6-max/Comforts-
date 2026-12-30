package com.tmcrashes.mixin;

import net.minecraft.util.text.StringTextComponent;
import com.tmcrashes.client.ReportScreen;
import lumien.custommainmenu.config.Options;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MainMenuScreen.class)
public abstract class TitleScreenMixin extends Screen {
   protected TitleScreenMixin(ITextComponent title) {
      super(title);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void tmcrashes$addButton(CallbackInfo ci) {
      if (!Options.TMCRASHES_BUTTON.get()) return;
      this.addButton(
         new Button(4, 4, 90, 20, new StringTextComponent("TmCrashes"), b -> this.minecraft.setScreen(new ReportScreen(this)))
      );
   }
}

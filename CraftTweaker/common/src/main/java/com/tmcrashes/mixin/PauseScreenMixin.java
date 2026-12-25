package com.tmcrashes.mixin;

import com.tmcrashes.TmCrashes;
import com.tmcrashes.client.ReportScreen;
import com.tmcrashes.core.Finding;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
   protected PauseScreenMixin(Component title) {
      super(title);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void tmcrashes$addButton(CallbackInfo ci) {
      TmCrashes.Summary s = TmCrashes.last;
      int bad = s == null ? 0 : s.bySeverity().get(Finding.Severity.CONFIRMED).size() + s.bySeverity().get(Finding.Severity.HIGH_RISK).size();
      Component label = Component.literal("TmCrashes" + (bad > 0 ? " (" + bad + ")" : "")).withStyle(st -> st.withColor(bad > 0 ? -22016 : -1));
      this.addRenderableWidget(Button.builder(label, b -> this.minecraft.gui.setScreen(new ReportScreen(this))).bounds(4, 4, 90, 20).build());
   }
}

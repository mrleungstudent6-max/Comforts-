package com.tmcrashes.mixin;

import net.minecraft.util.text.StringTextComponent;
import com.tmcrashes.TmCrashes;
import com.tmcrashes.client.ReportScreen;
import com.tmcrashes.core.Finding;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.IngameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IngameMenuScreen.class)
public abstract class PauseScreenMixin extends Screen {
   protected PauseScreenMixin(ITextComponent title) {
      super(title);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void tmcrashes$addButton(CallbackInfo ci) {
      TmCrashes.Summary s = TmCrashes.last;
      int bad = s == null ? 0 : s.bySeverity().get(Finding.Severity.CONFIRMED).size() + s.bySeverity().get(Finding.Severity.HIGH_RISK).size();
      ITextComponent label = new StringTextComponent("TmCrashes" + (bad > 0 ? " (" + bad + ")" : "")).withStyle(st -> st.withColor(net.minecraft.util.text.Color.fromRgb(bad > 0 ? -22016 : -1)));
      this.addButton(new Button(4, 4, 90, 20, label, b -> this.minecraft.setScreen(new ReportScreen(this))));
   }
}

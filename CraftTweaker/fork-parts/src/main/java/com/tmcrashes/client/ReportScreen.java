package com.tmcrashes.client;

import java.util.Collections;
import net.minecraft.util.text.StringTextComponent;
import com.tmcrashes.TmCrashes;
import com.tmcrashes.core.Finding;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IReorderingProcessor;

public final class ReportScreen extends Screen {
   private static final int BG = -535818224;
   private static final int PANEL = -14803942;
   private static final int FRAME = -10857138;
   private static final int TEXT = -2042692;
   private static final int DIM = -6647160;
   private static final int[] SEV_COLOR = new int[]{-43691, -22016, -171, -11162881};
   private static final int NOTES_TAB = 4;
   private static final int TOP = 58;
   private static final int PAD = 6;
   private final Screen parent;
   private int tab = -1;
   private final Set<Integer> expanded = new HashSet<>();
   private double scroll;
   private String status = "";
   private static boolean l2Done;
   private List<ReportScreen.Line> cachedLines;
   private TmCrashes.Summary cachedSummary;
   private int cachedTab;
   private int cachedWidth;
   private Set<Integer> cachedExpanded;

   public ReportScreen(Screen parent) {
      super(new StringTextComponent("TmCrashes Report"));
      this.parent = parent;
   }

   protected void init() {
      TmCrashes.Summary s = TmCrashes.last;
      if (this.tab < 0) {
         this.tab = firstNonEmptyTab(s);
      }

      int x = 10;
      String[] names = new String[]{"Confirmed", "High risk", "Potential", "Info", "Scan notes"};
      int w = Math.min(90, (this.width - 20 - 16) / 5);

      for (int i = 0; i < 5; i++) {
         int t = i;
         String label = names[i] + (i < 4 && s != null ? " (" + s.bySeverity().get(Finding.Severity.values()[i]).size() + ")" : "");
         Button b = new Button(x, 32, w, 18, new StringTextComponent(label).withStyle(st -> st.withColor(net.minecraft.util.text.Color.fromRgb(t < 4 ? SEV_COLOR[t] : -2042692))), btn -> this.selectTab(t));
         b.active = t != this.tab;
         this.addButton(b);
         x += w + 4;
      }

      int by = this.height - 24;
      int bw = Math.min(100, (this.width - 20 - 16) / 5);
      int bx = this.width / 2 - (bw * 5 + 16) / 2;
      Button rescan = new Button(bx, by, bw, 20, new StringTextComponent("Scan again"), b -> this.rescan());
      rescan.active = this.minecraft.getSingleplayerServer() != null;
      this.addButton(rescan);
      this.addButton(new Button(bx + bw + 4, by, bw, 20, new StringTextComponent("Expand all"), b -> this.expandAll()));
      this.addButton(new Button(bx + (bw + 4) * 2, by, bw, 20, new StringTextComponent("Copy log"), b -> this.copyLatestLog()));
      this.addButton(new Button(bx + (bw + 4) * 3, by, bw, 20, new StringTextComponent("Copy crash"), b -> this.copyCrashLog()));
      this.addButton(new Button(bx + (bw + 4) * 4, by, bw, 20, new StringTextComponent("Done"), b -> this.onClose()));
   }

   public void copyLatestLog() {
      Path file = LogFiles.latestLog();
      this.copyFile(file, "latest.log", "No latest.log found.");
   }

   public void copyCrashLog() {
      Path file = LogFiles.newestCrashReport();
      this.copyFile(file, file == null ? "" : file.getFileName().toString(), "No crash report found. Nothing has crashed yet.");
   }

   private void copyFile(Path file, String label, String missing) {
      if (file != null && Files.isRegularFile(file)) {
         try {
            String text = LogFiles.read(file);
            this.minecraft.keyboardHandler.setClipboard(text);
            this.status = "Copied " + label + " (" + Math.max(1, text.length() / 1024) + " KB) to clipboard.";
         } catch (Exception var10) {
            this.status = "Could not read " + label + ": " + var10.getMessage();
         }
      } else {
         this.status = missing;
      }
   }

   public String status() {
      return this.status;
   }

   private static int firstNonEmptyTab(TmCrashes.Summary s) {
      if (s == null) {
         return 4;
      } else {
         for (int i = 0; i < 3; i++) {
            if (!s.bySeverity().get(Finding.Severity.values()[i]).isEmpty()) {
               return i;
            }
         }

         return s.bySeverity().get(Finding.Severity.INFORMATION).isEmpty() ? 4 : 3;
      }
   }

   private void rebuild() {
      this.init(this.minecraft, this.width, this.height);
   }

   private void selectTab(int t) {
      this.tab = t;
      this.expanded.clear();
      this.scroll = 0.0;
      this.rebuild();
   }

   private void expandAll() {
      List<Finding> list = this.current();
      if (this.expanded.size() == list.size()) {
         this.expanded.clear();
      } else {
         for (int i = 0; i < list.size(); i++) {
            this.expanded.add(i);
         }
      }
   }

   private void rescan() {
      MinecraftServer server = this.minecraft.getSingleplayerServer();
      if (server != null) {
         this.status = "Scanning...";
         server.execute(() -> {
            try {
               TmCrashes.scan(server);
               this.minecraft.execute(() -> {
                  this.status = "Scan finished.";
                  this.tab = -1;
                  this.expanded.clear();
                  this.scroll = 0.0;
                  this.rebuild();
               });
            } catch (Exception var3) {
               TmCrashes.LOG.error("[TmCrashes] Scan failed", var3);
               this.minecraft.execute(() -> this.status = "Scan failed: " + var3.getMessage());
            }
         });
      }
   }

   private List<Finding> current() {
      TmCrashes.Summary s = TmCrashes.last;
      return s != null && this.tab >= 0 && this.tab < 4 ? s.bySeverity().get(Finding.Severity.values()[this.tab]) : Collections.emptyList();
   }

   private int listLeft() {
      return 10;
   }

   private int listRight() {
      return this.width - 10;
   }

   private int listBottom() {
      return this.height - 30;
   }

   private List<ReportScreen.Line> buildLines() {
      TmCrashes.Summary s = TmCrashes.last;
      if (this.cachedLines == null
         || this.cachedSummary != s
         || this.cachedTab != this.tab
         || this.cachedWidth != this.width
         || !this.expanded.equals(this.cachedExpanded)) {
         this.cachedLines = this.wrapLines();
         this.cachedSummary = s;
         this.cachedTab = this.tab;
         this.cachedWidth = this.width;
         this.cachedExpanded = new HashSet<>(this.expanded);
      }

      return this.cachedLines;
   }

   private List<ReportScreen.Line> wrapLines() {
      int w = this.listRight() - this.listLeft() - 12 - 14;
      List<ReportScreen.Line> out = new ArrayList<>();
      TmCrashes.Summary s = TmCrashes.last;
      if (s == null) {
         this.add(out, "No scan has run yet. Load a world, or run /tmcrashes scan.", -6647160, 0, -1, w);
         return out;
      } else if (this.tab == 4) {
         this.add(out, s.header(), -2042692, 0, -1, w);
         this.add(out, "Report file: " + s.file(), -6647160, 0, -1, w);
         if (!s.full()) {
            this.add(out, "This is the startup scan (mods and mixins only). Commands and recipes are checked when a world loads.", -22016, 0, -1, w);
         }

         for (String n : s.notes()) {
            this.add(out, "- " + n, -2042692, 0, -1, w);
         }

         return out;
      } else {
         List<Finding> list = this.current();
         if (list.isEmpty()) {
            this.add(out, "Nothing found at this level.", -6647160, 0, -1, w);
            return out;
         } else {
            int color = SEV_COLOR[this.tab];

            for (int i = 0; i < list.size(); i++) {
               Finding f = list.get(i);
               boolean open = this.expanded.contains(i);
               this.add(out, (open ? "v " : "> ") + f.category() + ": " + f.subject(), color, 0, i, w);
               this.add(out, "Mods: " + String.join(", ", f.mods()), -6647160, 12, i, w - 12);
               if (open) {
                  this.add(out, f.reason(), -2042692, 12, i, w - 12);

                  for (String e : f.evidence()) {
                     this.add(out, "- " + e, -6647160, 18, i, w - 18);
                  }
               }

               out.add(new ReportScreen.Line(IReorderingProcessor.EMPTY, 0, 0, -1));
            }

            return out;
         }
      }
   }

   private void add(List<ReportScreen.Line> out, String text, int color, int indent, int finding, int width) {
      for (IReorderingProcessor seq : this.font.split(new StringTextComponent(text), Math.max(40, width))) {
         out.add(new ReportScreen.Line(seq, color, indent, finding));
      }
   }

   private int lineH() {
      return 9 + 2;
   }

   private int maxScroll(List<ReportScreen.Line> lines) {
      int visible = this.listBottom() - 58 - 12;
      return Math.max(0, lines.size() * this.lineH() - visible);
   }

   public void render(MatrixStack g, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(g);
      fill(g, 0, 0, this.width, this.height, -535818224);
      TmCrashes.Summary s = TmCrashes.last;
      drawCenteredString(g, this.font, new StringTextComponent("TmCrashes - Mod Conflict Report"), this.width / 2, 8, -1);
      String sub = s == null ? "No scan yet" : s.line() + (s.full() ? "" : "  (startup scan only)");
      if (!this.status.isEmpty()) {
         sub = sub + "  |  " + this.status;
      }

      drawCenteredString(g, this.font, new StringTextComponent(sub), this.width / 2, 20, -6647160);
      int l = this.listLeft();
      int r = this.listRight();
      int b = this.listBottom();
      fill(g, l, 58, r, b, -14803942);
      fill(g, l, 58, r, 59, -10857138);
      fill(g, l, b - 1, r, b, -10857138);
      fill(g, l, 58, l + 1, b, -10857138);
      fill(g, r - 1, 58, r, b, -10857138);
      List<ReportScreen.Line> lines = this.buildLines();
      this.scroll = Math.max(0.0, Math.min(this.scroll, (double)this.maxScroll(lines)));
      int lh = this.lineH();
      int y0 = 64 - (int)this.scroll;
      int hover = this.hoveredFinding(lines, mouseX, mouseY);
      scissor(l + 1, 59, r - 1, b - 1);

      for (int i = 0; i < lines.size(); i++) {
         int y = y0 + i * lh;
         if (y + lh >= 58 && y <= b) {
            ReportScreen.Line line = lines.get(i);
            if (line.finding() >= 0 && line.finding() == hover) {
               fill(g, l + 2, y - 1, r - 10, y + lh - 1, 587202559);
            }

            this.font.drawShadow(g, line.text(), l + 6 + line.indent(), y, line.color());
         }
      }

      RenderSystem.disableScissor();
      int max = this.maxScroll(lines);
      if (max > 0) {
         int track = b - 58 - 4;
         int bar = Math.max(16, track * track / (track + max));
         int by = 60 + (int)((track - bar) * (this.scroll / max));
         fill(g, r - 6, by, r - 3, by + bar, -7699848);
      }

      super.render(g, mouseX, mouseY, partialTick);
      if (!l2Done && "true".equals(System.getProperty("tmcrashes.exitOnReport"))) {
         l2Done = true;
         TmCrashes.LOG.info("[TmCrashes] L2 check: report screen rendered ({} lines)", lines.size());
         this.minecraft.stop();
      }
   }

   private void scissor(int x0, int y0, int x1, int y1) {
      double scale = this.minecraft.getWindow().getGuiScale();
      RenderSystem.enableScissor((int)(x0 * scale), (int)((this.height - y1) * scale), (int)((x1 - x0) * scale), (int)((y1 - y0) * scale));
   }

   private int hoveredFinding(List<ReportScreen.Line> lines, double mx, double my) {
      if (!(mx < this.listLeft()) && !(mx > this.listRight() - 8) && !(my < 58.0) && !(my > this.listBottom())) {
         int idx = (int)((my - 58.0 - 6.0 + this.scroll) / this.lineH());
         return idx >= 0 && idx < lines.size() ? lines.get(idx).finding() : -1;
      } else {
         return -1;
      }
   }

   public boolean mouseClicked(double mx, double my, int button) {
      if (super.mouseClicked(mx, my, button)) {
         return true;
      } else {
         if (this.tab >= 0 && this.tab < 4 && button == 0) {
            int f = this.hoveredFinding(this.buildLines(), mx, my);
            if (f >= 0) {
               if (!this.expanded.remove(f)) {
                  this.expanded.add(f);
               }

               return true;
            }
         }

         return false;
      }
   }

   public boolean mouseScrolled(double mx, double my, double sy) {
      this.scroll = this.scroll - sy * this.lineH() * 3.0;
      return true;
   }

   public int currentTab() {
      return this.tab;
   }

   public int expandedCount() {
      return this.expanded.size();
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public boolean isPauseScreen() {
      return true;
   }

   private static final class Line {
      private final IReorderingProcessor text;
      private final int color;
      private final int indent;
      private final int finding;

      private Line(IReorderingProcessor text, int color, int indent, int finding) {
         this.text = text;
         this.color = color;
         this.indent = indent;
         this.finding = finding;
      }

      public IReorderingProcessor text() {
         return this.text;
      }

      public int color() {
         return this.color;
      }

      public int indent() {
         return this.indent;
      }

      public int finding() {
         return this.finding;
      }
   }
}

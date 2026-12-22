package com.example.scapeandrunparasites.bestiary.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;

public class GuiPhaseReport extends Screen {
   private final ItemStack stack;
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/dislo_report_gui.png");
   private static final ResourceLocation TEX_FG = new ResourceLocation("srparasites", "textures/gui/dislo_report_fg_gui.png");
   private static final int BG_W = 360;
   private static final int BG_H = 300;
   private static final int FG_W = 332;
   private static final int FG_H = 212;
   private static final int FG_BORDER_THICKNESS = 1;
   private boolean isJumbled;
   private float uiScale = 1.0F;
   private int screenPanelX;
   private int screenPanelY;
   private int screenPanelW;
   private int screenPanelH;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int fgX;
   private int fgY;
   private int fgW;
   private int fgH;
   private int textX;
   private int textY;
   private int textW;
   private int textH;
   private int chartX;
   private int chartY;
   private int chartW;
   private int chartH;
   private int bottomLineY;
   private int statusY;
   private int textScroll = 0;
   private final List<String> lines = new ArrayList();
   private int phase;
   private int totalPoints;
   private int nextPoints;
   private String progress;
   private int cooldown;
   private boolean canGain;
   private boolean canLoss;
   private int dimension;
   private int mobcap;
   private int generation;
   private int genTicks;
   private int parasiteCount;
   private int cothCount;
   private int totalMobCount;

   public GuiPhaseReport(ItemStack stack) {
      this.stack = stack;
   }

   public void init() {
      super.init();
      this.readNBT();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.buildLines();
      int maxW = this.width - 24;
      int maxH = this.height - 24;
      float s = Math.min((float)maxW / 360.0F, (float)maxH / 300.0F);
      this.uiScale = Math.min(1.0F, s);
      this.uiScale = Math.max(0.25F, this.uiScale);
      this.screenPanelW = Math.round(360.0F * this.uiScale);
      this.screenPanelH = Math.round(300.0F * this.uiScale);
      this.screenPanelX = (this.width - this.screenPanelW) / 2;
      this.screenPanelY = (this.height - this.screenPanelH) / 2;
      this.panelX = 0;
      this.panelY = 0;
      this.panelW = 360;
      this.panelH = 300;
      int pad = 14;
      int top = this.panelY + 44;
      int bottom = this.panelY + this.panelH - 44;
      this.fgX = this.panelX + pad;
      this.fgY = top;
      this.fgW = this.panelW - pad * 2;
      this.fgH = bottom - top;
      int inset = 3;
      int contentX = this.fgX + inset;
      int contentY = this.fgY + inset;
      int contentW = this.fgW - inset * 2;
      int contentH = this.fgH - inset * 2;
      int gap = 10;
      this.textX = contentX + 8;
      this.textY = contentY + 8;
      this.textH = contentH - 42;
      this.textW = Math.min(185, contentW - 110);
      this.chartW = contentW - this.textW - gap - 8;
      this.chartX = this.textX + this.textW + gap;
      this.chartY = contentY + 8;
      this.chartH = contentH - 42;
      this.bottomLineY = contentY + contentH - 24;
      this.statusY = this.bottomLineY + 8;
      this.textScroll = 0;
      this.buttons.clear();
      this.buttons.add(new GuiButtonNoShadow(0, this.screenPanelX + this.screenPanelW - 4 - 80, this.screenPanelY + this.screenPanelH - 24, 80, 20, GuiDistortionHelper.jamTextIfNeeded(I18n.get("gui.done", new Object[0]), this.isJumbled)));
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void func_146284_a(Button button) {
      if (button.field_146127_k == 0) {
         this.minecraft.setScreen((Screen)null);
      }

   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1) {
         this.minecraft.setScreen((Screen)null);
      } else {
         super.charTyped(typedChar, keyCode);
      }
   }

   public void func_175273_b(Minecraft mcIn, int w, int h) {
      super.func_175273_b(mcIn, w, h);
      this.init();
   }

   private int toDesignX(int mouseX) {
      return Math.round((float)(mouseX - this.screenPanelX) / this.uiScale);
   }

   private int toDesignY(int mouseY) {
      return Math.round((float)(mouseY - this.screenPanelY) / this.uiScale);
   }

   private boolean isInText(int dx, int dy) {
      return dx >= this.textX && dx < this.textX + this.textW && dy >= this.textY && dy < this.textY + this.textH;
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dwheel = Mouse.getEventDWheel();
      if (dwheel != 0) {
         int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
         int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
         int dx = this.toDesignX(mx);
         int dy = this.toDesignY(my);
         if (this.isInText(dx, dy)) {
            int maxScroll = this.getMaxScroll();
            if (dwheel < 0) {
               this.textScroll = Math.min(maxScroll, this.textScroll + 10);
            } else {
               this.textScroll = Math.max(0, this.textScroll - 10);
            }
         }
      }

   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      GL11.glDisable(3089);
      RenderSystem.pushMatrix();
      RenderSystem.translatef((float)this.screenPanelX, (float)this.screenPanelY, 0.0F);
      RenderSystem.scalef(this.uiScale, this.uiScale, 1.0F);
      this.minecraft.getInstance().bind(TEX_BG);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      blit(this.panelX, this.panelY, 0.0F, 0.0F, 360, 300, 360, 300, 360.0F, 300.0F);
      RenderSystem.disableBlend();
      String title = GuiDistortionHelper.jamTextIfNeeded(I18n.get("gui.srparasites.phase_report.title", new Object[0]), this.isJumbled);
      this.drawCenteredNoShadow(title, this.panelX + this.panelW / 2, this.panelY + 10, -10066330);
      this.minecraft.getInstance().bind(TEX_FG);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      blit(this.fgX, this.fgY, 0.0F, 0.0F, 332, 212, this.fgW, this.fgH, 332.0F, 212.0F);
      RenderSystem.disableBlend();
      this.drawTextPanel();
      this.drawPieSection();
      this.drawThinHorizontalLine(this.textX, this.bottomLineY, this.textX + this.textW - 6, -10066330);
      String gainLabel = I18n.get("gui.srparasites.phase_report.point_gain", new Object[0]);
      String gainValue = this.canGain ? I18n.get("gui.srparasites.phase_report.enabled", new Object[0]) : I18n.get("gui.srparasites.phase_report.disabled", new Object[0]);
      String lossLabel = I18n.get("gui.srparasites.phase_report.point_loss", new Object[0]);
      String lossValue = this.canLoss ? I18n.get("gui.srparasites.phase_report.enabled", new Object[0]) : I18n.get("gui.srparasites.phase_report.disabled", new Object[0]);
      gainLabel = GuiDistortionHelper.jamTextIfNeeded(gainLabel, this.isJumbled);
      gainValue = GuiDistortionHelper.jamTextIfNeeded(gainValue, this.isJumbled);
      lossLabel = GuiDistortionHelper.jamTextIfNeeded(lossLabel, this.isJumbled);
      lossValue = GuiDistortionHelper.jamTextIfNeeded(lossValue, this.isJumbled);
      this.drawStatusLine(gainLabel, gainValue, this.textX, this.statusY, this.canGain ? -11141291 : -43691);
      this.drawStatusLine(lossLabel, lossValue, this.textX + 110, this.statusY, this.canLoss ? -11141291 : -43691);
      RenderSystem.popMatrix();
      super.render(mouseX, mouseY, partialTicks);
   }

   private void drawTextPanel() {
      this.enableDesignScissor(this.textX, this.textY, this.textW, this.textH);
      int x = this.textX;
      int y = this.textY - this.textScroll;
      int wrapWidth = this.textW - 8;

      for(String line : this.lines) {
         for(String wrappedLine : this.font.split(line, wrapWidth)) {
            if (y + 10 >= this.textY && y < this.textY + this.textH) {
               this.font.drawShadow(wrappedLine, (float)x, (float)y, -15658735, false);
            }

            y += 10;
         }
      }

      GL11.glDisable(3089);
   }

   private void drawPieSection() {
      CompoundNBT tag = this.stack.getTag();
      if (tag != null && tag.contains("PhaseValue")) {
         int pure = Math.max(0, this.totalMobCount - this.parasiteCount - this.cothCount);
         int infected = Math.max(0, this.cothCount);
         int parasites = Math.max(0, this.parasiteCount);
         pure = GuiDistortionHelper.getDisplayValue(pure, this.isJumbled, 11);
         parasites = GuiDistortionHelper.getDisplayValue(parasites, this.isJumbled, 22);
         infected = GuiDistortionHelper.getDisplayValue(infected, this.isJumbled, 33);
         int total = pure + infected + parasites;
         if (total <= 0) {
            total = 1;
         }

         int cx = this.chartX + this.chartW / 2;
         int cy = this.chartY + 52;
         int radius = Math.min(this.chartW / 2 - 10, 38);
         String chartTitle = GuiDistortionHelper.jamTextIfNeeded(I18n.get("gui.srparasites.phase_report.mob_chart", new Object[0]), this.isJumbled);
         this.drawCenteredNoShadow(chartTitle, cx, this.chartY, -15658735);
         this.drawPieSlice(cx, cy, radius, 0.0F, 360.0F * ((float)pure / (float)total), -4210753);
         this.drawPieSlice(cx, cy, radius, 360.0F * ((float)pure / (float)total), 360.0F * ((float)(pure + parasites) / (float)total), -43691);
         this.drawPieSlice(cx, cy, radius, 360.0F * ((float)(pure + parasites) / (float)total), 360.0F, -43521);
         this.drawCircleOutline(cx, cy, radius, -11184811);
         int legendY = cy + radius + 12;
         String labelPure = I18n.get("gui.srparasites.phase_report.uninfected_hosts", new Object[0]);
         String labelParasites = I18n.get("gui.srparasites.phase_report.parasite_entities", new Object[0]);
         String labelInfected = I18n.get("gui.srparasites.phase_report.infected_hosts", new Object[0]);
         labelPure = GuiDistortionHelper.jamTextIfNeeded(labelPure, this.isJumbled);
         labelParasites = GuiDistortionHelper.jamTextIfNeeded(labelParasites, this.isJumbled);
         labelInfected = GuiDistortionHelper.jamTextIfNeeded(labelInfected, this.isJumbled);
         this.drawLegendWidget(this.chartX + 4, legendY, this.chartW - 8, 14, -10066330, labelPure, pure);
         this.drawLegendWidget(this.chartX + 4, legendY + 16, this.chartW - 8, 14, -43691, labelParasites, parasites);
         this.drawLegendWidget(this.chartX + 4, legendY + 32, this.chartW - 8, 14, -43521, labelInfected, infected);
      }
   }

   private void drawLegendWidget(int x, int y, int w, int h, int color, String label, int value) {
      fill(x, y, x + w, y + h, 570425344);
      fill(x, y, x + 6, y + h, color);
      this.font.drawShadow(label, (float)(x + 10), (float)(y + 3), -15658735, false);
      String val = GuiDistortionHelper.jamTextIfNeeded(String.valueOf(value), this.isJumbled);
      this.font.drawShadow(val, (float)(x + w - this.font.width(val) - 4), (float)(y + 3), color, false);
   }

   private void drawStatusLine(String label, String value, int x, int y, int valueColor) {
      this.font.drawShadow(label + ": ", (float)x, (float)y, -10066330, false);
      int off = this.font.width(label + ": ");
      this.font.drawShadow(value, (float)(x + off), (float)y, valueColor, false);
   }

   private void drawPieSlice(int cx, int cy, int radius, float startDeg, float endDeg, int color) {
      if (!(endDeg <= startDeg)) {
         int a = color >> 24 & 255;
         int r = color >> 16 & 255;
         int g = color >> 8 & 255;
         int b = color & 255;
         RenderSystem.enableBlend();
         RenderSystem.disableTexture();
         RenderSystem.disableCull();
         Tessellator tess = Tessellator.last();
         BufferBuilder buf = tess.getBuilder();
         buf.begin(6, DefaultVertexFormats.POSITION_COLOR);
         buf.vertex((double)cx, (double)cy, (double)0.0F).color(r, g, b, a).endVertex();
         int steps = Math.max(12, (int)Math.ceil((double)(Math.abs(endDeg - startDeg) / 6.0F)));

         for(int i = 0; i <= steps; ++i) {
            float t = (float)i / (float)steps;
            float ang = startDeg + (endDeg - startDeg) * t;
            double rad = Math.toRadians((double)ang - (double)90.0F);
            double px = (double)cx + Math.cos(rad) * (double)radius;
            double py = (double)cy + Math.sin(rad) * (double)radius;
            buf.vertex(px, py, (double)0.0F).color(r, g, b, a).endVertex();
         }

         tess.end();
         RenderSystem.enableCull();
         RenderSystem.enableTexture();
         RenderSystem.disableBlend();
         RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private void drawCircleOutline(int cx, int cy, int radius, int color) {
      int a = color >> 24 & 255;
      int r = color >> 16 & 255;
      int g = color >> 8 & 255;
      int b = color & 255;
      RenderSystem.enableBlend();
      RenderSystem.disableTexture();
      RenderSystem.disableCull();
      Tessellator tess = Tessellator.last();
      BufferBuilder buf = tess.getBuilder();
      buf.begin(2, DefaultVertexFormats.POSITION_COLOR);
      int steps = 40;

      for(int i = 0; i < steps; ++i) {
         double ang = Math.toRadians((double)i / (double)steps * (double)360.0F - (double)90.0F);
         double px = (double)cx + Math.cos(ang) * (double)radius;
         double py = (double)cy + Math.sin(ang) * (double)radius;
         buf.vertex(px, py, (double)0.0F).color(r, g, b, a).endVertex();
      }

      tess.end();
      RenderSystem.enableCull();
      RenderSystem.enableTexture();
      RenderSystem.disableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void readNBT() {
      CompoundNBT tag = this.stack.getTag();
      if (tag != null && tag.contains("PhaseValue")) {
         this.dimension = tag.getInt("PhaseDimension");
         this.phase = tag.getInt("PhaseValue");
         this.totalPoints = tag.getInt("PhaseTotalPoints");
         this.nextPoints = tag.getInt("PhasePointsNext");
         this.progress = tag.getString("PhaseProgress");
         this.cooldown = tag.getInt("PhaseCooldown");
         this.canGain = tag.getBoolean("PhaseCanGain");
         this.canLoss = tag.getBoolean("PhaseCanLoss");
         this.mobcap = tag.getInt("PhaseMobcap");
         this.generation = tag.getInt("PhaseGeneration");
         this.genTicks = tag.getInt("PhaseGenTicks");
         this.parasiteCount = tag.getInt("PhaseParasiteCount");
         this.cothCount = tag.getInt("PhaseCothCount");
         this.totalMobCount = tag.getInt("PhaseTotalMobs");
      } else {
         this.lines.clear();
         this.lines.add(I18n.get("gui.srparasites.phase_report.no_data", new Object[0]));
         this.lines.add("");
         this.lines.add(I18n.get("gui.srparasites.phase_report.no_data_hint", new Object[0]));
      }
   }

   private void buildLines() {
      if (this.lines.isEmpty()) {
         this.lines.clear();
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.dimension", new Object[]{this.dimension})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.phase", new Object[]{this.phase})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.total_points", new Object[]{this.totalPoints})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.points_next", new Object[]{this.nextPoints})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.progress", new Object[]{this.progress})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.cooldown", new Object[]{this.formatCooldown(this.cooldown)})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.mobcap", new Object[]{this.mobcap})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.generation", new Object[]{this.generation})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.gen_ticks", new Object[]{this.genTicks})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.parasite_count", new Object[]{this.parasiteCount})));
         this.lines.add(this.formatDisplayLine(I18n.get("command.srpevolution.getphase.coth_count", new Object[]{this.cothCount})));
      }
   }

   private String formatDisplayLine(String s) {
      s = GuiDistortionHelper.toneDownTextColors(s);
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   private String toneDownTextColors(String s) {
      return s == null ? "" : s.replace("§e", "§8").replace("§6", "§8").replace("§7", "§8");
   }

   private String formatCooldown(int totalSeconds) {
      if (totalSeconds <= 0) {
         return "0s";
      } else {
         int hours = totalSeconds / 3600;
         int minutes = totalSeconds % 3600 / 60;
         int seconds = totalSeconds % 60;
         if (hours > 0) {
            return seconds > 0 ? hours + "h " + minutes + "m " + seconds + "s" : hours + "h " + minutes + "m";
         } else if (minutes > 0) {
            return seconds > 0 ? minutes + "m " + seconds + "s" : minutes + "m";
         } else {
            return seconds + "s";
         }
      }
   }

   private int getContentHeight() {
      int wrapWidth = this.textW - 8;
      int h = 0;

      for(String line : this.lines) {
         List<String> wrapped = this.font.split(line, wrapWidth);
         h += Math.max(1, wrapped.size()) * 10;
      }

      return h;
   }

   private int getMaxScroll() {
      return Math.max(0, this.getContentHeight() - this.textH);
   }

   private void drawCenteredNoShadow(String s, int x, int y, int color) {
      int w = this.font.width(s);
      this.font.draw(s, x - w / 2, y, color);
   }

   private void drawThinHorizontalLine(int x1, int y, int x2, int color) {
      fill(x1, y, x2, y + 1, color);
   }

   private void enableDesignScissor(int x, int y, int w, int h) {
      MainWindow sr = this.minecraft.getWindow();
      int factor = sr.getGuiScale();
      int sx = Math.round(((float)this.screenPanelX + (float)x * this.uiScale) * (float)factor);
      int sy = Math.round(((float)this.screenPanelY + (float)y * this.uiScale) * (float)factor);
      int sw = Math.round((float)w * this.uiScale * (float)factor);
      int sh = Math.round((float)h * this.uiScale * (float)factor);
      int fbH = this.minecraft.getWindow().getScreenHeight();
      GL11.glEnable(3089);
      GL11.glScissor(sx, fbH - (sy + sh), sw, sh);
   }

   private static class GuiButtonNoShadow extends Button {
      public GuiButtonNoShadow(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText) {
         super(buttonId, x, y, widthIn, heightIn, buttonText);
      }

      public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
         if (this.visible) {
            mc.getInstance().bind(field_146122_a);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.isHovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
            int hoverState = this.func_146114_a(this.isHovered);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(770, 771, 1, 0);
            this.blit(this.x, this.y, 0, 46 + hoverState * 20, this.width / 2, this.height);
            this.blit(this.x + this.width / 2, this.y, 200 - this.width / 2, 46 + hoverState * 20, this.width / 2, this.height);
            int textColor = -15066598;
            if (!this.active) {
               textColor = -8947849;
            }

            int sw = mc.font.width(this.getMessage());
            mc.font.draw(this.getMessage(), this.x + this.width / 2 - sw / 2, this.y + (this.height - 8) / 2, textColor);
         }
      }
   }
}

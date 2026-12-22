package com.example.scapeandrunparasites.bestiary.client.gui;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

public class StatsPage extends Screen {
   private final PlayerEntity player;
   private final Screen parent;
   private boolean isJumbled;
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/dislo_report_gui.png");
   private static final ResourceLocation TEX_FG = new ResourceLocation("srparasites", "textures/gui/dislo_report_fg_gui.png");
   private static final int BG_W = 360;
   private static final int BG_H = 300;
   private static final int FG_W = 332;
   private static final int FG_H = 212;
   private static final int FG_BORDER_THICKNESS = 1;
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
   private int leftX;
   private int leftY;
   private int leftW;
   private int leftH;
   private int rightX;
   private int rightY;
   private int rightW;
   private int rightH;
   private TierStat hoveredBarStat = null;
   private int rightScroll = 0;
   private final List<TierStat> stats = new ArrayList();

   public StatsPage(PlayerEntity player, Screen parent) {
      this.player = player;
      this.parent = parent;
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.rebuildStats();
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
      int inset = 4;
      int contentX = this.fgX + inset;
      int contentY = this.fgY + inset;
      int contentW = this.fgW - inset * 2;
      int contentH = this.fgH - inset * 2;
      int gap = 10;
      this.leftX = contentX + 7;
      this.leftY = contentY + 7;
      this.leftW = 138;
      this.leftH = contentH - 14;
      this.rightX = this.leftX + this.leftW + gap;
      this.rightY = contentY + 7;
      this.rightW = contentX + contentW - this.rightX - 7;
      this.rightH = contentH - 14;
      this.rightScroll = clamp(this.rightScroll, 0, this.getRightMaxScroll());
      this.buttons.clear();
      this.buttons.add(new Button(0, this.screenPanelX + 8, this.screenPanelY + this.screenPanelH - 24, 80, 20, GuiDistortionHelper.jamTextIfNeeded(I18n.get("gui.back", new Object[0]), this.isJumbled)));
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 0) {
         this.minecraft.setScreen(this.parent);
      }

   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1) {
         this.minecraft.setScreen((Screen)null);
      } else {
         super.charTyped(typedChar, keyCode);
      }
   }

   private String formatDamage(float amount) {
      return String.format(Locale.ROOT, "%.1f", amount);
   }

   private int getCombatSectionHeight() {
      return 64;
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

   private boolean isInRightPanel(int dx, int dy) {
      return dx >= this.rightX && dx < this.rightX + this.rightW && dy >= this.rightY && dy < this.rightY + this.rightH;
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dwheel = Mouse.getEventDWheel();
      if (dwheel != 0) {
         int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
         int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
         int dx = this.toDesignX(mx);
         int dy = this.toDesignY(my);
         int step = 12;
         if (this.isInRightPanel(dx, dy)) {
            if (dwheel < 0) {
               this.rightScroll = Math.min(this.getRightMaxScroll(), this.rightScroll + step);
            } else {
               this.rightScroll = Math.max(0, this.rightScroll - step);
            }
         }

      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      boolean wasJumbled = this.isJumbled;
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      if (wasJumbled != this.isJumbled && !this.buttons.isEmpty()) {
         Button back = (Button)this.buttons.get(0);
         back.getMessage() = GuiDistortionHelper.jamTextIfNeeded(I18n.get("gui.back", new Object[0]), this.isJumbled);
      }

      this.hoveredBarStat = null;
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
      this.drawCenteredNoShadow(GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.tab.stats", new Object[0]), this.isJumbled), this.panelX + this.panelW / 2, this.panelY + 10, -10066330);
      this.minecraft.getInstance().bind(TEX_FG);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      blit(this.fgX, this.fgY, 0.0F, 0.0F, 332, 212, this.fgW, this.fgH, 332.0F, 212.0F);
      RenderSystem.disableBlend();
      this.drawLeftBarGraph(mouseX, mouseY);
      this.drawRightStatsPanel();
      this.drawScrollHints();
      GL11.glDisable(3089);
      RenderSystem.popMatrix();
      super.render(mouseX, mouseY, partialTicks);
      if (this.hoveredBarStat != null) {
         List<String> tooltip = new ArrayList();
         tooltip.add(GuiDistortionHelper.jamTextIfNeeded(this.hoveredBarStat.label, this.isJumbled));
         int shownKills = GuiDistortionHelper.getDisplayValue(this.hoveredBarStat.kills, this.isJumbled, 7000 + this.stats.indexOf(this.hoveredBarStat));
         tooltip.add(GuiDistortionHelper.jamTextIfNeeded(String.valueOf(shownKills), this.isJumbled));
         this.renderTooltip(tooltip, mouseX, mouseY);
      }

   }

   private void drawLeftBarGraph(int mouseX, int mouseY) {
      this.enableDesignScissor(this.leftX, this.leftY, this.leftW, this.leftH);
      int titleY = this.leftY;
      this.font.drawShadow(GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.chart_title", new Object[0]), this.isJumbled), (float)this.leftX, (float)titleY, -14540254, false);
      fill(this.leftX, titleY + 10, this.leftX + Math.min(this.leftW - 6, 120), titleY + 11, -2007082412);
      int chartX = this.leftX + 4;
      int chartY = this.leftY + 16;
      int chartW = this.leftW - 10;
      int chartH = this.leftH - 20;
      fill(chartX, chartY, chartX + chartW, chartY + chartH, 268435456);
      int axisColor = 1717459540;
      fill(chartX, chartY + chartH - 1, chartX + chartW, chartY + chartH, axisColor);
      fill(chartX, chartY, chartX + 1, chartY + chartH, axisColor);
      int max = 1;
      if (!this.isJumbled) {
         for(TierStat stat : this.stats) {
            if (stat.kills > max) {
               max = stat.kills;
            }
         }
      }

      int count = Math.max(1, this.stats.size());
      int slotW = Math.max(6, chartW / count);
      int barW = Math.max(3, Math.min(7, slotW - 2));
      int hoverDx = this.toDesignX(mouseX);
      int hoverDy = this.toDesignY(mouseY);
      TierStat hovered = null;

      for(int i = 0; i < this.stats.size(); ++i) {
         TierStat stat = (TierStat)this.stats.get(i);
         int centerX = chartX + i * slotW + slotW / 2;
         int barX = centerX - barW / 2;
         int usableH = chartH - 4;
         int shownKills = GuiDistortionHelper.getDisplayValue(stat.kills, this.isJumbled, 100 + i);
         int barH;
         if (this.isJumbled) {
            float fakeRatio = GuiDistortionHelper.getDisplayRatio(stat.kills, max, true, 1000 + i);
            barH = Math.round(fakeRatio * (float)usableH);
            barH = Math.max(1, Math.min(usableH, barH));
         } else {
            barH = (int)Math.round((double)shownKills / (double)max * (double)usableH);
            if (shownKills > 0) {
               barH = Math.max(1, barH);
            }
         }

         int barY = chartY + chartH - 2 - barH;
         fill(barX, chartY + chartH - 2 - usableH, barX + barW, chartY + chartH - 2, 134217728);
         fill(barX, barY, barX + barW, chartY + chartH - 2, stat.color);
         if (hoverDx >= barX && hoverDx < barX + barW && hoverDy >= chartY && hoverDy < chartY + chartH) {
            hovered = stat;
            fill(barX - 1, barY - 1, barX + barW + 1, chartY + chartH - 1, 1090519039);
         }
      }

      GL11.glDisable(3089);
      this.hoveredBarStat = hovered;
   }

   private void drawRightStatsPanel() {
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      int x = this.rightX;
      int rowW = this.rightW - 6;
      int combatSectionH = this.getCombatSectionHeight();
      int killsHeaderY = this.rightY;
      this.drawSectionTitle(GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.total_kills", new Object[0]), this.isJumbled), x, killsHeaderY, rowW);
      int listY = this.rightY + 14;
      int listH = this.rightH - 14 - combatSectionH - 6;
      this.enableDesignScissor(x, listY, this.rightW, listH);
      int y = listY - this.rightScroll;
      int grandTotal = 0;

      for(TierStat stat : this.stats) {
         grandTotal += stat.kills;
      }

      this.drawStatRow(x, y, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.all_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.getDisplayValue(grandTotal, this.isJumbled, 5000));
      y += 18;

      for(int i = 0; i < this.stats.size(); ++i) {
         TierStat stat = (TierStat)this.stats.get(i);
         this.drawStatRow(x, y, rowW, stat.color, GuiDistortionHelper.jamTextIfNeeded(stat.label, this.isJumbled), GuiDistortionHelper.getDisplayValue(stat.kills, this.isJumbled, 5100 + i));
         y += 16;
      }

      GL11.glDisable(3089);
      int combatHeaderY = this.rightY + this.rightH - combatSectionH;
      this.drawSectionTitle(GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.combat_totals", new Object[0]), this.isJumbled), x, combatHeaderY, rowW);
      int cy = combatHeaderY + 14;
      if (prog != null) {
         String dmgTo = this.formatDamage(prog.getDamageToParasites());
         String dmgFrom = this.formatDamage(prog.getDamageFromParasites());
         String deaths = String.valueOf(prog.getDeathsByParasites());
         if (this.isJumbled) {
            dmgTo = String.valueOf(GuiDistortionHelper.getJammedValue(6001));
            dmgFrom = String.valueOf(GuiDistortionHelper.getJammedValue(6002));
            deaths = String.valueOf(GuiDistortionHelper.getJammedValue(6003));
         }

         this.drawStatRow(x, cy, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.damage_to_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.jamTextIfNeeded(dmgTo, this.isJumbled));
         cy += 18;
         this.drawStatRow(x, cy, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.damage_from_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.jamTextIfNeeded(dmgFrom, this.isJumbled));
         cy += 16;
         this.drawStatRow(x, cy, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.deaths_by_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.jamTextIfNeeded(deaths, this.isJumbled));
      } else {
         String dmgTo = this.isJumbled ? String.valueOf(GuiDistortionHelper.getJammedValue(6011)) : "0.0";
         String dmgFrom = this.isJumbled ? String.valueOf(GuiDistortionHelper.getJammedValue(6012)) : "0.0";
         String deaths = this.isJumbled ? String.valueOf(GuiDistortionHelper.getJammedValue(6013)) : "0";
         this.drawStatRow(x, cy, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.damage_to_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.jamTextIfNeeded(dmgTo, this.isJumbled));
         cy += 18;
         this.drawStatRow(x, cy, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.damage_from_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.jamTextIfNeeded(dmgFrom, this.isJumbled));
         cy += 16;
         this.drawStatRow(x, cy, rowW, -7699333, GuiDistortionHelper.jamTextIfNeeded(I18n.get("bestiary.stats.deaths_by_parasites", new Object[0]), this.isJumbled), GuiDistortionHelper.jamTextIfNeeded(deaths, this.isJumbled));
      }

   }

   private void drawScrollHints() {
      int listY = this.rightY + 14;
      int listH = this.rightH - 14 - this.getCombatSectionHeight() - 6;
      int rightBarX = this.rightX + this.rightW - 2;
      if (this.getRightMaxScroll() > 0) {
         fill(rightBarX, listY, rightBarX + 1, listY + listH, 857874978);
         int thumbH = Math.max(10, listH * listH / Math.max(listH, this.getRightContentHeight()));
         int thumbY = listY + this.rightScroll * (listH - thumbH) / Math.max(1, this.getRightMaxScroll());
         fill(rightBarX, thumbY, rightBarX + 2, thumbY + thumbH, 1717986918);
      }

   }

   private void drawSectionTitle(String s, int x, int y, int w) {
      this.font.drawShadow(s, (float)x, (float)y, -14540254, false);
      fill(x, y + 10, x + Math.min(w - 6, 120), y + 11, -2007082412);
   }

   private void drawStatRow(int x, int y, int w, int color, String label, int value) {
      this.drawStatRow(x, y, w, color, label, String.valueOf(value));
   }

   private void drawStatRow(int x, int y, int w, int color, String label, String valueText) {
      fill(x, y, x + w, y + 13, 402653184);
      fill(x, y, x + 4, y + 13, color);
      int textColor = -14540254;
      String val = valueText == null ? "" : valueText;
      String safeLabel = label == null ? "" : label;
      int valueWidth = this.font.width(val);
      int labelMaxWidth = Math.max(20, w - 14 - valueWidth - 8);
      String plainLabel = TextFormatting.stripFormatting(safeLabel);
      String shownLabel = safeLabel;
      if (this.font.width(plainLabel) > labelMaxWidth) {
         String trimmedPlain = this.font.func_78269_a(plainLabel, labelMaxWidth);
         if (!trimmedPlain.equals(plainLabel) && trimmedPlain.length() > 2) {
            trimmedPlain = trimmedPlain.substring(0, Math.max(0, trimmedPlain.length() - 2)) + ".";
         }

         shownLabel = this.isJumbled ? GuiDistortionHelper.jamText(trimmedPlain) : trimmedPlain;
      }

      this.font.drawShadow(shownLabel, (float)(x + 8), (float)(y + 3), textColor, false);
      this.font.drawShadow(val, (float)(x + w - valueWidth - 3), (float)(y + 3), color, false);
   }

   private void rebuildStats() {
      this.stats.clear();
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         for(TileEntityRelayController.ScanRegistry.Tier tier : TileEntityRelayController.ScanRegistry.getAllTiers()) {
            int total = 0;

            for(ResourceLocation rl : tier.getEntityIds()) {
               total += Math.max(0, prog.getKills(rl.toString()));
            }

            String tierKey = "bestiary.tier." + tier.getIdLower();
            String label = I18n.exists(tierKey) ? I18n.get(tierKey, new Object[0]) : tier.getDisplayName();
            int color = this.getTierColor(tier.getIdLower());
            this.stats.add(new TierStat(label, color, total));
         }

      }
   }

   private int getTierColor(String tierId) {
      switch (tierId) {
         case "inborn":
            return -8742026;
         case "assimilated":
            return -9594985;
         case "assimara":
            return -11109252;
         case "hijacked":
            return -7709090;
         case "feral":
            return -6655374;
         case "crude":
            return -9672605;
         case "primitive":
            return -7436675;
         case "adapted":
            return -5401757;
         case "nexus":
            return -6586730;
         case "deterrent":
            return -8558982;
         case "pure":
            return -9601123;
         case "preeminent":
            return -10519969;
         case "ancient":
            return -9084294;
         case "derived":
            return -10588274;
         default:
            return -7699333;
      }
   }

   private int getRightContentHeight() {
      int height = 18;
      height += this.stats.size() * 16;
      return height;
   }

   private int getRightMaxScroll() {
      int listVisibleHeight = this.rightH - 14 - this.getCombatSectionHeight() - 6;
      return Math.max(0, this.getRightContentHeight() - listVisibleHeight);
   }

   private void enableDesignScissor(int x, int y, int w, int h) {
      MainWindow sr = this.minecraft.getWindow();
      int scaleFactor = sr.getGuiScale();
      int sx = Math.round(((float)this.screenPanelX + (float)x * this.uiScale) * (float)scaleFactor);
      int sy = Math.round(((float)this.screenPanelY + (float)y * this.uiScale) * (float)scaleFactor);
      int sw = Math.round((float)w * this.uiScale * (float)scaleFactor);
      int sh = Math.round((float)h * this.uiScale * (float)scaleFactor);
      if (sw > 0 && sh > 0) {
         GL11.glEnable(3089);
         GL11.glScissor(sx, this.minecraft.getWindow().getScreenHeight() - (sy + sh), sw, sh);
      }
   }

   private void drawCenteredNoShadow(String text, int x, int y, int color) {
      this.font.drawShadow(text, (float)(x - this.font.width(text) / 2), (float)y, color, false);
   }

   private static int clamp(int val, int min, int max) {
      return val < min ? min : Math.min(val, max);
   }

   private static class TierStat {
      final String label;
      final int color;
      final int kills;

      TierStat(String label, int color, int kills) {
         this.label = label;
         this.color = color;
         this.kills = kills;
      }
   }

   public static final class CurrentProgressClientCache {
      public static boolean hasData = false;
      public static int dimension = 0;
      public static int phase = 0;
      public static int totalPoints = 0;
      public static int pointsNeededNext = 0;
      public static double progressPercent = (double)0.0F;
      public static int cooldown = 0;
      public static boolean canGain = true;
      public static boolean canLose = true;
      public static String dislodgementCodes = "";
      public static int mobCap = 0;
      public static int generation = 0;
      public static int generationTicks = 0;
      public static int udl = 0;
      public static int parasiteCount = 0;
      public static int cothCount = 0;
      public static int eivCount = 0;

      private CurrentProgressClientCache() {
      }

      public static void set(int dimensionIn, int phaseIn, int totalPointsIn, int pointsNeededNextIn, double progressPercentIn, int cooldownIn, boolean canGainIn, boolean canLoseIn, String dislodgementCodesIn, int mobCapIn, int generationIn, int generationTicksIn, int udlIn, int parasiteCountIn, int cothCountIn, int eivCountIn) {
         dimension = dimensionIn;
         phase = phaseIn;
         totalPoints = totalPointsIn;
         pointsNeededNext = pointsNeededNextIn;
         progressPercent = progressPercentIn;
         cooldown = cooldownIn;
         canGain = canGainIn;
         canLose = canLoseIn;
         dislodgementCodes = dislodgementCodesIn == null ? "" : dislodgementCodesIn;
         mobCap = mobCapIn;
         generation = generationIn;
         generationTicks = generationTicksIn;
         udl = udlIn;
         parasiteCount = parasiteCountIn;
         cothCount = cothCountIn;
         eivCount = eivCountIn;
         hasData = true;
      }
   }
}

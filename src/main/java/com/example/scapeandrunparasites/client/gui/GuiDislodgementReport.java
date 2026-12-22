package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class GuiDislodgementReport extends Screen {
   private final ItemStack stack;
   private boolean isJumbled;
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/dislo_report_gui.png");
   private static final ResourceLocation TEX_FG = new ResourceLocation("srparasites", "textures/gui/dislo_report_fg_gui.png");
   private static final ResourceLocation TEX_ROW_ONE = new ResourceLocation("srparasites", "textures/gui/dislo_report_row_gui_one.png");
   private static final ResourceLocation TEX_ROW_TWO = new ResourceLocation("srparasites", "textures/gui/dislo_report_row_gui_two.png");
   private static final ResourceLocation TEX_ROW_THREE = new ResourceLocation("srparasites", "textures/gui/dislo_report_row_gui_three.png");
   private static final ResourceLocation TEX_ROW_UNKNOWN = new ResourceLocation("srparasites", "textures/gui/dislo_report_row_gui_unknown.png");
   private static final int ROW_TEX_W = 332;
   private static final int ROW_TEX_H = 36;
   private long printWorldTicks;
   private static final int BG_W = 360;
   private static final int BG_H = 300;
   private static final int FG_W = 332;
   private static final int FG_H = 212;
   private int fgX;
   private int fgY;
   private int fgW;
   private int fgH;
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
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int listScroll = 0;
   private final List<Entry> entries = new ArrayList();

   private static ResourceLocation getRowTexForEvent(int event) {
      switch (event) {
         case 0:
         case 6:
         case 7:
         case 9:
         case 15:
         case 16:
         case 19:
         case 20:
            return TEX_ROW_ONE;
         case 1:
         case 4:
         case 8:
         case 10:
         case 13:
         case 17:
         case 18:
         case 22:
            return TEX_ROW_TWO;
         case 2:
         case 5:
         case 23:
         case 24:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         default:
            return TEX_ROW_UNKNOWN;
         case 3:
         case 11:
         case 12:
         case 14:
         case 21:
         case 25:
            return TEX_ROW_THREE;
      }
   }

   private static int severityBucket(int event) {
      switch (event) {
         case 0:
         case 2:
         case 6:
         case 7:
         case 9:
         case 15:
         case 16:
         case 19:
         case 20:
         default:
            return 0;
         case 1:
         case 4:
         case 8:
         case 10:
         case 13:
         case 17:
         case 18:
         case 22:
            return 1;
         case 3:
         case 11:
         case 12:
         case 14:
         case 21:
         case 25:
            return 2;
         case 5:
         case 23:
         case 24:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
            return 3;
      }
   }

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public GuiDislodgementReport(ItemStack stack) {
      this.stack = stack;
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.entries.clear();
      this.parseEntriesFromNBT();
      Collections.sort(this.entries, new Comparator<Entry>() {
         public int compare(Entry a, Entry b) {
            int sa = GuiDislodgementReport.severityBucket(a.event);
            int sb = GuiDislodgementReport.severityBucket(b.event);
            return sa != sb ? Integer.compare(sb, sa) : Integer.compare(b.timeSec, a.timeSec);
         }
      });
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
      this.listX = this.fgX + inset;
      this.listY = this.fgY + inset;
      this.listW = this.fgW - inset * 2;
      this.listH = this.fgH - inset * 2;
      this.listScroll = 0;
      this.buttons.clear();
      this.buttons.add(new GuiButtonNoShadow(0, this.screenPanelX + this.screenPanelW - 4 - 80, this.screenPanelY + this.screenPanelH - 24, 80, 20, this.distort(I18n.get("gui.done", new Object[0]))));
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

   private int toDesignX(int mouseX) {
      return Math.round((float)(mouseX - this.screenPanelX) / this.uiScale);
   }

   private int toDesignY(int mouseY) {
      return Math.round((float)(mouseY - this.screenPanelY) / this.uiScale);
   }

   private boolean isInList(int dx, int dy) {
      return dx >= this.listX && dx < this.listX + this.listW && dy >= this.listY && dy < this.listY + this.listH;
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dwheel = Mouse.getEventDWheel();
      if (dwheel != 0) {
         int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
         int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
         int dx = this.toDesignX(mx);
         int dy = this.toDesignY(my);
         if (this.isInList(dx, dy)) {
            int rowH = 36;
            this.clampScrollToGrid(rowH);
            int maxScroll = this.getMaxScroll(rowH);
            if (dwheel < 0) {
               this.listScroll = Math.min(maxScroll, this.listScroll + rowH);
            } else {
               this.listScroll = Math.max(0, this.listScroll - rowH);
            }
         }
      }

   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      boolean wasJumbled = this.isJumbled;
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      if (wasJumbled != this.isJumbled && !this.buttons.isEmpty()) {
         ((Button)this.buttons.get(0)).getMessage() = this.distort(I18n.get("gui.done", new Object[0]));
      }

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
      String title = this.distort(I18n.get("gui.srparasites.dislodgement.title", new Object[0]));
      this.drawCenteredNoShadow(title, this.panelX + this.panelW / 2, this.panelY + 10, -15658735);
      this.minecraft.getInstance().bind(TEX_FG);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      blit(this.fgX, this.fgY, 0.0F, 0.0F, 332, 212, this.fgW, this.fgH, 332.0F, 212.0F);
      RenderSystem.disableBlend();
      this.drawEntriesList();
      RenderSystem.popMatrix();
      super.render(mouseX, mouseY, partialTicks);
   }

   public void func_175273_b(Minecraft mcIn, int w, int h) {
      super.func_175273_b(mcIn, w, h);
      this.init();
   }

   private void drawEntriesList() {
      int rowH = 36;
      this.clampScrollToGrid(rowH);
      int y0 = this.listY - this.listScroll;
      MainWindow sr = this.minecraft.getWindow();
      int scale = sr.getGuiScale();
      int fbW = this.minecraft.func_147110_a().field_147621_c;
      int fbH = this.minecraft.func_147110_a().field_147618_d;
      float guiX0 = (float)this.screenPanelX + (float)this.listX * this.uiScale;
      float guiY0 = (float)this.screenPanelY + (float)this.listY * this.uiScale;
      float guiW = (float)this.listW * this.uiScale;
      float guiH = (float)this.listH * this.uiScale;
      int scX = MathHelper.floor(guiX0 * (float)scale);
      int scW = MathHelper.ceil(guiW * (float)scale);
      int scYTop = MathHelper.floor(guiY0 * (float)scale);
      int scH = MathHelper.ceil(guiH * (float)scale);
      int scY = fbH - (scYTop + scH);
      int pad = Math.max(1, scale);
      scX -= pad;
      scY -= pad;
      scW += pad * 2;
      scH += pad * 2;
      if (scX < 0) {
         scW += scX;
         scX = 0;
      }

      if (scY < 0) {
         scH += scY;
         scY = 0;
      }

      if (scX + scW > fbW) {
         scW = fbW - scX;
      }

      if (scY + scH > fbH) {
         scH = fbH - scY;
      }

      if (scW > 0 && scH > 0) {
         GL11.glEnable(3089);
         GL11.glScissor(scX, scY, scW, scH);
      } else {
         GL11.glDisable(3089);
      }

      float s = 0.8F;

      for(int i = 0; i < this.entries.size(); ++i) {
         int ry = y0 + i * rowH;
         if (ry + rowH > this.listY && ry < this.listY + this.listH) {
            Entry e = (Entry)this.entries.get(i);
            this.minecraft.getInstance().bind(getRowTexForEvent(e.event));
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(770, 771, 1, 0);
            blit(this.listX, ry, 0.0F, 0.0F, 332, 36, this.listW, rowH, 332.0F, 36.0F);
            RenderSystem.disableBlend();
            int rem = this.getRemainingSeconds(e.timeSec);
            String timeStr = formatHMS(rem);
            boolean expired = rem <= 0;
            String pre = expired ? "§m" : "";
            String post = expired ? "§r" : "";
            String line1Plain = I18n.get("gui.srparasites.dislodgement.entry.head", new Object[]{e.dim, e.event, timeStr});
            String line2Plain = formatMeaning(e.event, e.value);
            String line3Plain = I18n.get("gui.srparasites.dislodgement.entry.value", new Object[]{e.value});
            int maxW = (int)((float)(this.listW - 6) / s);
            line1Plain = this.trimToWidth(line1Plain, maxW);
            line2Plain = this.trimToWidth(line2Plain, maxW);
            line3Plain = this.trimToWidth(line3Plain, maxW);
            String line1 = this.isJumbled ? GuiDistortionHelper.jamText(line1Plain) : pre + line1Plain + post;
            String line2 = this.isJumbled ? GuiDistortionHelper.jamText(line2Plain) : pre + line2Plain + post;
            String line3 = this.isJumbled ? GuiDistortionHelper.jamText(line3Plain) : pre + line3Plain + post;
            this.drawScaledStringNoShadow(line1, (float)(this.listX + 3), (float)(ry + 3), s, expired ? -10066330 : -15658735);
            this.drawScaledStringNoShadow(line2, (float)(this.listX + 3), (float)(ry + 14), s, expired ? -8947849 : -14540254);
            this.drawScaledStringNoShadow(line3, (float)(this.listX + 3), (float)(ry + 25), s, expired ? -7829368 : -13421773);
         }
      }

      int contentH = this.entries.size() * rowH;
      int maxScroll = Math.max(0, contentH - this.listH);
      if (maxScroll > 0) {
         int barW = 4;
         int barX0 = this.listX + this.listW - barW - 1;
         int barX1 = this.listX + this.listW - 1;
         fill(barX0, this.listY, barX1, this.listY + this.listH, 570425344);
         int thumbH = Math.max(10, (int)((float)this.listH / (float)contentH * (float)this.listH));
         int thumbY = this.listY + (int)((float)this.listScroll / (float)maxScroll * (float)(this.listH - thumbH));
         fill(barX0, thumbY, barX1, thumbY + thumbH, 1426063360);
      }

      if (this.entries.isEmpty()) {
         String none = this.distort(I18n.get("gui.srparasites.dislodgement.none", new Object[0]));
         this.drawCenteredNoShadow(none, this.listX + this.listW / 2, this.listY + this.listH / 2 - 4, -12303292);
      }

      GL11.glDisable(3089);
   }

   private void parseEntriesFromNBT() {
      CompoundNBT t = this.stack.getTag();
      if (t != null) {
         int day = t.getInt("PrintDay");
         int time = t.getInt("PrintTime");
         this.printWorldTicks = (long)day * 24000L + (long)time;
      } else {
         this.printWorldTicks = 0L;
      }

      String code = t != null && t.contains("DislodgementCode") ? t.getString("DislodgementCode") : "";
      if (code != null && !code.trim().isEmpty()) {
         String[] parts = code.split(";");
         if (parts.length >= 4 && parts.length % 4 == 0) {
            for(int i = 0; i < parts.length; i += 4) {
               String dim = parts[i].trim();
               int event = safeParseInt(parts[i + 1].trim(), -1);
               String value = parts[i + 2].trim();
               int time = safeParseInt(parts[i + 3].trim(), 0);
               this.entries.add(new Entry(dim, event, value, time));
            }

         }
      }
   }

   private static int safeParseInt(String s, int fallback) {
      try {
         return Integer.parseInt(s);
      } catch (Throwable var3) {
         return fallback;
      }
   }

   private static String meaningKey(int event) {
      switch (event) {
         case 0:
            return "srparasites.dislodgement.event.0";
         case 1:
            return "srparasites.dislodgement.event.1";
         case 2:
            return "srparasites.dislodgement.event.2";
         case 3:
            return "srparasites.dislodgement.event.3";
         case 4:
            return "srparasites.dislodgement.event.4";
         case 5:
         case 23:
         case 24:
         default:
            return "srparasites.dislodgement.event.unknown";
         case 6:
            return "srparasites.dislodgement.event.6";
         case 7:
            return "srparasites.dislodgement.event.7";
         case 8:
            return "srparasites.dislodgement.event.8";
         case 9:
            return "srparasites.dislodgement.event.9";
         case 10:
            return "srparasites.dislodgement.event.10";
         case 11:
            return "srparasites.dislodgement.event.11";
         case 12:
            return "srparasites.dislodgement.event.12";
         case 13:
            return "srparasites.dislodgement.event.13";
         case 14:
            return "srparasites.dislodgement.event.14";
         case 15:
            return "srparasites.dislodgement.event.15";
         case 16:
            return "srparasites.dislodgement.event.16";
         case 17:
            return "srparasites.dislodgement.event.17";
         case 18:
            return "srparasites.dislodgement.event.18";
         case 19:
            return "srparasites.dislodgement.event.19";
         case 20:
            return "srparasites.dislodgement.event.20";
         case 21:
            return "srparasites.dislodgement.event.21";
         case 22:
            return "srparasites.dislodgement.event.22";
         case 25:
            return "srparasites.dislodgement.event.25";
      }
   }

   private static String formatMeaning(int event, String value) {
      String key = meaningKey(event);
      switch (event) {
         case 0:
         case 11:
         case 15:
         case 16:
         case 17:
         case 18:
         case 20:
            return I18n.get(key, new Object[0]);
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
         case 12:
         case 13:
         case 14:
         case 19:
         default:
            return I18n.get(key, new Object[]{value});
      }
   }

   private void drawCenteredNoShadow(String s, int x, int y, int color) {
      int w = this.font.width(s);
      this.font.draw(s, x - w / 2, y, color);
   }

   private void drawScaledStringNoShadow(String s, float x, float y, float scale, int color) {
      RenderSystem.pushMatrix();
      RenderSystem.translatef(x, y, 0.0F);
      RenderSystem.scalef(scale, scale, 1.0F);
      this.font.draw(s, 0, 0, color);
      RenderSystem.popMatrix();
   }

   private static String formatHMS(int secondsIn) {
      int s = Math.max(0, secondsIn);
      int h = s / 3600;
      int m = s % 3600 / 60;
      int sec = s % 60;
      return h > 0 ? String.format("%d:%02d:%02d", h, m, sec) : String.format("%d:%02d", m, sec);
   }

   private int getRemainingSeconds(int originalSeconds) {
      if (this.minecraft != null && this.minecraft.level != null) {
         long now = this.minecraft.level.getGameTime();
         long elapsedTicks = now - this.printWorldTicks;
         if (elapsedTicks < 0L) {
            elapsedTicks = 0L;
         }

         int elapsedSec = (int)(elapsedTicks / 20L);
         return originalSeconds - elapsedSec;
      } else {
         return originalSeconds;
      }
   }

   private String trimToWidth(String s, int maxW) {
      if (this.font.width(s) <= maxW) {
         return s;
      } else {
         String ell = "...";
         int ew = this.font.width(ell);

         String t;
         for(t = s; t.length() > 0 && this.font.width(t) + ew > maxW; t = t.substring(0, t.length() - 1)) {
         }

         return t + ell;
      }
   }

   private int getMaxScroll(int rowH) {
      int contentH = this.entries.size() * rowH;
      int rawMax = Math.max(0, contentH - this.listH);
      int snappedUp = (rawMax + rowH - 1) / rowH * rowH;
      return snappedUp;
   }

   private void clampScrollToGrid(int rowH) {
      int maxScroll = this.getMaxScroll(rowH);
      if (this.listScroll < 0) {
         this.listScroll = 0;
      }

      if (this.listScroll > maxScroll) {
         this.listScroll = maxScroll;
      }

      this.listScroll = this.listScroll / rowH * rowH;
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

   private static class Entry {
      final String dim;
      final int event;
      final String value;
      final int timeSec;

      Entry(String dim, int event, String value, int timeSec) {
         this.dim = dim;
         this.event = event;
         this.value = value;
         this.timeSec = timeSec;
      }
   }
}

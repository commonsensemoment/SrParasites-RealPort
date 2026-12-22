package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GuiVectorMapReport extends Screen {
   private static final int RANGE = 2500;
   private final ItemStack stack;
   private boolean isJumbled;
   private int cx;
   private int cz;
   private int vx;
   private int vz;
   private int radius;
   private int day;
   private int index;
   private int total;
   private int legendX;
   private int legendY;
   private int legendW;
   private int legendH;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int plotX;
   private int plotY;
   private int plotSide;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int listScroll;
   private int selected;
   private float uiScale = 1.0F;
   private int screenPanelX;
   private int screenPanelY;
   private int screenPanelW;
   private int screenPanelH;
   private static final ResourceLocation TEX_ORIGIN = new ResourceLocation("srparasites", "textures/gui/vector_origin.png");
   private static final ResourceLocation TEX_FAR = new ResourceLocation("srparasites", "textures/gui/vector_far.png");
   private static final ResourceLocation TEX_PINPOINT = new ResourceLocation("srparasites", "textures/gui/vector_pinpoint.png");
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/vector_gui.png");
   private static final int BG_W = 360;
   private static final int BG_H = 300;
   private final List<VectorEntry> vectors = new ArrayList();

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public GuiVectorMapReport(ItemStack stack) {
      this.stack = stack;
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      CompoundNBT tag = this.stack.getTag();
      if (tag == null) {
         tag = new CompoundNBT();
      }

      this.cx = tag.getInt("CenterX");
      this.cz = tag.getInt("CenterZ");
      this.vx = tag.getInt("VectorX");
      this.vz = tag.getInt("VectorZ");
      this.radius = Math.max(0, tag.getInt("Radius"));
      this.day = Math.max(0, tag.getInt("Day"));
      this.index = Math.max(1, tag.getInt("Index"));
      this.total = Math.max(1, tag.getInt("Total"));
      this.vectors.clear();
      if (tag.contains("Vectors", 9)) {
         ListNBT list = tag.getList("Vectors", 10);

         for(int i = 0; i < list.size(); ++i) {
            CompoundNBT c = list.getCompound(i);
            int lvx = c.getInt("VectorX");
            int lvz = c.getInt("VectorZ");
            int lr = Math.max(0, c.getInt("Radius"));
            int lday = Math.max(0, c.getInt("Day"));
            this.vectors.add(new VectorEntry(lvx, lvz, lr, lday));
         }
      }

      if (this.vectors.isEmpty()) {
         this.vectors.add(new VectorEntry(this.vx, this.vz, this.radius, this.day));
      }

      this.fillHealthFromWorldData();
      this.total = Math.max(1, this.vectors.size());
      this.selected = MathHelper.clamp(this.index - 1, 0, this.total - 1);
      VectorEntry sel = (VectorEntry)this.vectors.get(this.selected);
      this.vx = sel.vx;
      this.vz = sel.vz;
      this.radius = sel.r;
      this.day = sel.day;
      int maxW = this.width - 24;
      int maxH = this.height - 24;
      float s = Math.min((float)maxW / 360.0F, (float)maxH / 300.0F);
      this.uiScale = Math.min(1.0F, s);
      this.uiScale = Math.max(0.25F, this.uiScale);
      this.screenPanelW = Math.round(360.0F * this.uiScale);
      this.screenPanelH = Math.round(300.0F * this.uiScale);
      this.screenPanelX = (this.width - this.screenPanelW) / 2;
      this.screenPanelY = (this.height - this.screenPanelH) / 2;
      if (this.screenPanelX < 0) {
         this.screenPanelX = 0;
      }

      if (this.screenPanelY < 0) {
         this.screenPanelY = 0;
      }

      this.panelX = 0;
      this.panelY = 0;
      this.panelW = 360;
      this.panelH = 300;
      int pad = 14;
      int top = this.panelY + 40;
      int bottom = this.panelY + this.panelH - 44;
      int availH = bottom - top;
      this.listX = this.panelX + 10;
      this.listW = 120;
      this.listW -= Math.max(1, this.listW / 16);
      int gutter = 40;
      int plotLeft = this.listX + this.listW + gutter;
      int plotRight = this.panelX + this.panelW - pad;
      int availW = plotRight - plotLeft;
      this.plotSide = Math.min(availW, availH);
      this.plotX = plotLeft;
      this.plotY = top + (availH - this.plotSide) / 2;
      this.listY = this.plotY;
      this.listH = this.plotSide;
      float legendScale = 0.72F;
      int lineStep = 9;
      int lines = 3;
      int unscaledTextH = lineStep * lines;
      int unscaledPadTop = 2;
      int unscaledPadBottom = 3;
      int unscaledBoxH = unscaledPadTop + unscaledTextH + unscaledPadBottom;
      this.legendH = (int)Math.ceil((double)((float)unscaledBoxH * legendScale)) + 2;
      int legendGap = 6;
      this.listH = Math.max(40, this.listH - (legendGap + this.legendH));
      this.legendX = this.listX;
      this.legendW = this.listW;
      this.legendY = this.listY + this.listH + legendGap;
      this.listScroll = 0;
      this.buttons.clear();
      GuiButtonNoShadow done = new GuiButtonNoShadow(0, this.screenPanelX + this.screenPanelW - 4 - 80, this.screenPanelY + this.screenPanelH - 24, 80, 20, this.distort(I18n.get("gui.done", new Object[0])));
      done.active = true;
      this.buttons.add(done);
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

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dwheel = Mouse.getEventDWheel();
      if (dwheel != 0) {
         int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
         int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
         int dx = this.toDesignX(mx);
         int dy = this.toDesignY(my);
         if (this.isInList(dx, dy)) {
            int rowH = 32;
            int contentH = this.vectors.size() * rowH;
            int maxScroll = Math.max(0, contentH - this.listH);
            if (dwheel < 0) {
               this.listScroll = Math.min(maxScroll, this.listScroll + rowH);
            } else {
               this.listScroll = Math.max(0, this.listScroll - rowH);
            }
         }
      }

   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      int dx = this.toDesignX(mouseX);
      int dy = this.toDesignY(mouseY);
      if (mouseButton == 0 && this.isInList(dx, dy)) {
         int rowH = 32;
         int relY = dy - this.listY + this.listScroll;
         int idx = relY / rowH;
         if (idx >= 0 && idx < this.vectors.size()) {
            this.selected = idx;
            this.index = this.selected + 1;
            VectorEntry sel = (VectorEntry)this.vectors.get(this.selected);
            this.vx = sel.vx;
            this.vz = sel.vz;
            this.radius = sel.r;
            this.day = sel.day;
         }
      }

      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   private boolean isInList(int mouseX, int mouseY) {
      return mouseX >= this.listX && mouseX < this.listX + this.listW && mouseY >= this.listY && mouseY < this.listY + this.listH;
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      boolean wasJumbled = this.isJumbled;
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      if (wasJumbled != this.isJumbled && !this.buttons.isEmpty()) {
         ((Button)this.buttons.get(0)).getMessage() = this.distort(I18n.get("gui.done", new Object[0]));
      }

      fill(0, 0, this.width, this.height, 1711276032);
      RenderSystem.pushMatrix();
      RenderSystem.translatef((float)this.screenPanelX, (float)this.screenPanelY, 0.0F);
      RenderSystem.scalef(this.uiScale, this.uiScale, 1.0F);
      this.drawPanelBackgroundDesign();
      String title = this.distort(I18n.get("gui.srparasites.vector_map.title", new Object[0]));
      String headerLine = this.distort(I18n.get("gui.srparasites.vector_map.day", new Object[]{this.day}) + "  " + I18n.get("gui.srparasites.vector_map.page", new Object[]{this.index, this.total}));
      this.drawCenteredNoShadow(title, this.panelX + this.panelW / 2, this.panelY + 8, -15658735);
      this.drawCenteredNoShadow(headerLine, this.panelX + this.panelW / 2, this.panelY + 20, -12303292);
      fill(this.plotX, this.plotY, this.plotX + this.plotSide, this.plotY + this.plotSide, -526345);
      float pxPerBlock = (float)this.plotSide / 2.0F / 2500.0F;
      int centerPx = this.plotX + this.plotSide / 2;
      int centerPy = this.plotY + this.plotSide / 2;
      this.drawGridAndTicks(pxPerBlock);
      int red = -811901;
      this.beginPlotScissor();

      for(int i = 0; i < this.vectors.size(); ++i) {
         VectorEntry ve = (VectorEntry)this.vectors.get(i);
         int dx = ve.vx - this.cx;
         int dz = ve.vz - this.cz;
         float rawVecPx = (float)centerPx + (float)dx * pxPerBlock;
         float rawVecPy = (float)centerPy + (float)dz * pxPerBlock;
         boolean inRange = (long)dx * (long)dx + (long)dz * (long)dz <= 6250000L;
         float vecPx = rawVecPx;
         float vecPy = rawVecPy;
         if (!inRange) {
            float farOuterR = 4.5F;
            float pad = farOuterR + 1.0F;
            vecPx = MathHelper.clamp(rawVecPx, (float)this.plotX + pad, (float)(this.plotX + this.plotSide) - pad);
            vecPy = MathHelper.clamp(rawVecPy, (float)this.plotY + pad, (float)(this.plotY + this.plotSide) - pad);
         }

         if (inRange) {
            if (!this.isJumbled) {
               float rPx = (float)ve.r * pxPerBlock;
               float ringR = MathHelper.clamp(rPx, 4.0F, (float)this.plotSide / 2.0F - 2.0F);
               this.drawRing(vecPx, vecPy, ringR, 2.0F, red, 80);
            }
         } else {
            int x = (int)vecPx;
            int y = (int)vecPy;
            fill(x - 3, y - 3, x + 3, y + 3, -13312);
         }
      }

      this.endPlotScissor();

      for(int i = 0; i < this.vectors.size(); ++i) {
         VectorEntry ve = (VectorEntry)this.vectors.get(i);
         int dx = ve.vx - this.cx;
         int dz = ve.vz - this.cz;
         float rawVecPx = (float)centerPx + (float)dx * pxPerBlock;
         float rawVecPy = (float)centerPy + (float)dz * pxPerBlock;
         boolean inRange = (long)dx * (long)dx + (long)dz * (long)dz <= 6250000L;
         float vecPx = rawVecPx;
         float vecPy = rawVecPy;
         if (!inRange) {
            float farOuterR = 4.5F;
            float pad = farOuterR + 1.0F;
            vecPx = MathHelper.clamp(rawVecPx, (float)this.plotX + pad, (float)(this.plotX + this.plotSide) - pad);
            vecPy = MathHelper.clamp(rawVecPy, (float)this.plotY + pad, (float)(this.plotY + this.plotSide) - pad);
         }

         float ringR = 0.0F;
         if (inRange && !this.isJumbled) {
            float rPx = (float)ve.r * pxPerBlock;
            ringR = MathHelper.clamp(rPx, 4.0F, (float)this.plotSide / 2.0F - 2.0F);
         }

         String n = String.valueOf(i + 1);
         int nw = this.font.width(n);
         int nx = (int)(vecPx - (float)nw / 2.0F);
         int ny = (int)(inRange ? vecPy - ringR - 10.0F : vecPy - 12.0F);
         nx = MathHelper.clamp(nx, this.plotX + 2, this.plotX + this.plotSide - 2 - nw);
         ny = MathHelper.clamp(ny, this.plotY + 2, this.plotY + this.plotSide - 10);
         this.font.draw(n, nx, ny, -15658735);
      }

      this.drawVectorInfoBlock();
      this.drawLegendText();
      this.drawOriginMarker(centerPx, centerPy);
      String rangeStr = this.distort(I18n.get("gui.srparasites.vector_map.range", new Object[]{5000, 5000}));
      int rsW = this.font.width(rangeStr);
      this.font.draw(rangeStr, this.panelX + this.panelW / 2 - rsW / 2, this.panelY + 30, -12303292);
      RenderSystem.popMatrix();
      super.render(mouseX, mouseY, partialTicks);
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

   private void drawVectorInfoBlock() {
      GL11.glDisable(3089);
      int x0 = this.listX;
      int y0 = this.panelY + 40;
      int vy = 0;
      String l1 = this.distort(I18n.get("gui.srparasites.vector_map.vectors", new Object[0]));
      float s = 0.85F;
      this.drawScaledStringNoShadow(l1, (float)x0, (float)y0, s, -15658735);
      fill(this.listX - 1, this.listY - 1, this.listX + this.listW + 1, this.listY + this.listH + 1, 855638016);
      fill(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, 1157627903);
      RenderSystem.enableTexture();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      int rowH = 32;
      int y = this.listY - this.listScroll;
      RenderSystem.disableLighting();
      RenderSystem.disableDepthTest();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      RenderSystem.enableTexture();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

      for(int i = 0; i < this.vectors.size(); ++i) {
         VectorEntry ve = (VectorEntry)this.vectors.get(i);
         int ry = y + i * rowH;
         if (ry + rowH >= this.listY && ry <= this.listY + this.listH) {
            int bg = i == this.selected ? 570425344 : 167772160;
            fill(this.listX, ry, this.listX + this.listW, ry + rowH, bg);
            String aPlain = I18n.get("gui.srparasites.vector_map.entry.xyz", new Object[]{i + 1, ve.vx, vy, ve.vz});
            String bPlain = I18n.get("gui.srparasites.vector_map.entry.size", new Object[]{ve.r});
            String cPlain = I18n.get("gui.srparasites.vector_map.entry.hp", new Object[]{ve.hp >= 0 ? ve.hp : "?"});
            int maxW = (int)((float)(this.listW - 6) / s);
            aPlain = this.trimToWidth(aPlain, maxW);
            bPlain = this.trimToWidth(bPlain, maxW);
            cPlain = this.trimToWidth(cPlain, maxW);
            String a = this.distort(aPlain);
            String b = this.distort(bPlain);
            String c = this.distort(cPlain);
            RenderSystem.enableTexture();
            this.drawScaledStringNoShadow(a, (float)(this.listX + 3), (float)(ry + 3), s, -15658735);
            this.drawScaledStringNoShadow(b, (float)(this.listX + 3), (float)(ry + 13), s, -14540254);
            this.drawScaledStringNoShadow(c, (float)(this.listX + 3), (float)(ry + 23), s, -14540254);
         }
      }

      RenderSystem.enableDepthTest();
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

   private void drawLegendText() {
      float s = 0.72F;
      String dims = "5000 x 5000";
      String t1 = I18n.get("gui.srparasites.vector_map.legend.line1", new Object[0]);
      String t2 = I18n.get("gui.srparasites.vector_map.legend.line2", new Object[]{dims});
      String t3 = I18n.get("gui.srparasites.vector_map.legend.line3", new Object[0]);
      int wrapW = (int)((float)(this.legendW - 6) / s);
      List<String> lines = new ArrayList();

      for(String line : this.font.split(t1, wrapW)) {
         lines.add(this.distort(line));
      }

      for(String line : this.font.split(t2, wrapW)) {
         lines.add(this.distort(line));
      }

      for(String line : this.font.split(t3, wrapW)) {
         lines.add(this.distort(line));
      }

      int lineStep = 9;
      int padTop = 2;
      int padBottom = 3;
      int fontH = this.font.lineHeight;
      int contentH = padTop + lines.size() * lineStep + fontH + padBottom;
      int dynLegendH = (int)Math.ceil((double)((float)contentH * s)) + 2;
      int doneTop = this.panelY + this.panelH - 24;
      int maxY = doneTop - dynLegendH - 2;
      int y = this.legendY;
      if (y > maxY) {
         y = maxY;
      }

      fill(this.legendX - 1, y - 1, this.legendX + this.legendW + 1, y + dynLegendH + 1, 855638016);
      fill(this.legendX, y, this.legendX + this.legendW, y + dynLegendH, 1157627903);
      int y0 = y + padTop;

      for(int i = 0; i < lines.size(); ++i) {
         this.drawScaledStringNoShadow((String)lines.get(i), (float)(this.legendX + 3), (float)(y0 + i * lineStep), s, -14540254);
      }

   }

   private void drawGridAndTicks(float pxPerBlock) {
      int centerPx = this.plotX + this.plotSide / 2;
      int centerPy = this.plotY + this.plotSide / 2;
      int gridColor = 570425344;
      int axisColor = -2013265920;
      int labelColor = -15066598;
      int step = 500;
      if (this.plotSide >= 280) {
         step = 1000;
      }

      fill(centerPx, this.plotY, centerPx + 1, this.plotY + this.plotSide, axisColor);
      fill(this.plotX, centerPy, this.plotX + this.plotSide, centerPy + 1, axisColor);
      int xLabelY = this.plotY + this.plotSide + 4;
      float labelScale = 0.75F;

      for(int v = -2500; v <= 2500; v += step) {
         int gx = centerPx + Math.round((float)v * pxPerBlock);
         int gy = centerPy + Math.round((float)v * pxPerBlock);
         if (v != 0) {
            fill(gx, this.plotY, gx + 1, this.plotY + this.plotSide, gridColor);
            fill(this.plotX, gy, this.plotX + this.plotSide, gy + 1, gridColor);
         }

         boolean alt = (v / step & 1) != 0;
         String sxw = String.valueOf(this.cx + v);
         int sx = gx - (int)((float)this.font.width(sxw) * labelScale) / 2;
         int sy = xLabelY + (alt ? 9 : 0);
         this.drawScaledStringNoShadow(sxw, (float)sx, (float)sy, labelScale, labelColor);
         String syw = String.valueOf(this.cz + v);
         int w = (int)((float)this.font.width(syw) * labelScale);
         int gapFromPlot = 4;
         int xs = this.plotX - gapFromPlot - w;
         int ys = gy - 4 + (alt ? 4 : 0);
         this.drawScaledStringNoShadow(syw, (float)xs, (float)ys, labelScale, labelColor);
      }

   }

   private void drawSpriteCentered(ResourceLocation tex, float cx, float cy, int w, int h) {
      this.minecraft.getInstance().bind(tex);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      int x = Math.round(cx - (float)w / 2.0F);
      int y = Math.round(cy - (float)h / 2.0F);
      blit(x, y, 0.0F, 0.0F, w, h, (float)w, (float)h);
      RenderSystem.disableBlend();
   }

   private void drawFilledCircle(float cx, float cy, float r, int color, int segments) {
      segments = Math.max(12, segments);
      float a = (float)(color >>> 24 & 255) / 255.0F;
      float rr = (float)(color >>> 16 & 255) / 255.0F;
      float gg = (float)(color >>> 8 & 255) / 255.0F;
      float bb = (float)(color & 255) / 255.0F;
      RenderSystem.disableTexture();
      RenderSystem.disableDepthTest();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      Tessellator tess = Tessellator.last();
      BufferBuilder buf = tess.getBuilder();
      buf.begin(6, DefaultVertexFormats.POSITION_COLOR);
      buf.vertex((double)cx, (double)cy, (double)0.0F).color(rr, gg, bb, a).endVertex();

      for(int i = 0; i <= segments; ++i) {
         double ang = (Math.PI * 2D) * ((double)i / (double)segments);
         double x = (double)cx + Math.cos(ang) * (double)r;
         double y = (double)cy + Math.sin(ang) * (double)r;
         buf.vertex(x, y, (double)0.0F).color(rr, gg, bb, a).endVertex();
      }

      tess.end();
      RenderSystem.disableBlend();
      RenderSystem.enableTexture();
      RenderSystem.enableDepthTest();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void drawRing(float cx, float cy, float rOuter, float thickness, int color, int segments) {
      segments = Math.max(16, segments);
      thickness = Math.max(1.0F, thickness);
      float rInner = Math.max(0.0F, rOuter - thickness);
      float a = (float)(color >>> 24 & 255) / 255.0F;
      float rr = (float)(color >>> 16 & 255) / 255.0F;
      float gg = (float)(color >>> 8 & 255) / 255.0F;
      float bb = (float)(color & 255) / 255.0F;
      RenderSystem.disableTexture();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      RenderSystem.disableAlphaTest();
      RenderSystem.color4f(rr, gg, bb, a);
      GL11.glBegin(5);

      for(int i = 0; i <= segments; ++i) {
         double ang = (Math.PI * 2D) * ((double)i / (double)segments);
         float ca = (float)Math.cos(ang);
         float sa = (float)Math.sin(ang);
         GL11.glVertex2f(cx + ca * rOuter, cy + sa * rOuter);
         GL11.glVertex2f(cx + ca * rInner, cy + sa * rInner);
      }

      GL11.glEnd();
      RenderSystem.enableAlphaTest();
      RenderSystem.enableTexture();
   }

   private void drawOriginMarker(int centerPx, int centerPy) {
      this.drawSpriteCentered(TEX_ORIGIN, (float)centerPx + 0.5F, (float)centerPy + 0.5F, 9, 9);
   }

   private void fillHealthFromWorldData() {
      try {
         MinecraftServer srv = this.minecraft.func_71401_C();
         if (srv == null) {
            return;
         }

         World world = srv.func_71218_a(this.minecraft.player.field_71093_bK);
         if (world == null) {
            return;
         }

         SRPWorldData data = SRPWorldData.get(world);
         ArrayList<Integer> xs = data.getorigins("x");
         ArrayList<Integer> zs = data.getorigins("z");
         ArrayList<Integer> hs = data.getorigins("h");

         for(VectorEntry ve : this.vectors) {
            for(int i = 0; i < xs.size() && i < zs.size() && i < hs.size(); ++i) {
               if ((Integer)xs.get(i) == ve.vx && (Integer)zs.get(i) == ve.vz) {
                  ve.hp = (Integer)hs.get(i);
                  break;
               }
            }
         }
      } catch (Throwable var10) {
      }

   }

   private void drawPanelBackgroundDesign() {
      this.minecraft.getInstance().bind(TEX_BG);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 771);
      blit(this.panelX, this.panelY, 0.0F, 0.0F, 360, 300, 360, 300, 360.0F, 300.0F);
      RenderSystem.disableBlend();
   }

   private void beginPlotScissor() {
      int fbW = this.minecraft.func_147110_a().field_147621_c;
      int fbH = this.minecraft.func_147110_a().field_147618_d;
      float xRatio = (float)fbW / (float)this.width;
      float yRatio = (float)fbH / (float)this.height;
      float guiX0 = (float)this.screenPanelX + (float)this.plotX * this.uiScale;
      float guiY0 = (float)this.screenPanelY + (float)this.plotY * this.uiScale;
      float guiW = (float)this.plotSide * this.uiScale;
      float guiH = (float)this.plotSide * this.uiScale;
      int scX = (int)Math.floor((double)(guiX0 * xRatio));
      int scW = (int)Math.ceil((double)(guiW * xRatio));
      int scYTop = (int)Math.floor((double)(guiY0 * yRatio));
      int scH = (int)Math.ceil((double)(guiH * yRatio));
      int scY = fbH - (scYTop + scH);
      int padX = (int)Math.ceil((double)(1.0F * xRatio));
      int padY = (int)Math.ceil((double)(1.0F * yRatio));
      scX -= padX;
      scY -= padY;
      scW += padX * 2;
      scH += padY * 2;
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

   }

   private void endPlotScissor() {
      GL11.glDisable(3089);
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

   private static class VectorEntry {
      final int vx;
      final int vz;
      final int r;
      final int day;
      int hp = -1;

      VectorEntry(int vx, int vz, int r, int day) {
         this.vx = vx;
         this.vz = vz;
         this.r = r;
         this.day = day;
      }
   }
}

package com.example.scapeandrunparasites.bestiary.client.gui;

import com.example.scapeandrunparasites.bestiary.systems.SRPSystemsRegistry;
import com.example.scapeandrunparasites.bestiary.systems.SystemEntry;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class SystemsPage extends Screen {
   private static final int LIST_X = 14;
   private static final int LIST_Y = 32;
   private static final int LIST_W = 130;
   private static final int LIST_H = 180;
   private static final int DETAIL_X = 156;
   private static final int DETAIL_Y = 32;
   private static final int DETAIL_W = 220;
   private static final int DETAIL_H = 180;
   private static final int ROW_H = 14;
   private static final int BTN_H = 14;
   private static final int DETAIL_PAD = 8;
   private static final int DETAIL_SCROLLBAR_W = 8;
   private static final int DETAIL_SCROLLBAR_GAP = 4;
   private static final int DETAIL_LINE_H = 10;
   private static final int DETAIL_MIN_THUMB_H = 12;
   private static final int LIST_SCROLLBAR_W = 6;
   private static final int LIST_SCROLLBAR_GAP = 6;
   private static final int LIST_SCROLLBAR_X = 2;
   private static final int LIST_SCROLLBAR_Y = 32;
   private static final int LIST_SCROLLBAR_H = 180;
   private static final int LIST_MIN_THUMB_H = 18;
   private final PlayerEntity player;
   private final Screen parent;
   private final List<SystemEntry> entries = new ArrayList();
   private GearBackground gearBackground;
   private int selectedIndex = -1;
   private boolean isJumbled;
   private int listScrollPx = 0;
   private int detailScrollPx = 0;
   private boolean draggingListScrollbar = false;
   private int listDragGrabOffset = 0;
   private boolean draggingDetailScrollbar = false;
   private int detailDragGrabOffset = 0;
   private static final ResourceLocation JUMBLED_ICON = new ResourceLocation("srparasites", "textures/gui/question_mark_small.png");

   public SystemsPage(PlayerEntity player, Screen parent) {
      this.player = player;
      this.parent = parent;
   }

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public void init() {
      super.init();
      if (this.gearBackground == null) {
         this.gearBackground = new GearBackground(this.minecraft);
      }

      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.buttons.clear();
      this.buttons.add(new Button(1, 10, 10, 60, 20, this.distort("< " + I18n.get("bestiary.systems.home", new Object[0]))));
      this.rebuildEntries();
      this.rebuildListButtons();
   }

   private void rebuildEntries() {
      this.entries.clear();
      this.entries.addAll(SRPSystemsRegistry.all());
      if (this.selectedIndex >= this.entries.size()) {
         this.selectedIndex = this.entries.isEmpty() ? -1 : 0;
      }

      if (this.selectedIndex < 0 && !this.entries.isEmpty()) {
         this.selectedIndex = 0;
      }

      this.detailScrollPx = 0;
      this.draggingDetailScrollbar = false;
   }

   private int visibleRows() {
      return 12;
   }

   private void rebuildListButtons() {
      this.buttons.removeIf((b) -> b.field_146127_k >= 200 && b.field_146127_k < 2000);
      int firstRow = this.listScrollPx / 14;
      int maxRows = this.visibleRows();

      for(int i = 0; i < maxRows; ++i) {
         int idx = firstRow + i;
         if (idx >= this.entries.size()) {
            break;
         }

         int y = 32 + i * 14;
         this.buttons.add(new Button(200 + idx, 16, y, 126, 14, ""));
      }

   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 1) {
         this.minecraft.setScreen(this.parent);
      } else {
         if (button.field_146127_k >= 200 && button.field_146127_k < 2000) {
            int idx = button.field_146127_k - 200;
            if (idx >= 0 && idx < this.entries.size()) {
               this.selectedIndex = idx;
               this.detailScrollPx = 0;
               this.draggingDetailScrollbar = false;
            }
         }

      }
   }

   private boolean isMouseOver(int x1, int y1, int x2, int y2, int mx, int my) {
      return mx >= x1 && mx < x2 && my >= y1 && my < y2;
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dwheel = Mouse.getEventDWheel();
      if (dwheel != 0) {
         int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
         int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
         boolean overList = this.isMouseOver(14, 32, 144, 212, mx, my);
         boolean overDetailText = this.isMouseOver(this.getDetailTextX(), this.getDetailTextY(), this.getDetailTextX() + this.getDetailTextW(), this.getDetailTextY() + this.getDetailTextH(), mx, my);
         boolean overDetailScrollbar = this.isMouseOver(this.getDetailScrollbarX(), this.getDetailScrollbarY(), this.getDetailScrollbarX() + 8, this.getDetailScrollbarY() + this.getDetailScrollbarH(), mx, my);
         int dir = dwheel > 0 ? -1 : 1;
         if (!overDetailText && !overDetailScrollbar) {
            if (overList) {
               this.scrollList(dir);
            } else {
               this.scrollList(dir);
            }
         } else {
            this.scrollDetail(dir);
         }

      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (mouseButton == 0 && this.hasScrollableList() && this.isMouseOverListScrollbar(mouseX, mouseY)) {
         int thumbY = this.getListScrollbarThumbY();
         int thumbH = this.getListScrollbarThumbH();
         if (mouseY >= thumbY && mouseY < thumbY + thumbH) {
            this.draggingListScrollbar = true;
            this.listDragGrabOffset = mouseY - thumbY;
         } else {
            int newThumbTop = mouseY - thumbH / 2;
            this.setListScrollFromThumbTop(newThumbTop);
            this.draggingListScrollbar = true;
            this.listDragGrabOffset = thumbH / 2;
         }
      } else if (mouseButton == 0 && this.hasScrollableDetail() && this.isMouseOver(this.getDetailScrollbarX(), this.getDetailScrollbarY(), this.getDetailScrollbarX() + 8, this.getDetailScrollbarY() + this.getDetailScrollbarH(), mouseX, mouseY)) {
         int thumbY = this.getDetailScrollbarThumbY();
         int thumbH = this.getDetailScrollbarThumbH();
         if (mouseY >= thumbY && mouseY < thumbY + thumbH) {
            this.draggingDetailScrollbar = true;
            this.detailDragGrabOffset = mouseY - thumbY;
         } else {
            int newThumbTop = mouseY - thumbH / 2;
            this.setDetailScrollFromThumbTop(newThumbTop);
            this.draggingDetailScrollbar = true;
            this.detailDragGrabOffset = thumbH / 2;
         }
      } else {
         super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   protected void func_146286_b(int mouseX, int mouseY, int state) {
      this.draggingListScrollbar = false;
      this.draggingDetailScrollbar = false;
      super.func_146286_b(mouseX, mouseY, state);
   }

   protected void func_146273_a(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.func_146273_a(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      if (this.draggingDetailScrollbar && this.hasScrollableDetail()) {
         int newThumbTop = mouseY - this.detailDragGrabOffset;
         this.setDetailScrollFromThumbTop(newThumbTop);
      }

      if (this.draggingListScrollbar && this.hasScrollableList()) {
         int newThumbTop = mouseY - this.listDragGrabOffset;
         this.setListScrollFromThumbTop(newThumbTop);
      }

   }

   private void scrollList(int dir) {
      int maxScroll = Math.max(0, this.entries.size() * 14 - 180);
      this.listScrollPx = Math.max(0, Math.min(maxScroll, this.listScrollPx + dir * 14));
      this.rebuildListButtons();
   }

   private void scrollDetail(int dir) {
      int maxScroll = this.getDetailMaxScrollPx();
      this.detailScrollPx = Math.max(0, Math.min(maxScroll, this.detailScrollPx + dir * 10));
   }

   private int getDetailTextX() {
      return 164;
   }

   private int getDetailTextY() {
      return 68;
   }

   private int getDetailTextW() {
      return 192;
   }

   private int getDetailTextH() {
      return 136;
   }

   private int getDetailScrollbarX() {
      return 360;
   }

   private int getDetailScrollbarY() {
      return this.getDetailTextY();
   }

   private int getDetailScrollbarH() {
      return this.getDetailTextH();
   }

   private List<String> getDetailWrappedLines() {
      List<String> lines = new ArrayList();
      if (this.selectedIndex >= 0 && this.selectedIndex < this.entries.size()) {
         SystemEntry e = (SystemEntry)this.entries.get(this.selectedIndex);
         if (I18n.exists(e.descKey())) {
            String desc = this.distort(I18n.get(e.descKey(), new Object[0]));
            lines.addAll(this.font.split(desc, this.getDetailTextW()));
         } else {
            lines.add(this.distort(I18n.get("bestiary.systems.missing_desc", new Object[0])));
         }

         return lines;
      } else {
         return lines;
      }
   }

   private int getDetailContentHeightPx() {
      return this.getDetailWrappedLines().size() * 10;
   }

   private int getDetailViewportHeightPx() {
      return this.getDetailTextH();
   }

   private int getDetailMaxScrollPx() {
      return Math.max(0, this.getDetailContentHeightPx() - this.getDetailViewportHeightPx());
   }

   private boolean hasScrollableDetail() {
      return this.getDetailMaxScrollPx() > 0;
   }

   private int getDetailScrollbarThumbH() {
      int contentH = this.getDetailContentHeightPx();
      int viewH = this.getDetailViewportHeightPx();
      int trackH = this.getDetailScrollbarH();
      if (contentH > 0 && contentH > viewH) {
         int thumbH = (int)((float)viewH / (float)contentH * (float)trackH);
         return MathHelper.clamp(thumbH, 12, trackH);
      } else {
         return trackH;
      }
   }

   private int getDetailScrollbarThumbY() {
      int trackY = this.getDetailScrollbarY();
      int trackH = this.getDetailScrollbarH();
      int thumbH = this.getDetailScrollbarThumbH();
      int maxScroll = this.getDetailMaxScrollPx();
      if (maxScroll <= 0) {
         return trackY;
      } else {
         int movable = trackH - thumbH;
         int thumbOffset = (int)((float)this.detailScrollPx / (float)maxScroll * (float)movable);
         return trackY + thumbOffset;
      }
   }

   private void setDetailScrollFromThumbTop(int thumbTop) {
      int trackY = this.getDetailScrollbarY();
      int trackH = this.getDetailScrollbarH();
      int thumbH = this.getDetailScrollbarThumbH();
      int movable = trackH - thumbH;
      int maxScroll = this.getDetailMaxScrollPx();
      if (movable > 0 && maxScroll > 0) {
         int clampedThumbTop = MathHelper.clamp(thumbTop, trackY, trackY + movable);
         float pct = (float)(clampedThumbTop - trackY) / (float)movable;
         this.detailScrollPx = MathHelper.clamp((int)(pct * (float)maxScroll), 0, maxScroll);
      } else {
         this.detailScrollPx = 0;
      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.gearBackground != null) {
         this.gearBackground.render(partialTicks, this.isJumbled);
      } else {
         this.renderBackground();
      }

      String title = this.distort(I18n.get("bestiary.systems.title", new Object[0]));
      this.drawCenteredString(this.font, title, this.width / 2, 12, 16777215);
      fill(12, 30, 146, 214, -1442840576);
      fill(14, 32, 144, 212, 1711276032);
      fill(1, 31, 9, 213, -1442840576);
      fill(2, 32, 8, 212, 1140850688);
      if (this.hasScrollableList()) {
         int thumbY = this.getListScrollbarThumbY();
         int thumbH = this.getListScrollbarThumbH();
         fill(2, thumbY, 8, thumbY + thumbH, this.draggingListScrollbar ? -861230422 : -1716868438);
         fill(3, thumbY + 1, 7, thumbY + thumbH - 1, -857874979);
      }

      fill(154, 30, 378, 214, -1442840576);
      fill(156, 32, 376, 212, 1711276032);
      if (this.entries.isEmpty()) {
         this.drawString(this.font, this.distort(I18n.get("bestiary.systems.none", new Object[0])), 20, 38, 16777215);
         super.render(mouseX, mouseY, partialTicks);
      } else {
         if (this.selectedIndex >= 0 && this.selectedIndex < this.entries.size()) {
            int firstRow = this.listScrollPx / 14;
            int rel = this.selectedIndex - firstRow;
            if (rel >= 0 && rel < this.visibleRows()) {
               int y0 = 32 + rel * 14;
               fill(14, y0, 144, y0 + 14, 872415231);
            }
         }

         super.render(mouseX, mouseY, partialTicks);
         this.enableScissor(16, 34, 126, 176);
         int firstRow = this.listScrollPx / 14;
         int maxRows = this.visibleRows();

         for(int i = 0; i < maxRows; ++i) {
            int idx = firstRow + i;
            if (idx >= this.entries.size()) {
               break;
            }

            SystemEntry e = (SystemEntry)this.entries.get(idx);
            String label = this.distort(I18n.exists(e.nameKey()) ? I18n.get(e.nameKey(), new Object[0]) : e.id);
            int centerX = 79;
            int yText = 32 + i * 14 + 3;
            int maxTextWidth = 118;
            this.drawScaledStringCentered(label, centerX, yText, maxTextWidth, 16777215);
         }

         this.disableScissor();
         if (this.selectedIndex >= 0 && this.selectedIndex < this.entries.size()) {
            SystemEntry e = (SystemEntry)this.entries.get(this.selectedIndex);
            int x = 164;
            int y = 40;
            String name = this.distort(I18n.exists(e.nameKey()) ? I18n.get(e.nameKey(), new Object[0]) : e.id);
            this.drawString(this.font, name, x, y, 16777215);
            y += 14;
            this.drawString(this.font, this.distort(I18n.get("bestiary.systems.id", new Object[0]) + ": " + e.id), x, y, 16777215);
            fill(this.getDetailTextX() - 2, this.getDetailTextY() - 2, this.getDetailTextX() + this.getDetailTextW() + 2, this.getDetailTextY() + this.getDetailTextH() + 2, 855638016);
            List<String> lines = this.getDetailWrappedLines();
            this.enableScissor(this.getDetailTextX(), this.getDetailTextY(), this.getDetailTextW(), this.getDetailTextH());
            int yDraw = this.getDetailTextY() - this.detailScrollPx;

            for(String line : lines) {
               if (yDraw > this.getDetailTextY() + this.getDetailTextH()) {
                  break;
               }

               if (yDraw + 10 >= this.getDetailTextY()) {
                  this.drawString(this.font, line, this.getDetailTextX(), yDraw, 16777215);
               }

               yDraw += 10;
            }

            this.disableScissor();
            int trackX = this.getDetailScrollbarX();
            int trackY = this.getDetailScrollbarY();
            int trackH = this.getDetailScrollbarH();
            fill(trackX, trackY, trackX + 8, trackY + trackH, 570425344);
            int thumbY = this.getDetailScrollbarThumbY();
            int thumbH = this.getDetailScrollbarThumbH();
            int thumbColor = this.hasScrollableDetail() ? (this.draggingDetailScrollbar ? -861230422 : -863467384) : 1715749956;
            fill(trackX, thumbY, trackX + 8, thumbY + thumbH, thumbColor);
            this.drawSystemIconTopRight(e, 370, 38, 24);
         }

      }
   }

   private void drawSystemIconTopRight(SystemEntry e, int rightX, int topY, int sizePx) {
      if (e != null) {
         Minecraft mc = Minecraft.getInstance();
         ResourceLocation tex = this.isJumbled ? JUMBLED_ICON : e.icon;
         if (tex != null) {
            float timeSec = (float)net.minecraft.util.Util.getMillis() / 1000.0F;
            float maxTiltDeg = 6.0F;
            float speedHz = 0.2F;
            float angle = MathHelper.sin(timeSec * ((float)Math.PI * 2F) * speedHz) * maxTiltDeg;
            int x = rightX - sizePx;
            mc.getInstance().bind(tex);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.pushMatrix();
            RenderSystem.translatef((float)x + (float)sizePx / 2.0F, (float)topY + (float)sizePx / 2.0F, 0.0F);
            RenderSystem.rotatef(angle, 0.0F, 0.0F, 1.0F);
            RenderSystem.translatef((float)(-sizePx) / 2.0F, (float)(-sizePx) / 2.0F, 0.0F);
            blit(0, 0, 0.0F, 0.0F, sizePx, sizePx, (float)sizePx, (float)sizePx);
            RenderSystem.popMatrix();
            RenderSystem.disableBlend();
         }
      }
   }

   private void drawScaledStringCentered(String text, int centerX, int y, int maxWidth, int color) {
      int textWidth = this.font.width(text);
      float scale = 1.0F;
      if (textWidth > maxWidth) {
         scale = (float)maxWidth / (float)textWidth;
         scale = Math.max(scale, 0.65F);
      }

      RenderSystem.pushMatrix();
      RenderSystem.translatef((float)centerX, (float)y, 0.0F);
      RenderSystem.scalef(scale, scale, 1.0F);
      this.font.drawShadow(text, (float)(-this.font.width(text) / 2), 0.0F, color, false);
      RenderSystem.popMatrix();
   }

   private void enableScissor(int x, int y, int w, int h) {
      Minecraft mc = Minecraft.getInstance();
      MainWindow sr = mc.getWindow();
      int factor = sr.getGuiScale();
      int sx = x * factor;
      int sy = (this.height - (y + h)) * factor;
      int sw = w * factor;
      int sh = h * factor;
      GL11.glEnable(3089);
      GL11.glScissor(sx, sy, sw, sh);
   }

   private void disableScissor() {
      GL11.glDisable(3089);
   }

   private int getListMaxScrollPx() {
      return Math.max(0, this.entries.size() * 14 - 180);
   }

   private boolean hasScrollableList() {
      return this.getListMaxScrollPx() > 0;
   }

   private int getListScrollbarThumbH() {
      int contentH = Math.max(1, this.entries.size() * 14);
      int viewH = 180;
      int trackH = 180;
      if (contentH <= viewH) {
         return trackH;
      } else {
         int thumbH = (int)((float)viewH / (float)contentH * (float)trackH);
         return MathHelper.clamp(thumbH, 18, trackH);
      }
   }

   private int getListScrollbarThumbY() {
      int maxScroll = this.getListMaxScrollPx();
      if (maxScroll <= 0) {
         return 32;
      } else {
         int thumbH = this.getListScrollbarThumbH();
         int movable = 180 - thumbH;
         if (movable <= 0) {
            return 32;
         } else {
            int thumbOffset = (int)((float)this.listScrollPx / (float)maxScroll * (float)movable);
            return 32 + thumbOffset;
         }
      }
   }

   private boolean isMouseOverListScrollbar(int mouseX, int mouseY) {
      return mouseX >= 2 && mouseX < 8 && mouseY >= 32 && mouseY < 212;
   }

   private void setListScrollFromThumbTop(int thumbTop) {
      int maxScroll = this.getListMaxScrollPx();
      int thumbH = this.getListScrollbarThumbH();
      int movable = 180 - thumbH;
      if (maxScroll > 0 && movable > 0) {
         int clampedThumbTop = MathHelper.clamp(thumbTop, 32, 32 + movable);
         float pct = (float)(clampedThumbTop - 32) / (float)movable;
         this.listScrollPx = MathHelper.clamp((int)(pct * (float)maxScroll), 0, maxScroll);
         this.rebuildListButtons();
      } else {
         this.listScrollPx = 0;
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}

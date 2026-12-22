package com.example.scapeandrunparasites.bestiary.client.gui;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.effects.SRPStatusEffectRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StatusEffectsPage extends Screen {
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
   private static final int SCROLLBAR_W = 6;
   private static final int SCROLLBAR_GAP = 6;
   private static final int SCROLLBAR_X = 2;
   private static final int SCROLLBAR_Y = 32;
   private static final int SCROLLBAR_H = 180;
   private static final int MIN_THUMB_H = 18;
   private static final int DETAIL_PAD = 8;
   private static final int DETAIL_SCROLLBAR_W = 8;
   private static final int DETAIL_SCROLLBAR_GAP = 4;
   private static final int DETAIL_LINE_H = 10;
   private static final int DETAIL_MIN_THUMB_H = 12;
   private static final ResourceLocation POTION_TEX = new ResourceLocation("minecraft", "textures/gui/container/inventory.png");
   private final PlayerEntity player;
   private final Screen parent;
   private final List<SRPStatusEffectRegistry.Entry> discovered = new ArrayList();
   private int selectedIndex = -1;
   private int scroll = 0;
   private int detailScrollPx = 0;
   private boolean draggingScrollbar = false;
   private int scrollbarDragOffset = 0;
   private boolean draggingDetailScrollbar = false;
   private int detailDragGrabOffset = 0;
   private boolean isJumbled;

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public StatusEffectsPage(PlayerEntity player, Screen parent) {
      this.player = player;
      this.parent = parent;
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.buttons.clear();
      this.buttons.add(new Button(1, 10, 10, 60, 20, this.distort("< " + I18n.get("bestiary.effects.home", new Object[0]))));
      this.rebuildDiscovered();
      this.rebuildListButtons();
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void rebuildDiscovered() {
      this.discovered.clear();
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         for(SRPStatusEffectRegistry.Entry e : SRPStatusEffectRegistry.all()) {
            if (prog.hasSeenEffect(e.id)) {
               this.discovered.add(e);
            }
         }

         if (this.selectedIndex >= this.discovered.size()) {
            this.selectedIndex = this.discovered.isEmpty() ? -1 : 0;
         }

         if (this.selectedIndex < 0 && !this.discovered.isEmpty()) {
            this.selectedIndex = 0;
         }

         this.detailScrollPx = 0;
         this.draggingDetailScrollbar = false;
      }
   }

   private String forceWhite(String s) {
      return s == null ? "" : TextFormatting.stripFormatting(s);
   }

   private void rebuildListButtons() {
      this.buttons.removeIf((b) -> b.field_146127_k >= 200 && b.field_146127_k < 2000);
      int firstRow = this.scroll / 14;
      int maxRows = this.visibleRows();

      for(int i = 0; i < maxRows; ++i) {
         int idx = firstRow + i;
         if (idx >= this.discovered.size()) {
            break;
         }

         SRPStatusEffectRegistry.Entry e = (SRPStatusEffectRegistry.Entry)this.discovered.get(idx);
         String label = this.distort(this.resolveEffectNameList(e));
         int y = 32 + i * 14;
         this.buttons.add(new Button(200 + idx, 16, y, 126, 14, label));
      }

   }

   private String resolveEffectNameList(SRPStatusEffectRegistry.Entry e) {
      String name = this.resolveEffectName(e);
      return TextFormatting.stripFormatting(name);
   }

   private int visibleRows() {
      return 12;
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 1) {
         this.minecraft.setScreen(this.parent);
      } else {
         if (button.field_146127_k >= 200 && button.field_146127_k < 2000) {
            int idx = button.field_146127_k - 200;
            if (idx >= 0 && idx < this.discovered.size()) {
               this.selectedIndex = idx;
               this.detailScrollPx = 0;
               this.draggingDetailScrollbar = false;
            }
         }

      }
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
               int maxScroll = this.getMaxScroll();
               this.scroll = Math.max(0, Math.min(maxScroll, this.scroll + dir * 14));
               this.rebuildListButtons();
            } else {
               int maxScroll = this.getMaxScroll();
               this.scroll = Math.max(0, Math.min(maxScroll, this.scroll + dir * 14));
               this.rebuildListButtons();
            }
         } else {
            this.scrollDetail(dir);
         }

      }
   }

   private int getMaxScroll() {
      int contentH = this.discovered.size() * 14;
      return Math.max(0, contentH - 180);
   }

   private int getScrollbarThumbHeight() {
      int contentH = Math.max(1, this.discovered.size() * 14);
      if (contentH <= 180) {
         return 180;
      } else {
         int h = (int)(180.0F / (float)contentH * 180.0F);
         return Math.max(18, Math.min(180, h));
      }
   }

   private int getScrollbarThumbY() {
      int max = this.getMaxScroll();
      if (max <= 0) {
         return 32;
      } else {
         int thumbH = this.getScrollbarThumbHeight();
         int trackRange = 180 - thumbH;
         if (trackRange <= 0) {
            return 32;
         } else {
            float t = (float)this.scroll / (float)max;
            return 32 + Math.round(t * (float)trackRange);
         }
      }
   }

   private boolean isMouseOverScrollbar(int mouseX, int mouseY) {
      return mouseX >= 2 && mouseX < 8 && mouseY >= 32 && mouseY < 212;
   }

   private void setScrollFromThumbTop(int thumbTop) {
      int max = this.getMaxScroll();
      if (max <= 0) {
         this.scroll = 0;
      } else {
         int thumbH = this.getScrollbarThumbHeight();
         int trackMin = 32;
         int trackMax = 212 - thumbH;
         if (thumbTop < trackMin) {
            thumbTop = trackMin;
         }

         if (thumbTop > trackMax) {
            thumbTop = trackMax;
         }

         int trackRange = trackMax - trackMin;
         if (trackRange <= 0) {
            this.scroll = 0;
         } else {
            float t = (float)(thumbTop - trackMin) / (float)trackRange;
            this.scroll = Math.round(t * (float)max);
            if (this.scroll < 0) {
               this.scroll = 0;
            }

            if (this.scroll > max) {
               this.scroll = max;
            }

            this.rebuildListButtons();
         }
      }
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
      if (this.selectedIndex >= 0 && this.selectedIndex < this.discovered.size()) {
         SRPStatusEffectRegistry.Entry e = (SRPStatusEffectRegistry.Entry)this.discovered.get(this.selectedIndex);
         String descKey = "bestiary.effect." + e.id + ".desc";
         if (I18n.exists(descKey)) {
            String desc = this.distort(I18n.get(descKey, new Object[0]));
            lines.addAll(this.font.split(desc, this.getDetailTextW()));
         } else {
            lines.add(this.distort(I18n.get("bestiary.effects.missing_desc", new Object[0])));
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

   private boolean isMouseOver(int x1, int y1, int x2, int y2, int mx, int my) {
      return mx >= x1 && mx < x2 && my >= y1 && my < y2;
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

   private void scrollDetail(int dir) {
      int maxScroll = this.getDetailMaxScrollPx();
      this.detailScrollPx = Math.max(0, Math.min(maxScroll, this.detailScrollPx + dir * 10));
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      if (this.draggingScrollbar) {
         int thumbTop = mouseY - this.scrollbarDragOffset;
         this.setScrollFromThumbTop(thumbTop);
      }

      if (this.draggingDetailScrollbar) {
         int thumbTop = mouseY - this.detailDragGrabOffset;
         this.setDetailScrollFromThumbTop(thumbTop);
      }

      String title = this.distort(I18n.get("bestiary.effects.title", new Object[0]));
      this.drawCenteredString(this.font, title, this.width / 2, 12, 16777215);
      fill(12, 30, 146, 214, -1442840576);
      fill(14, 32, 144, 212, 1711276032);
      fill(1, 31, 9, 213, -1442840576);
      fill(2, 32, 8, 212, 1140850688);
      if (this.getMaxScroll() > 0) {
         int thumbY = this.getScrollbarThumbY();
         int thumbH = this.getScrollbarThumbHeight();
         fill(2, thumbY, 8, thumbY + thumbH, -1716868438);
         fill(3, thumbY + 1, 7, thumbY + thumbH - 1, -857874979);
      }

      fill(154, 30, 378, 214, -1442840576);
      fill(156, 32, 376, 212, 1711276032);
      if (this.discovered.isEmpty()) {
         String s = this.distort(I18n.get("bestiary.effects.none", new Object[0]));
         this.drawString(this.font, s, 20, 38, 16777215);
         String hint = this.distort(I18n.get("bestiary.effects.select_hint", new Object[0]));
         this.drawString(this.font, hint, 164, 40, 16777215);
         super.render(mouseX, mouseY, partialTicks);
      } else {
         if (this.selectedIndex >= 0 && this.selectedIndex < this.discovered.size()) {
            int firstRow = this.scroll / 14;
            int rel = this.selectedIndex - firstRow;
            if (rel >= 0 && rel < this.visibleRows()) {
               int y0 = 32 + rel * 14;
               fill(14, y0, 144, y0 + 14, 872415231);
            }
         }

         if (this.selectedIndex >= 0 && this.selectedIndex < this.discovered.size()) {
            SRPStatusEffectRegistry.Entry e = (SRPStatusEffectRegistry.Entry)this.discovered.get(this.selectedIndex);
            int x = 164;
            int y = 40;
            String name = this.distort(this.resolveEffectName(e));
            this.drawString(this.font, name, x, y, 16777215);
            y += 14;
            this.drawString(this.font, this.distort(I18n.get("bestiary.effects.id", new Object[0]) + ": " + e.id), x, y, 16777215);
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
            this.drawPotionIconTopRight(e, 370, 38, 24);
         }

         super.render(mouseX, mouseY, partialTicks);
      }
   }

   private void drawPotionIconTopRight(SRPStatusEffectRegistry.Entry e, int rightX, int topY, int sizePx) {
      if (e != null && e.potion != null && e.id != null) {
         ResourceLocation tex = new ResourceLocation("srparasites", "textures/gui/potion_" + e.id + ".png");
         Minecraft mc = Minecraft.getInstance();
         mc.getInstance().bind(tex);
         float timeSec = (float)net.minecraft.util.Util.getMillis() / 1000.0F;
         float maxTiltDeg = 6.0F;
         float speedHz = 0.2F;
         float angle = MathHelper.sin(timeSec * ((float)Math.PI * 2F) * speedHz) * maxTiltDeg;
         int x = rightX - sizePx;
         RenderSystem.pushMatrix();
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.translatef((float)x + (float)sizePx / 2.0F, (float)topY + (float)sizePx / 2.0F, 0.0F);
         RenderSystem.rotatef(angle, 0.0F, 0.0F, 1.0F);
         RenderSystem.translatef((float)(-sizePx) / 2.0F, (float)(-sizePx) / 2.0F, 0.0F);
         blit(0, 0, 0.0F, 0.0F, sizePx, sizePx, (float)sizePx, (float)sizePx);
         RenderSystem.popMatrix();
         RenderSystem.disableBlend();
      }
   }

   private String resolveEffectName(SRPStatusEffectRegistry.Entry e) {
      String bestiaryKey = "bestiary.effect." + e.id + ".name";
      if (I18n.exists(bestiaryKey)) {
         return I18n.get(bestiaryKey, new Object[0]);
      } else {
         if (e.potion != null && e.potion.getRegistryName() != null) {
            String mobEffectKey = "mob_effect." + e.potion.getRegistryName().toString();
            if (I18n.exists(mobEffectKey)) {
               return I18n.get(mobEffectKey, new Object[0]);
            }

            String maybeKey = e.potion.func_76393_a();
            if (maybeKey != null && I18n.exists(maybeKey)) {
               return I18n.get(maybeKey, new Object[0]);
            }
         }

         return e.id;
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (mouseButton == 0 && this.getMaxScroll() > 0 && this.isMouseOverScrollbar(mouseX, mouseY)) {
         int thumbY = this.getScrollbarThumbY();
         int thumbH = this.getScrollbarThumbHeight();
         if (mouseY >= thumbY && mouseY < thumbY + thumbH) {
            this.draggingScrollbar = true;
            this.scrollbarDragOffset = mouseY - thumbY;
         } else {
            int newThumbTop = mouseY - thumbH / 2;
            this.setScrollFromThumbTop(newThumbTop);
            this.draggingScrollbar = true;
            this.scrollbarDragOffset = thumbH / 2;
         }

      } else {
         if (mouseButton == 0 && this.hasScrollableDetail() && this.isMouseOver(this.getDetailScrollbarX(), this.getDetailScrollbarY(), this.getDetailScrollbarX() + 8, this.getDetailScrollbarY() + this.getDetailScrollbarH(), mouseX, mouseY)) {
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
         }

      }
   }

   protected void func_146286_b(int mouseX, int mouseY, int state) {
      super.func_146286_b(mouseX, mouseY, state);
      if (state == 0) {
         this.draggingScrollbar = false;
         this.draggingDetailScrollbar = false;
      }

   }

   protected void func_146273_a(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.func_146273_a(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      if (this.draggingScrollbar && this.getMaxScroll() > 0) {
         int thumbTop = mouseY - this.scrollbarDragOffset;
         this.setScrollFromThumbTop(thumbTop);
      }

      if (this.draggingDetailScrollbar && this.hasScrollableDetail()) {
         int thumbTop = mouseY - this.detailDragGrabOffset;
         this.setDetailScrollFromThumbTop(thumbTop);
      }

   }
}

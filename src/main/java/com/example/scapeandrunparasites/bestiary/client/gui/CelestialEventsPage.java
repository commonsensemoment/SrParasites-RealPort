package com.example.scapeandrunparasites.bestiary.client.gui;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiaryRequest;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectDefinition;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import com.example.scapeandrunparasites.client.celestial.CelestialPhaseClient;
import com.example.scapeandrunparasites.client.gui.StarfieldBackground;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

public class CelestialEventsPage extends Screen {
   private final PlayerEntity player;
   private final Screen parent;
   private StarfieldBackground starfield;
   private boolean isJumbled;
   private final List<CelestialObjectDefinition> discovered = new ArrayList();
   private int scroll = 0;
   private int selectedIndex = -1;
   private boolean draggingScrollbar = false;
   private int scrollbarDragOffset = 0;
   private int detailScrollPx = 0;
   private boolean draggingDetailScrollbar = false;
   private int detailDragGrabOffset = 0;
   private static final int TOP = 28;
   private static final int LIST_X = 16;
   private static final int LIST_Y = 38;
   private static final int LIST_W = 150;
   private static final int LIST_H = 180;
   private static final int ROW_H = 18;
   private static final int DETAIL_X = 182;
   private static final int DETAIL_Y = 38;
   private static final int DETAIL_W = 220;
   private static final int DETAIL_H = 180;
   private static final int SCROLLBAR_W = 6;
   private static final int SCROLLBAR_GAP = 6;
   private static final int SCROLLBAR_X = 4;
   private static final int SCROLLBAR_Y = 38;
   private static final int SCROLLBAR_H = 180;
   private static final int MIN_THUMB_H = 18;
   private static final int DETAIL_PAD = 12;
   private static final int DETAIL_SCROLLBAR_W = 8;
   private static final int DETAIL_SCROLLBAR_GAP = 4;
   private static final int DETAIL_LINE_H = 10;
   private static final int DETAIL_MIN_THUMB_H = 12;
   private static final int DETAIL_HEADER_H = 62;
   private static final int DETAIL_TEXT_LEFT_INSET = 4;
   private static final int DETAIL_TEXT_RIGHT_INSET = 2;
   private static final int DETAIL_TEXT_TOP_INSET = 2;
   private static final int DETAIL_TEXT_BOTTOM_INSET = 2;
   private static final int DETAIL_SPRITE_SIZE = 72;
   private static final int DETAIL_SPRITE_BOTTOM_PAD = 8;
   private static final int DETAIL_SPRITE_AREA_H = 88;
   private static final int ACTIVE_ORB_SIZE = 10;
   private static final int ACTIVE_ORB_MARGIN_LEFT = 4;
   private static final int COUNTER_Y = 226;
   private static final int COUNTER_W = 150;
   private static final ResourceLocation JUMBLED_ICON = new ResourceLocation("srparasites", "textures/gui/question_mark_small.png");
   private static final ResourceLocation DARK_DAYS_REDACTED_ICON = new ResourceLocation("srparasites", "textures/gui/abhorrence.png");
   private static final ResourceLocation EXP_ORB_TEX = new ResourceLocation("textures/entity/experience_orb.png");

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   private boolean isDarkDaysActive() {
      if (this.minecraft != null && this.minecraft.level != null) {
         if (!this.minecraft.level.dimensionType().natural()) {
            return false;
         } else {
            int dim = SRPSaveData.getDimId(this.minecraft.level);
            return CelestialPhaseClient.getActiveIds(dim).contains("dark_days") || CelestialPhaseClient.getForcedIds(dim).contains("dark_days");
         }
      } else {
         return false;
      }
   }

   private boolean shouldDarkDaysRedact(CelestialObjectDefinition def) {
      if (def == null) {
         return false;
      } else {
         return "dark_days".equals(def.id) ? false : this.isDarkDaysActive();
      }
   }

   private String darkDaysName() {
      return TextFormatting.WHITE + "[ ? ? ? ]";
   }

   private String darkDaysDesc() {
      return TextFormatting.WHITE + "[ " + I18n.get("bestiary.celestial.out_of_range", new Object[0]) + " ]";
   }

   private String darkDaysBlocks() {
      return TextFormatting.WHITE + "████████ ████ ███████";
   }

   private String displayNameFor(CelestialObjectDefinition def) {
      if (this.shouldDarkDaysRedact(def)) {
         return this.darkDaysName();
      } else {
         String nameKey = "bestiary.celestial." + def.id + ".name";
         return this.distort(I18n.exists(nameKey) ? I18n.get(nameKey, new Object[0]) : def.id);
      }
   }

   private String displayDetailLineFor(CelestialObjectDefinition def, String normalText) {
      return this.shouldDarkDaysRedact(def) ? this.darkDaysBlocks() : this.distort(normalText);
   }

   private int getTotalCelestialCount() {
      return CelestialObjectRegistry.getObjectCount();
   }

   public CelestialEventsPage(PlayerEntity player, Screen parent) {
      this.player = player;
      this.parent = parent;
   }

   public void init() {
      super.init();
      if (this.starfield == null) {
         this.starfield = new StarfieldBackground(this.minecraft);
      }

      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.buttons.clear();
      this.buttons.add(new Button(1, 10, 10, 60, 20, this.distort("< " + I18n.get("bestiary.celestial.home", new Object[0]))));
      BestiaryNetwork.CH.sendToServer(new PacketBestiaryRequest());
   }

   private void syncDiscovered() {
      this.discovered.clear();
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         for(CelestialObjectDefinition def : CelestialObjectRegistry.getObjects()) {
            if ((!"dark_days".equals(def.id) || SRPConfigWorld.darkDaysEnabled) && prog.hasSeenCelestial(def.id)) {
               this.discovered.add(def);
            }
         }

         Collections.sort(this.discovered, new Comparator<CelestialObjectDefinition>() {
            public int compare(CelestialObjectDefinition a, CelestialObjectDefinition b) {
               return a.id.compareToIgnoreCase(b.id);
            }
         });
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

   private int getMaxScroll() {
      int contentH = this.discovered.size() * 18;
      int max = contentH - 180;
      return Math.max(0, max);
   }

   private int visibleRows() {
      return 10;
   }

   private int getScrollbarThumbHeight() {
      int contentH = Math.max(1, this.discovered.size() * 18);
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
         return 38;
      } else {
         int thumbH = this.getScrollbarThumbHeight();
         int trackRange = 180 - thumbH;
         if (trackRange <= 0) {
            return 38;
         } else {
            float t = (float)this.scroll / (float)max;
            return 38 + Math.round(t * (float)trackRange);
         }
      }
   }

   private boolean isMouseOverScrollbar(int mouseX, int mouseY) {
      return mouseX >= 4 && mouseX < 10 && mouseY >= 38 && mouseY < 218;
   }

   private void setScrollFromThumbTop(int thumbTop) {
      int max = this.getMaxScroll();
      if (max <= 0) {
         this.scroll = 0;
      } else {
         int thumbH = this.getScrollbarThumbHeight();
         int trackMin = 38;
         int trackMax = 218 - thumbH;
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

         }
      }
   }

   private void rebuildListButtons() {
      while(this.buttons.size() > 1) {
         this.buttons.remove(this.buttons.size() - 1);
      }

      int firstRow = this.scroll / 18;
      int rows = this.visibleRows();

      for(int i = 0; i < rows; ++i) {
         int idx = firstRow + i;
         if (idx < 0 || idx >= this.discovered.size()) {
            break;
         }

         CelestialObjectDefinition def = (CelestialObjectDefinition)this.discovered.get(idx);
         String label = this.displayNameFor(def);
         int y = 38 + i * 18;
         Button b = new Button(100 + idx, 16, y, 150, 18, label);
         this.buttons.add(b);
      }

   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 1) {
         this.minecraft.getSoundManager().func_147682_a(PositionedSoundRecord.func_184371_a(SoundEvents.field_187909_gi, 1.0F));
         this.minecraft.setScreen(this.parent);
      } else {
         if (button.field_146127_k >= 100) {
            int idx = button.field_146127_k - 100;
            if (idx >= 0 && idx < this.discovered.size()) {
               this.selectedIndex = idx;
               this.detailScrollPx = 0;
               this.draggingDetailScrollbar = false;
               this.minecraft.getSoundManager().func_147682_a(PositionedSoundRecord.func_184371_a(SoundEvents.field_187909_gi, 1.0F));
            }
         }

      }
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dWheel = Mouse.getEventDWheel();
      if (dWheel != 0) {
         int mx = Mouse.getEventX() * this.width / this.minecraft.getWindow().getScreenWidth();
         int my = this.height - Mouse.getEventY() * this.height / this.minecraft.getWindow().getScreenHeight() - 1;
         this.isMouseOver(16, 38, 166, 218, mx, my);
         boolean overDetailText = this.isMouseOver(this.getDetailTextScissorX(), this.getDetailTextScissorY(), this.getDetailTextScissorX() + this.getDetailTextScissorW(), this.getDetailTextScissorY() + this.getDetailTextScissorH(), mx, my);
         boolean overDetailScrollbar = this.isMouseOver(this.getDetailScrollbarX(), this.getDetailScrollbarY(), this.getDetailScrollbarX() + 8, this.getDetailScrollbarY() + this.getDetailScrollbarH(), mx, my);
         int dir = dWheel > 0 ? -1 : 1;
         if (!overDetailText && !overDetailScrollbar) {
            this.scroll = Math.max(0, Math.min(this.getMaxScroll(), this.scroll + dir * 18));
            this.rebuildListButtons();
         } else {
            this.scrollDetail(dir);
         }

      }
   }

   private boolean isMouseOver(int x1, int y1, int x2, int y2, int mx, int my) {
      return mx >= x1 && mx < x2 && my >= y1 && my < y2;
   }

   private int getDetailTextX() {
      return 198;
   }

   private int getDetailTextY() {
      return 102;
   }

   private int getDetailTextW() {
      return 178;
   }

   private int getDetailTextH() {
      return 26;
   }

   private int getDetailTextScissorX() {
      return 194;
   }

   private int getDetailTextScissorY() {
      return 100;
   }

   private int getDetailTextScissorW() {
      return 184;
   }

   private int getDetailTextScissorH() {
      return 30;
   }

   private int getDetailScrollbarX() {
      return 382;
   }

   private int getDetailScrollbarY() {
      return this.getDetailTextScissorY();
   }

   private int getDetailScrollbarH() {
      return this.getDetailTextScissorH();
   }

   private List<String> getDetailWrappedLines() {
      List<String> lines = new ArrayList();
      if (this.selectedIndex >= 0 && this.selectedIndex < this.discovered.size()) {
         CelestialObjectDefinition def = (CelestialObjectDefinition)this.discovered.get(this.selectedIndex);
         if (this.shouldDarkDaysRedact(def)) {
            String desc = TextFormatting.ITALIC + this.darkDaysDesc();
            lines.addAll(this.font.split(desc, this.getDetailTextW()));
            lines.add(TextFormatting.WHITE + " ");
            lines.addAll(this.font.split(this.darkDaysBlocks(), this.getDetailTextW()));
            lines.addAll(this.font.split(this.darkDaysBlocks(), this.getDetailTextW()));
            lines.addAll(this.font.split(this.darkDaysBlocks(), this.getDetailTextW()));
            return lines;
         } else {
            String descKey = "bestiary.celestial." + def.id + ".desc";
            if (I18n.exists(descKey)) {
               String desc = this.distort(I18n.get(descKey, new Object[0]));
               desc = TextFormatting.ITALIC + desc;
               lines.addAll(this.font.split(desc, this.getDetailTextW()));
            } else {
               lines.add(TextFormatting.ITALIC + this.distort(I18n.get("bestiary.celestial.missing_desc", new Object[0])));
            }

            return lines;
         }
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

   private void scrollDetail(int dir) {
      int maxScroll = this.getDetailMaxScrollPx();
      this.detailScrollPx = Math.max(0, Math.min(maxScroll, this.detailScrollPx + dir * 10));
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

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      if (this.starfield != null) {
         this.starfield.render(mouseX, mouseY, partialTicks, this.isJumbled, this.isDarkDaysActive());
      } else {
         this.renderBackground();
      }

      if (this.draggingScrollbar) {
         int thumbTop = mouseY - this.scrollbarDragOffset;
         this.setScrollFromThumbTop(thumbTop);
         this.rebuildListButtons();
      }

      if (this.draggingDetailScrollbar) {
         int thumbTop = mouseY - this.detailDragGrabOffset;
         this.setDetailScrollFromThumbTop(thumbTop);
      }

      String title = this.distort(I18n.get("bestiary.celestial.title", new Object[0]));
      this.drawCenteredString(this.font, title, this.width / 2, 12, 16777215);
      fill(14, 36, 168, 220, -1442840576);
      fill(16, 38, 166, 218, 1711276032);
      fill(3, 37, 11, 219, -1442840576);
      fill(4, 38, 10, 218, 1140850688);
      if (this.getMaxScroll() > 0) {
         int thumbY = this.getScrollbarThumbY();
         int thumbH = this.getScrollbarThumbHeight();
         fill(4, thumbY, 10, thumbY + thumbH, -1716868438);
         fill(5, thumbY + 1, 9, thumbY + thumbH - 1, -857874979);
      }

      if (this.discovered.isEmpty()) {
         String s = this.distort(I18n.get("bestiary.celestial.none", new Object[0]));
         this.drawString(this.font, s, 22, 44, 16777215);
      }

      fill(180, 36, 404, 220, -1442840576);
      fill(182, 38, 402, 218, 1711276032);
      if (this.selectedIndex >= 0 && this.selectedIndex < this.discovered.size()) {
         CelestialObjectDefinition def = (CelestialObjectDefinition)this.discovered.get(this.selectedIndex);
         int x = 194;
         int y = 50;
         String name = this.displayNameFor(def);
         this.drawString(this.font, this.shouldDarkDaysRedact(def) ? name : TextFormatting.AQUA + name, x, y, 16777215);
         y += 14;
         this.drawString(this.font, this.displayDetailLineFor(def, I18n.get("bestiary.celestial.id", new Object[0]) + ": " + def.id), x, y, 16777215);
         y += 12;
         this.drawString(this.font, this.displayDetailLineFor(def, I18n.get("bestiary.celestial.phase", new Object[0]) + ": " + def.minPhase + " - " + def.maxPhase), x, y, 16777215);
         y += 12;
         float pct = def.chancePerNight * 100.0F;
         String pctStr = String.format(Locale.US, "%.2f", pct);
         float chanceT = def.chancePerNight;
         if (chanceT < 0.0F) {
            chanceT = 0.0F;
         }

         if (chanceT > 1.0F) {
            chanceT = 1.0F;
         }

         int red = (int)(255.0F * (1.0F - chanceT));
         int green = (int)(255.0F * chanceT);
         int blue = 70;
         int chanceColor = red << 16 | green << 8 | blue;
         this.drawString(this.font, this.displayDetailLineFor(def, I18n.get("bestiary.celestial.chance", new Object[0]) + ": " + pctStr + "%"), x, y, this.shouldDarkDaysRedact(def) ? 16777215 : chanceColor);
         fill(this.getDetailTextScissorX() - 2, this.getDetailTextScissorY() - 2, this.getDetailTextScissorX() + this.getDetailTextScissorW() + 2, this.getDetailTextScissorY() + this.getDetailTextScissorH() + 2, 855638016);
         int spriteAreaTop = 130;
         fill(192, spriteAreaTop, 392, 212, 570425344);
         List<String> lines = this.getDetailWrappedLines();
         this.enableScissor(this.getDetailTextScissorX(), this.getDetailTextScissorY(), this.getDetailTextScissorW(), this.getDetailTextScissorH());
         int yDraw = this.getDetailTextY() - this.detailScrollPx;

         for(String line : lines) {
            if (yDraw > this.getDetailTextScissorY() + this.getDetailTextScissorH()) {
               break;
            }

            if (yDraw + 10 >= this.getDetailTextScissorY()) {
               this.drawString(this.font, line, this.getDetailTextX(), yDraw, 12105912);
            }

            yDraw += 10;
         }

         this.disableScissor();
         int trackX = this.getDetailScrollbarX();
         int trackY = this.getDetailScrollbarY();
         int trackH = this.getDetailScrollbarH();
         fill(trackX, trackY, trackX + 8, trackY + trackH, 570425344);
         int detailThumbY = this.getDetailScrollbarThumbY();
         int detailThumbH = this.getDetailScrollbarThumbH();
         int thumbColor = this.hasScrollableDetail() ? (this.draggingDetailScrollbar ? -861230422 : -863467384) : 1715749956;
         fill(trackX, detailThumbY, trackX + 8, detailThumbY + detailThumbH, thumbColor);
         int cx = 292;
         int cy = 174;
         this.drawCelestialSprite(def, cx, cy, 72);
      } else {
         String hint = this.distort(I18n.get("bestiary.celestial.select_hint", new Object[0]));
         this.drawString(this.font, hint, 190, 46, 16777215);
      }

      super.render(mouseX, mouseY, partialTicks);
      String counter = this.distort(I18n.get("bestiary.celestial.counter", new Object[]{this.discovered.size(), this.getTotalCelestialCount()}));
      this.drawCenteredString(this.font, counter, 91, 226, 13421772);
      int hoveredOrbIndex = -1;
      int firstRow = this.scroll / 18;

      for(int i = 0; i < this.visibleRows(); ++i) {
         int idx = firstRow + i;
         if (idx < 0 || idx >= this.discovered.size()) {
            break;
         }

         CelestialObjectDefinition def = (CelestialObjectDefinition)this.discovered.get(idx);
         if (this.isCelestialEventActiveTonight(def)) {
            int rowY = 38 + i * 18;
            int orbX = 20;
            int orbY = rowY + 4;
            this.drawActiveOrb(orbX, orbY, 10);
            if (this.isMouseOverActiveOrb(mouseX, mouseY, orbX, orbY, 10)) {
               hoveredOrbIndex = idx;
            }
         }
      }

      if (hoveredOrbIndex >= 0 && hoveredOrbIndex < this.discovered.size()) {
         List<String> tooltip = new ArrayList();
         CelestialObjectDefinition hovered = (CelestialObjectDefinition)this.discovered.get(hoveredOrbIndex);
         tooltip.add(this.shouldDarkDaysRedact(hovered) ? this.darkDaysBlocks() : this.distort(I18n.get("bestiary.celestial.ongoing", new Object[0])));
         this.renderTooltip(tooltip, mouseX, mouseY);
      }

   }

   public void refreshFromCapability() {
      this.syncDiscovered();
      this.rebuildListButtons();
   }

   private void drawCelestialSprite(CelestialObjectDefinition def, int centerX, int centerY, int sizePx) {
      if (def != null) {
         ResourceLocation tex;
         if (this.shouldDarkDaysRedact(def)) {
            tex = DARK_DAYS_REDACTED_ICON;
         } else {
            tex = this.isJumbled ? JUMBLED_ICON : def.texture;
         }

         if (tex != null) {
            int frames = 1;
            int frame = 0;
            if (!this.isJumbled && !this.shouldDarkDaysRedact(def)) {
               frames = Math.max(1, def.frameCount);
               int fTime = Math.max(1, def.frameTimeTicks);
               if (def.animated && frames > 1) {
                  int t = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.tickCount : 0;
                  frame = t / fTime % frames;
               }
            }

            float u0 = 0.0F;
            float u1 = 1.0F;
            float v0 = (float)frame / (float)frames;
            float v1 = (float)(frame + 1) / (float)frames;
            RenderSystem.pushMatrix();
            RenderSystem.enableBlend();
            RenderSystem.disableAlphaTest();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.translatef((float)centerX, (float)centerY, 0.0F);
            RenderSystem.translatef((float)(-sizePx) / 2.0F, (float)(-sizePx) / 2.0F, 0.0F);
            this.minecraft.getInstance().bind(tex);
            Tessellator tess = Tessellator.last();
            BufferBuilder bb = tess.getBuilder();
            bb.begin(7, DefaultVertexFormats.POSITION_TEX);
            bb.vertex((double)0.0F, (double)sizePx, (double)0.0F).uv((double)u0, (double)v1).endVertex();
            bb.vertex((double)sizePx, (double)sizePx, (double)0.0F).uv((double)u1, (double)v1).endVertex();
            bb.vertex((double)sizePx, (double)0.0F, (double)0.0F).uv((double)u1, (double)v0).endVertex();
            bb.vertex((double)0.0F, (double)0.0F, (double)0.0F).uv((double)u0, (double)v0).endVertex();
            tess.end();
            RenderSystem.enableAlphaTest();
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
         }
      }
   }

   private boolean isCelestialEventActiveTonight(CelestialObjectDefinition def) {
      if (def != null && this.minecraft != null && this.minecraft.level != null) {
         if (!this.minecraft.level.dimensionType().natural()) {
            return false;
         } else {
            int dim = SRPSaveData.getDimId(this.minecraft.level);
            int phase = CelestialPhaseClient.getPhase(dim);
            boolean isForced = CelestialPhaseClient.isForcedTonight(dim, def.id);
            if (isForced) {
               return true;
            } else {
               return !def.isPhaseAllowed(phase) ? false : CelestialPhaseClient.isActiveTonight(dim, def.id);
            }
         }
      } else {
         return false;
      }
   }

   private void drawActiveOrb(int x, int y, int size) {
      this.minecraft.getInstance().bind(EXP_ORB_TEX);
      RenderSystem.pushMatrix();
      RenderSystem.enableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      float u0 = 0.0F;
      float u1 = 0.25F;
      float v0 = 0.0F;
      float v1 = 0.25F;
      Tessellator tess = Tessellator.last();
      BufferBuilder bb = tess.getBuilder();
      bb.begin(7, DefaultVertexFormats.POSITION_TEX);
      bb.vertex((double)x, (double)(y + size), (double)0.0F).uv((double)u0, (double)v1).endVertex();
      bb.vertex((double)(x + size), (double)(y + size), (double)0.0F).uv((double)u1, (double)v1).endVertex();
      bb.vertex((double)(x + size), (double)y, (double)0.0F).uv((double)u1, (double)v0).endVertex();
      bb.vertex((double)x, (double)y, (double)0.0F).uv((double)u0, (double)v0).endVertex();
      tess.end();
      RenderSystem.disableBlend();
      RenderSystem.popMatrix();
   }

   private boolean isMouseOverActiveOrb(int mouseX, int mouseY, int orbX, int orbY, int orbSize) {
      return mouseX >= orbX && mouseX < orbX + orbSize && mouseY >= orbY && mouseY < orbY + orbSize;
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
            this.rebuildListButtons();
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
         this.rebuildListButtons();
      }

      if (this.draggingDetailScrollbar && this.hasScrollableDetail()) {
         int thumbTop = mouseY - this.detailDragGrabOffset;
         this.setDetailScrollFromThumbTop(thumbTop);
      }

   }

   public boolean isPauseScreen() {
      return false;
   }
}

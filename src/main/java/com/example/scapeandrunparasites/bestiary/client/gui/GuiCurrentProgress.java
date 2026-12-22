package com.example.scapeandrunparasites.bestiary.client.gui;

import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.network.MsgReconfigureProgressUnlock;
import com.example.scapeandrunparasites.network.MsgRequestProgressSnapshot;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class GuiCurrentProgress extends Screen {
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/current_progress_gui.png");
   private static final int BG_W = 480;
   private static final int BG_H = 300;
   private static final int BTN_BACK = 0;
   private static final int BTN_REFRESH = 1;
   private static final int BTN_RECONFIGURE = 2;
   private static final int BTN_PRIOR_PHASES = 3;
   private static final int BTN_PRIOR_UD = 4;
   private final PlayerEntity player;
   private final Screen parent;
   private boolean isJumbled;
   private float uiScale = 1.0F;
   private int screenPanelX;
   private int screenPanelY;
   private int screenPanelW;
   private int screenPanelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int phaseSlotX;
   private int phaseSlotY;
   private int udSlotX;
   private int udSlotY;
   private int phaseCardX;
   private int phaseCardY;
   private int phaseCardW;
   private int phaseCardH;
   private int udCardX;
   private int udCardY;
   private int udCardW;
   private int udCardH;
   private int warningX;
   private int warningY;
   private int warningW;
   private boolean phaseClockInserted = false;
   private boolean udClockInserted = false;
   private boolean showPriorPhases = false;
   private boolean showPriorUD = false;
   private int scroll = 0;
   private final List<Line> lines = new ArrayList();
   private final List<HoverTerm> hoverTerms = new ArrayList();
   private final List<HoverWord> hoverWords = new ArrayList();

   public GuiCurrentProgress(PlayerEntity player, Screen parent) {
      this.player = player;
      this.parent = parent;
   }

   private String tr(String key, Object... args) {
      return I18n.get(key, args);
   }

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   private boolean needsUnlockUi() {
      return !CurrentProgressClientCache.phaseUnlocked || !CurrentProgressClientCache.udUnlocked;
   }

   public void init() {
      super.init();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      CurrentProgressClientCache.hasData = false;
      SRPNetwork.CHANNEL.sendToServer(new MsgRequestProgressSnapshot());
      int maxW = this.width - 24;
      int maxH = this.height - 24;
      float s = Math.min((float)maxW / 480.0F, (float)maxH / 300.0F);
      this.uiScale = Math.min(1.0F, s);
      this.uiScale = Math.max(0.25F, this.uiScale);
      this.screenPanelW = Math.round(480.0F * this.uiScale);
      this.screenPanelH = Math.round(300.0F * this.uiScale);
      this.screenPanelX = (this.width - this.screenPanelW) / 2;
      this.screenPanelY = (this.height - this.screenPanelH) / 2;
      this.applyLayout();
      this.scroll = 0;
      this.buttons.clear();
      this.buttons.add(new Button(0, this.sx(10), this.sy(276), this.sw(88), this.sh(20), this.distort(this.tr("bestiary.nav.back"))));
      this.buttons.add(new Button(2, this.sx(180), this.sy(276), this.sw(120), this.sh(20), this.distort(this.tr("bestiary.progress.reconfigure"))));
      this.buttons.add(new Button(1, this.sx(382), this.sy(276), this.sw(88), this.sh(20), this.distort(this.tr("bestiary.progress.refresh"))));
      this.buttons.add(new Button(3, this.sx(22), this.sy(this.needsUnlockUi() ? 74 : 32), this.sw(210), this.sh(18), this.distort(this.tr(this.showPriorPhases ? "bestiary.progress.prior_phases.hide" : "bestiary.progress.prior_phases.show"))));
      this.buttons.add(new Button(4, this.sx(248), this.sy(this.needsUnlockUi() ? 74 : 32), this.sw(210), this.sh(18), this.distort(this.tr(this.showPriorUD ? "bestiary.progress.prior_ud.hide" : "bestiary.progress.prior_ud.show"))));
      this.rebuildHoverTerms();
      this.rebuildLines();
      this.updateButtonStates();
   }

   private void applyLayout() {
      if (this.needsUnlockUi()) {
         this.phaseCardX = 22;
         this.phaseCardY = 28;
         this.phaseCardW = 210;
         this.phaseCardH = 22;
         this.udCardW = 210;
         this.udCardH = 22;
         this.udCardX = 458 - this.udCardW;
         this.udCardY = 28;
         this.phaseSlotX = this.phaseCardX + 4;
         this.phaseSlotY = this.phaseCardY + 2;
         this.udSlotX = this.udCardX + 4;
         this.udSlotY = this.udCardY + 2;
         this.warningX = 22;
         this.warningY = 52;
         this.warningW = 436;
         this.listX = 22;
         this.listY = 98;
         this.listW = 436;
         this.listH = 160;
      } else {
         this.phaseCardX = 0;
         this.phaseCardY = 0;
         this.phaseCardW = 0;
         this.phaseCardH = 0;
         this.udCardX = 0;
         this.udCardY = 0;
         this.udCardW = 0;
         this.udCardH = 0;
         this.phaseSlotX = 0;
         this.phaseSlotY = 0;
         this.udSlotX = 0;
         this.udSlotY = 0;
         this.warningX = 0;
         this.warningY = 0;
         this.warningW = 0;
         this.listX = 22;
         this.listY = 56;
         this.listW = 436;
         this.listH = 202;
      }

   }

   private int sx(int designX) {
      return this.screenPanelX + Math.round((float)designX * this.uiScale);
   }

   private int sy(int designY) {
      return this.screenPanelY + Math.round((float)designY * this.uiScale);
   }

   private int sw(int designW) {
      return Math.max(1, Math.round((float)designW * this.uiScale));
   }

   private int sh(int designH) {
      return Math.max(1, Math.round((float)designH * this.uiScale));
   }

   public void func_175273_b(Minecraft mcIn, int w, int h) {
      super.func_175273_b(mcIn, w, h);
      this.init();
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 0) {
         this.minecraft.setScreen(this.parent);
      } else if (button.field_146127_k == 1) {
         CurrentProgressClientCache.hasData = false;
         SRPNetwork.CHANNEL.sendToServer(new MsgRequestProgressSnapshot());
         this.scroll = 0;
         this.rebuildLines();
         this.updateButtonStates();
      } else if (button.field_146127_k == 3) {
         this.showPriorPhases = !this.showPriorPhases;
         button.getMessage() = this.distort(this.tr(this.showPriorPhases ? "bestiary.progress.prior_phases.hide" : "bestiary.progress.prior_phases.show"));
         this.scroll = 0;
         this.rebuildLines();
      } else if (button.field_146127_k == 4) {
         this.showPriorUD = !this.showPriorUD;
         button.getMessage() = this.distort(this.tr(this.showPriorUD ? "bestiary.progress.prior_ud.hide" : "bestiary.progress.prior_ud.show"));
         this.scroll = 0;
         this.rebuildLines();
      } else {
         if (button.field_146127_k == 2 && (this.phaseClockInserted || this.udClockInserted)) {
            SRPNetwork.CHANNEL.sendToServer(new MsgReconfigureProgressUnlock(this.phaseClockInserted, this.udClockInserted));
            this.phaseClockInserted = false;
            this.udClockInserted = false;
            this.updateButtonStates();
         }

      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      int dx = this.toDesignX(mouseX);
      int dy = this.toDesignY(mouseY);
      if (mouseButton == 0 && this.needsUnlockUi()) {
         if (this.isOverSlot(dx, dy, this.phaseSlotX, this.phaseSlotY) && !CurrentProgressClientCache.phaseUnlocked) {
            if (this.phaseClockInserted || this.playerHasItem("srparasites:evclock")) {
               this.phaseClockInserted = !this.phaseClockInserted;
               this.updateButtonStates();
            }

            return;
         }

         if (this.isOverSlot(dx, dy, this.udSlotX, this.udSlotY) && !CurrentProgressClientCache.udUnlocked) {
            if (this.udClockInserted || this.playerHasItem("srparasites:levelclock")) {
               this.udClockInserted = !this.udClockInserted;
               this.updateButtonStates();
            }

            return;
         }
      }

      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   private boolean playerHasItem(String itemId) {
      Item wanted = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
      if (wanted != null && this.player != null) {
         for(int i = 0; i < this.player.inventory.items.size(); ++i) {
            ItemStack stack = (ItemStack)this.player.inventory.items.get(i);
            if (!stack.isEmpty() && stack.getItem() == wanted) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1) {
         this.minecraft.setScreen(this.parent);
      } else {
         super.charTyped(typedChar, keyCode);
      }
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
            int maxScroll = this.getMaxScroll();
            if (dwheel < 0) {
               this.scroll = Math.min(maxScroll, this.scroll + 14);
            } else {
               this.scroll = Math.max(0, this.scroll - 14);
            }
         }

      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      boolean oldJumbled = this.isJumbled;
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      if (oldJumbled != this.isJumbled) {
         for(Button b : this.buttons) {
            if (b.field_146127_k == 0) {
               b.getMessage() = this.distort(this.tr("bestiary.nav.back"));
            }

            if (b.field_146127_k == 1) {
               b.getMessage() = this.distort(this.tr("bestiary.progress.refresh"));
            }

            if (b.field_146127_k == 2) {
               b.getMessage() = this.distort(this.tr("bestiary.progress.reconfigure"));
            }

            if (b.field_146127_k == 3) {
               b.getMessage() = this.distort(this.tr(this.showPriorPhases ? "bestiary.progress.prior_phases.hide" : "bestiary.progress.prior_phases.show"));
            }

            if (b.field_146127_k == 4) {
               b.getMessage() = this.distort(this.tr(this.showPriorUD ? "bestiary.progress.prior_ud.hide" : "bestiary.progress.prior_ud.show"));
            }
         }

         this.rebuildHoverTerms();
      }

      this.applyLayout();
      this.rebuildLines();
      this.updateButtonStates();
      GL11.glDisable(3089);
      RenderSystem.pushMatrix();
      RenderSystem.translatef((float)this.screenPanelX, (float)this.screenPanelY, 0.0F);
      RenderSystem.scalef(this.uiScale, this.uiScale, 1.0F);
      this.minecraft.getInstance().bind(TEX_BG);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      blit(0, 0, 0.0F, 0.0F, 480, 300, 480, 300, 480.0F, 300.0F);
      RenderSystem.disableBlend();
      this.drawCenteredNoShadow(this.distort(this.tr("bestiary.progress.title")), 240, 9, -15658735);
      this.drawCenteredNoShadow("----------------", 240, 17, -2006568141);
      if (this.needsUnlockUi()) {
         this.drawUnlockArea();
      }

      this.drawListPanel();
      this.drawProgressList();
      RenderSystem.popMatrix();
      super.render(mouseX, mouseY, partialTicks);
      this.drawHover(mouseX, mouseY);
   }

   private void updateButtonStates() {
      boolean allUnlocked = CurrentProgressClientCache.phaseUnlocked && CurrentProgressClientCache.udUnlocked;
      boolean anythingInserted = this.phaseClockInserted || this.udClockInserted;

      for(Button b : this.buttons) {
         if (b.field_146127_k == 2) {
            b.visible = !allUnlocked;
            b.active = !allUnlocked && anythingInserted;
         }

         if (b.field_146127_k == 3) {
            b.getMessage() = this.distort(this.tr(this.showPriorPhases ? "bestiary.progress.prior_phases.hide" : "bestiary.progress.prior_phases.show"));
            b.x = this.sx(22);
            b.y = this.sy(this.needsUnlockUi() ? 74 : 32);
            b.width = this.sw(210);
            b.height = this.sh(18);
         }

         if (b.field_146127_k == 4) {
            b.getMessage() = this.distort(this.tr(this.showPriorUD ? "bestiary.progress.prior_ud.hide" : "bestiary.progress.prior_ud.show"));
            b.x = this.sx(248);
            b.y = this.sy(this.needsUnlockUi() ? 74 : 32);
            b.width = this.sw(210);
            b.height = this.sh(18);
         }
      }

   }

   private void drawUnlockArea() {
      this.drawUnlockCard(this.phaseCardX, this.phaseCardY, this.phaseCardW, this.phaseCardH, this.phaseSlotX, this.phaseSlotY, this.phaseClockInserted, "srparasites:evclock", CurrentProgressClientCache.phaseUnlocked, "bestiary.progress.slot.phase", "srparasites:evclock");
      this.drawUnlockCard(this.udCardX, this.udCardY, this.udCardW, this.udCardH, this.udSlotX, this.udSlotY, this.udClockInserted, "srparasites:levelclock", CurrentProgressClientCache.udUnlocked, "bestiary.progress.slot.ud", "srparasites:levelclock");
      if (!CurrentProgressClientCache.phaseUnlocked || !CurrentProgressClientCache.udUnlocked) {
         fill(this.warningX - 2, this.warningY - 2, this.warningX + this.warningW + 2, this.warningY + 18, 570425344);
         fill(this.warningX - 1, this.warningY - 1, this.warningX + this.warningW + 1, this.warningY + 17, 1157627903);
         fill(this.warningX, this.warningY, this.warningX + this.warningW, this.warningY + 16, 553648127);
         this.resetTextRenderState();
         String warning = this.distort(this.tr("bestiary.progress.unlock_warning"));
         this.drawSplitNoShadow(warning, this.warningX + 4, this.warningY + 4, this.warningW - 8, -12312030);
      }

   }

   private void drawUnlockCard(int cardX, int cardY, int cardW, int cardH, int slotX, int slotY, boolean inserted, String itemId, boolean alreadyUnlocked, String labelKey, String requiredItemId) {
      fill(cardX - 1, cardY - 1, cardX + cardW + 1, cardY + cardH + 1, 1996488704);
      fill(cardX, cardY, cardX + cardW, cardY + cardH, alreadyUnlocked ? 576026453 : 385875967);
      boolean hasItem = this.playerHasItem(requiredItemId);
      int slotFill = alreadyUnlocked ? 1716877141 : (inserted ? 1719096661 : (hasItem ? 1725816285 : 1715749956));
      fill(slotX - 1, slotY - 1, slotX + 20, slotY + 20, -1442840576);
      fill(slotX, slotY, slotX + 19, slotY + 19, slotFill);
      Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
      if (item != null && (inserted || alreadyUnlocked)) {
         RenderHelper.func_74520_c();
         this.minecraft.func_175599_af().func_180450_b(new ItemStack(item), slotX + 2, slotY + 2);
         RenderHelper.func_74518_a();
         this.resetTextRenderState();
      }

      String label = alreadyUnlocked ? this.distort(this.tr("bestiary.progress.slot.unlocked")) : this.distort(this.tr(labelKey));
      int textColor = alreadyUnlocked ? -13413069 : (hasItem ? -14540254 : -11184811);
      this.drawSplitNoShadow(label, slotX + 26, cardY + 6, cardW - 32, textColor);
   }

   private void drawListPanel() {
      fill(this.listX - 2, this.listY - 2, this.listX + this.listW + 2, this.listY + this.listH + 2, 1426063360);
      fill(this.listX - 1, this.listY - 1, this.listX + this.listW + 1, this.listY + this.listH + 1, 1728053247);
      fill(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, 285212671);
   }

   private void rebuildLines() {
      this.lines.clear();
      if (!CurrentProgressClientCache.hasData) {
         this.lines.add(new Line(this.distort(this.tr("bestiary.progress.loading")), 2236962, true));
      } else {
         if (CurrentProgressClientCache.phaseUnlocked) {
            int phase = CurrentProgressClientCache.phase;
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.phase_header", phase)), 6684672, true));
            this.addPhaseLines(phase);
            if (this.showPriorPhases) {
               this.lines.add(new Line("", 2236962, false));
               this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior_phases.header")), 6684672, true));
               this.addPriorPhaseLines(phase);
            }
         } else {
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.phase_locked_header")), 6684672, true));
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.phase_locked_body")), 2236962, false));
         }

         this.lines.add(new Line("", 2236962, false));
         if (CurrentProgressClientCache.udUnlocked) {
            int udl = CurrentProgressClientCache.udl;
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.ud_header", udl)), 6684672, true));
            this.addUDLines(udl);
            if (this.showPriorUD) {
               this.lines.add(new Line("", 2236962, false));
               this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior_ud.header")), 6684672, true));
               this.addPriorUDLines(udl);
            }
         } else {
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.ud_locked_header")), 6684672, true));
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.ud_locked_body")), 2236962, false));
         }

      }
   }

   private void addPhaseLines(int phase) {
      switch (phase) {
         case 0:
            this.bullet("bestiary.progress.phase.0.0");
            this.bullet("bestiary.progress.phase.0.1");
            break;
         case 1:
            this.bullet("bestiary.progress.phase.1.0");
            this.bullet("bestiary.progress.phase.1.1");
            break;
         case 2:
            this.bullet("bestiary.progress.phase.2.0");
            this.bullet("bestiary.progress.phase.2.1");
            break;
         case 3:
            this.bullet("bestiary.progress.phase.3.0", pct(CurrentProgressClientCache.phaseReinforcementChance));
            this.bullet("bestiary.progress.phase.3.1", pct(CurrentProgressClientCache.beckonStageIGrowPenalty), pct(CurrentProgressClientCache.beckonStageIIGrowPenalty), pct(CurrentProgressClientCache.beckonStageIIIGrowPenalty));
            this.bullet("bestiary.progress.phase.3.2", raw(CurrentProgressClientCache.phasePassiveGain));
            this.bullet("bestiary.progress.phase.3.3");
            this.addExtraPhaseLines(3, 4);
            break;
         case 4:
            this.bullet("bestiary.progress.phase.4.0", pct(CurrentProgressClientCache.beckonStageIIGrowPenalty), pct(CurrentProgressClientCache.beckonStageIIIGrowPenalty));
            this.bullet("bestiary.progress.phase.4.1", raw(CurrentProgressClientCache.phasePassiveGain));
            this.bullet("bestiary.progress.phase.4.2", pct(CurrentProgressClientCache.phaseReinforcementChance));
            this.bullet("bestiary.progress.phase.4.3");
            this.bullet("bestiary.progress.phase.4.4");
            this.addExtraPhaseLines(4, 5);
            break;
         case 5:
            this.bullet("bestiary.progress.phase.5.0", raw(CurrentProgressClientCache.phasePassiveGain));
            this.bullet("bestiary.progress.phase.5.1", CurrentProgressClientCache.phaseSleepPenalty);
            this.bullet("bestiary.progress.phase.5.2", pct(CurrentProgressClientCache.beckonStageIIIGrowPenalty));
            this.bullet("bestiary.progress.phase.5.3");
            this.bullet("bestiary.progress.phase.5.4");
            this.bullet("bestiary.progress.phase.5.5");
            this.bullet("bestiary.progress.phase.5.6", pct(CurrentProgressClientCache.phaseReinforcementChance));
            this.addExtraPhaseLines(5, 7);
            break;
         case 6:
            this.bullet("bestiary.progress.phase.6.0");
            this.bullet("bestiary.progress.phase.6.1", raw(CurrentProgressClientCache.phasePassiveGain));
            this.bullet("bestiary.progress.phase.6.2");
            this.bullet("bestiary.progress.phase.6.3", pct(CurrentProgressClientCache.phaseCothSpawnChance));
            this.bullet("bestiary.progress.phase.6.4", pct(CurrentProgressClientCache.phaseCropStuntChance));
            this.bullet("bestiary.progress.phase.6.5", pct(CurrentProgressClientCache.phaseReinforcementChance));
            this.addExtraPhaseLines(6, 6);
            break;
         case 7:
            this.bullet("bestiary.progress.phase.7.0", pct(CurrentProgressClientCache.phaseCothSpawnChance));
            this.bullet("bestiary.progress.phase.7.1", raw(CurrentProgressClientCache.phasePassiveGain));
            this.bullet("bestiary.progress.phase.7.2", pct(CurrentProgressClientCache.phaseCropStuntChance));
            this.bullet("bestiary.progress.phase.7.3", pct(CurrentProgressClientCache.phaseReinforcementChance));
            this.addExtraPhaseLines(7, 4);
            break;
         case 8:
            this.bullet("bestiary.progress.phase.8.0", raw(CurrentProgressClientCache.phasePassiveGain));
            this.bullet("bestiary.progress.phase.8.1", pct(CurrentProgressClientCache.phaseCothSpawnChance));
            this.bullet("bestiary.progress.phase.8.2", pct(CurrentProgressClientCache.phaseCropStuntChance));
            this.bullet("bestiary.progress.phase.8.3", pct(CurrentProgressClientCache.phaseReinforcementChance));
            this.addExtraPhaseLines(8, 4);
            break;
         case 9:
            this.addExtraPhaseLines(9, 0);
            break;
         case 10:
            this.addExtraPhaseLines(10, 0);
            break;
         default:
            this.bullet("bestiary.progress.phase.unknown.0");
      }

   }

   private void addPriorPhaseLines(int currentPhase) {
      int maxKnown = Math.min(currentPhase - 1, 8);
      if (maxKnown < 0) {
         this.bullet("bestiary.progress.prior.none");
      } else {
         for(int p = 0; p <= maxKnown; ++p) {
            this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior.phase_marker", p)), 5588036, true));
            this.addPhaseLines(p);
         }

      }
   }

   private void addPriorUDLines(int currentUD) {
      boolean any = false;
      if (currentUD >= CurrentProgressClientCache.udDislodgmentLevel) {
         this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior.ud_marker", CurrentProgressClientCache.udDislodgmentLevel)), 5588036, true));
         this.bullet("bestiary.progress.ud.dislodgment", CurrentProgressClientCache.udDislodgmentLevel);
         this.bullet("bestiary.progress.ud.merge", CurrentProgressClientCache.udMergeLevel);
         any = true;
      }

      if (currentUD >= CurrentProgressClientCache.udCollectiveConsciousnessLevel) {
         this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior.ud_marker", CurrentProgressClientCache.udCollectiveConsciousnessLevel)), 5588036, true));
         this.bullet("bestiary.progress.ud.collective_consciousness", CurrentProgressClientCache.udCollectiveConsciousnessLevel);
         this.bullet("bestiary.progress.ud.scent", CurrentProgressClientCache.udScentLevel);
         this.bullet("bestiary.progress.ud.vectorless", CurrentProgressClientCache.udVectorlessLevel);
         any = true;
      }

      if (currentUD >= CurrentProgressClientCache.udNestsLevel) {
         this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior.ud_marker", CurrentProgressClientCache.udNestsLevel)), 5588036, true));
         this.bullet("bestiary.progress.ud.nests", CurrentProgressClientCache.udNestsLevel);
         this.bullet("bestiary.progress.ud.variants", CurrentProgressClientCache.udVariantsLevel);
         any = true;
      }

      if (currentUD >= CurrentProgressClientCache.udColoniesLevel) {
         this.lines.add(new Line(this.distort(this.tr("bestiary.progress.prior.ud_marker", CurrentProgressClientCache.udColoniesLevel)), 5588036, true));
         this.bullet("bestiary.progress.ud.colonies", CurrentProgressClientCache.udColoniesLevel);
         this.bullet("bestiary.progress.ud.hives", CurrentProgressClientCache.udHivesLevel);
         this.bullet("bestiary.progress.ud.nodes", CurrentProgressClientCache.udNodesLevel);
         any = true;
      }

      if (!any) {
         this.bullet("bestiary.progress.prior.none");
      }

   }

   private void addUDLines(int udl) {
      boolean any = false;
      if (udl >= CurrentProgressClientCache.udDislodgmentLevel) {
         this.bullet("bestiary.progress.ud.dislodgment", CurrentProgressClientCache.udDislodgmentLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udMergeLevel) {
         this.bullet("bestiary.progress.ud.merge", CurrentProgressClientCache.udMergeLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udCollectiveConsciousnessLevel) {
         this.bullet("bestiary.progress.ud.collective_consciousness", CurrentProgressClientCache.udCollectiveConsciousnessLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udScentLevel) {
         this.bullet("bestiary.progress.ud.scent", CurrentProgressClientCache.udScentLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udVectorlessLevel) {
         this.bullet("bestiary.progress.ud.vectorless", CurrentProgressClientCache.udVectorlessLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udNestsLevel) {
         this.bullet("bestiary.progress.ud.nests", CurrentProgressClientCache.udNestsLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udVariantsLevel) {
         this.bullet("bestiary.progress.ud.variants", CurrentProgressClientCache.udVariantsLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udColoniesLevel) {
         this.bullet("bestiary.progress.ud.colonies", CurrentProgressClientCache.udColoniesLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udHivesLevel) {
         this.bullet("bestiary.progress.ud.hives", CurrentProgressClientCache.udHivesLevel);
         any = true;
      }

      if (udl >= CurrentProgressClientCache.udNodesLevel) {
         this.bullet("bestiary.progress.ud.nodes", CurrentProgressClientCache.udNodesLevel);
         any = true;
      }

      if (CurrentProgressClientCache.udMobChance > (double)0.0F) {
         this.bullet("bestiary.progress.ud.mob_chance", pct(CurrentProgressClientCache.udMobChance));
         any = true;
      }

      if (!any) {
         this.bullet("bestiary.progress.ud.none");
      }

   }

   private void bullet(String key, Object... args) {
      this.lines.add(new Line(this.distort(this.tr("bestiary.progress.bullet", this.tr(key, args))), 2236962, false));
   }

   private void rebuildHoverTerms() {
      this.hoverTerms.clear();
      this.addHoverTerm("bestiary.progress.term.coth", "bestiary.progress.term.coth.tooltip");
      this.addHoverTerm("bestiary.progress.term.reinforcement", "bestiary.progress.term.reinforcement.tooltip");
      this.addHoverTerm("bestiary.progress.term.beckons", "bestiary.progress.term.beckons.tooltip");
      this.addHoverTerm("bestiary.progress.term.passive_points", "bestiary.progress.term.passive_points.tooltip");
      this.addHoverTerm("bestiary.progress.term.crop_growth", "bestiary.progress.term.crop_growth.tooltip");
      this.addHoverTerm("bestiary.progress.term.feral", "bestiary.progress.term.feral.tooltip");
      this.addHoverTerm("bestiary.progress.term.assimilated", "bestiary.progress.term.assimilated.tooltip");
      this.addHoverTerm("bestiary.progress.term.buglins", "bestiary.progress.term.buglins.tooltip");
      this.addHoverTerm("bestiary.progress.term.rupters", "bestiary.progress.term.rupters.tooltip");
      this.addHoverTerm("bestiary.progress.term.fishing", "bestiary.progress.term.fishing.tooltip");
      this.addHoverTerm("bestiary.progress.term.dislodgment", "bestiary.progress.term.dislodgment.tooltip");
      this.addHoverTerm("bestiary.progress.term.merge", "bestiary.progress.term.merge.tooltip");
      this.addHoverTerm("bestiary.progress.term.collective_consciousness", "bestiary.progress.term.collective_consciousness.tooltip");
      this.addHoverTerm("bestiary.progress.term.scent", "bestiary.progress.term.scent.tooltip");
      this.addHoverTerm("bestiary.progress.term.vectorless", "bestiary.progress.term.vectorless.tooltip");
      this.addHoverTerm("bestiary.progress.term.nests", "bestiary.progress.term.nests.tooltip");
      this.addHoverTerm("bestiary.progress.term.variants", "bestiary.progress.term.variants.tooltip");
      this.addHoverTerm("bestiary.progress.term.colonies", "bestiary.progress.term.colonies.tooltip");
      this.addHoverTerm("bestiary.progress.term.hives", "bestiary.progress.term.hives.tooltip");
      this.addHoverTerm("bestiary.progress.term.nodes", "bestiary.progress.term.nodes.tooltip");
      this.addHoverTerm("bestiary.progress.term.ubiquitous_mob_chance", "bestiary.progress.term.ubiquitous_mob_chance.tooltip");
   }

   private void addHoverTerm(String termKey, String tooltipKey) {
      String term = this.tr(termKey);
      String tooltip = this.tr(tooltipKey);
      if (term.equals(termKey) && "bestiary.progress.term.ubiquitous_mob_chance".equals(termKey)) {
         term = "Ubiquitous mob list swap chance";
      }

      if (tooltip.equals(tooltipKey) && "bestiary.progress.term.ubiquitous_mob_chance.tooltip".equals(tooltipKey)) {
         tooltip = "Chance for the system to use the Ubiquitous Development mob list instead of the normal evolution-phase mob list.";
      }

      if (term != null && !term.trim().isEmpty()) {
         if (!term.equals(termKey)) {
            this.hoverTerms.add(new HoverTerm(term, tooltip));
         }
      }
   }

   private void drawProgressList() {
      this.hoverWords.clear();
      MainWindow sr = this.minecraft.getWindow();
      int scale = sr.getGuiScale();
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
      GL11.glEnable(3089);
      GL11.glScissor(scX, scY, scW, scH);
      int y = this.listY + 6 - this.scroll;

      for(Line line : this.lines) {
         y = this.drawWrappedLine(line, this.listX + 8, y, this.listW - 16);
      }

      GL11.glDisable(3089);
      this.drawScrollbar();
   }

   private int drawWrappedLine(Line line, int x, int y, int width) {
      if (line.text != null && !line.text.isEmpty()) {
         for(String part : this.font.split(line.text, width)) {
            if (y > this.listY - 12 && y < this.listY + this.listH + 12) {
               if (line.header) {
                  fill(x - 4, y - 2, x + width + 2, y + 10, 352321535);
               }

               this.resetTextRenderState();
               this.font.drawShadow(part, (float)x, (float)y, line.color, false);
               this.drawHoverTerms(part, x, y);
            }

            y += 12;
         }

         return y + 1;
      } else {
         return y + 8;
      }
   }

   private void drawHoverTerms(String text, int x, int y) {
      for(HoverTerm term : this.hoverTerms) {
         this.markHoverTerm(text, term, x, y);
      }

   }

   private void markHoverTerm(String text, HoverTerm term, int x, int y) {
      int searchFrom = 0;
      String haystack = text;

      int index;
      for(String needle = term.term; searchFrom < text.length(); searchFrom = index + Math.max(1, term.term.length())) {
         index = haystack.indexOf(needle, searchFrom);
         if (index < 0) {
            index = text.toLowerCase(Locale.ROOT).indexOf(term.term.toLowerCase(Locale.ROOT), searchFrom);
         }

         if (index < 0) {
            return;
         }

         String before = text.substring(0, index);
         String matched = text.substring(index, Math.min(text.length(), index + term.term.length()));
         int tx = x + this.font.width(before);
         int tw = this.font.width(matched);
         fill(tx, y + 9, tx + tw, y + 10, -1436155904);
         this.hoverWords.add(new HoverWord(tx, y, tw, 10, term.tooltip));
      }

   }

   private void addExtraPhaseLines(int phase, int startIndex) {
      for(int i = startIndex; i < 64; ++i) {
         String key = "bestiary.progress.phase." + phase + "." + i;
         if (!I18n.exists(key)) {
            break;
         }

         this.bullet(key);
      }

   }

   private void drawHover(int mouseX, int mouseY) {
      int dx = this.toDesignX(mouseX);
      int dy = this.toDesignY(mouseY);

      for(HoverWord word : this.hoverWords) {
         if (dx >= word.x && dx < word.x + word.w && dy >= word.y && dy < word.y + word.h) {
            List<String> tip = this.font.split(word.tooltip, 220);
            this.renderTooltip(tip, mouseX, mouseY);
            return;
         }
      }

   }

   private void drawScrollbar() {
      int maxScroll = this.getMaxScroll();
      if (maxScroll > 0) {
         int barX = this.listX + this.listW - 5;
         int barY = this.listY + 4;
         int barH = this.listH - 8;
         fill(barX, barY, barX + 2, barY + barH, 1711276032);
         int thumbH = Math.max(14, (int)((float)(barH * this.listH) / (float)Math.max(this.listH, this.getContentHeight())));
         int thumbY = barY + (int)((float)(barH - thumbH) * ((float)this.scroll / (float)maxScroll));
         fill(barX - 1, thumbY, barX + 3, thumbY + thumbH, -1439493871);
      }
   }

   private int getContentHeight() {
      int y = 0;

      for(Line line : this.lines) {
         if (line.text != null && !line.text.isEmpty()) {
            List<String> wrapped = this.font.split(line.text, this.listW - 16);
            y += wrapped.size() * 12 + 1;
         } else {
            y += 8;
         }
      }

      return y + 12;
   }

   private int getMaxScroll() {
      return Math.max(0, this.getContentHeight() - this.listH + 12);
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

   private boolean isOverSlot(int dx, int dy, int sx, int sy) {
      return dx >= sx && dx < sx + 20 && dy >= sy && dy < sy + 20;
   }

   private void resetTextRenderState() {
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableLighting();
      RenderSystem.disableDepthTest();
      RenderSystem.itemEntityTranslucentCull();
      RenderSystem.enableTexture();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
   }

   private void drawCenteredNoShadow(String text, int x, int y, int color) {
      this.resetTextRenderState();
      this.font.drawShadow(text, (float)(x - this.font.width(text) / 2), (float)y, color, false);
   }

   private void drawSplitNoShadow(String text, int x, int y, int width, int color) {
      if (text != null && !text.isEmpty()) {
         List<String> wrapped = this.font.split(text, width);
         this.resetTextRenderState();

         for(String line : wrapped) {
            this.font.drawShadow(line, (float)x, (float)y, color, false);
            y += 10;
         }

      }
   }

   private static String pct(double value) {
      return String.format(Locale.ROOT, "%.1f%%", value * (double)100.0F);
   }

   private static String raw(double value) {
      return String.format(Locale.ROOT, "%.2f", value);
   }

   private static class Line {
      final String text;
      final int color;
      final boolean header;

      Line(String text, int color, boolean header) {
         this.text = text;
         this.color = color;
         this.header = header;
      }
   }

   private static class HoverTerm {
      final String term;
      final String tooltip;

      HoverTerm(String term, String tooltip) {
         this.term = term;
         this.tooltip = tooltip;
      }
   }

   private static class HoverWord {
      final int x;
      final int y;
      final int w;
      final int h;
      final String tooltip;

      HoverWord(int x, int y, int w, int h, String tooltip) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.tooltip = tooltip;
      }
   }
}

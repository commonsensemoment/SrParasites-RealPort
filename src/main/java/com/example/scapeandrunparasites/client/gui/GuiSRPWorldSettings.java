package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldEntitySpawner;
import com.example.scapeandrunparasites.world.star.SRPStarWorldEvents;
import java.io.IOException;
import java.util.Arrays;
import net.minecraft.util.text.TextFormatting;

public class GuiSRPWorldSettings extends Screen {
   private final Screen parent;
   private static final int BTN_DONE = 0;
   private static final int BTN_DIFFICULTY = 10;
   private static final int BTN_CHALLENGE = 11;
   private static final int BTN_METEOR = 12;
   private static final int BTN_VECTORS = 13;
   private static final int BTN_STAR_TYPE = 14;
   private static final int BTN_MUSHROOM_TREES = 15;
   private static final int BTN_FRACTURED_TERRAIN = 16;
   private static final int BUTTON_W = 176;
   private static final int BUTTON_H = 20;
   private int previewX;
   private int previewY;
   private int previewW;
   private int previewH;
   private GuiButtonCycle difficultyBtn;
   private GuiButtonCycle challengeBtn;
   private static boolean pendingVectorsEnabled = false;
   private GuiButtonCycle meteorBtn;
   private GuiButtonCycle vectorsBtn;
   private GuiButtonCycle starTypeBtn;
   private GuiButtonCycle mushroomTreesBtn;
   private GuiButtonCycle fracturedTerrainBtn;
   private static int pendingStarType = 0;
   private boolean pendingMushroomTreesEnabled = false;
   private boolean pendingFracturedTerrainEnabled = false;
   private static final int BTN_CFG_GENERAL = 20;
   private static final int BTN_CFG_WORLD = 21;
   private static final int BTN_CFG_SYSTEMS = 22;
   private static final int BTN_CFG_MOBS = 23;

   public GuiSRPWorldSettings(Screen parent) {
      this.parent = parent;
   }

   public void init() {
      this.buttons.clear();
      int centerX = this.width / 2;
      int topY = 60;
      int gap = 12;
      int previewDefaultW = 160;
      int totalW = 176 + gap + previewDefaultW;
      int leftX = centerX - totalW / 2;
      this.previewX = leftX + 176 + gap;
      this.previewY = topY - 4;
      this.previewW = Math.min(previewDefaultW, this.width - this.previewX - 12);
      this.previewH = 122;
      if (this.previewW < 110) {
         this.previewW = 110;
      }

      this.difficultyBtn = new GuiButtonCycle(10, leftX, topY, 176, 20, "gui.srparasites.worldsettings.difficulty", new String[]{"gui.srparasites.worldsettings.difficulty.easy", "gui.srparasites.worldsettings.difficulty.normal", "gui.srparasites.worldsettings.difficulty.hard", "gui.srparasites.worldsettings.difficulty.impossible"}, 1);
      this.meteorBtn = new GuiButtonCycle(12, leftX, topY + 48, 176, 20, "gui.srparasites.worldsettings.meteor", new String[]{"gui.srparasites.worldsettings.meteor.on", "gui.srparasites.worldsettings.meteor.off"}, 1);
      pendingStarType = SRPWorldEntitySpawner.starType;
      this.starTypeBtn = new GuiButtonCycle(14, leftX, topY + 72, 176, 20, "gui.srparasites.worldsettings.star", new String[]{"gui.srparasites.worldsettings.star.normal", "gui.srparasites.worldsettings.star.cold"}, pendingStarType);
      this.mushroomTreesBtn = new GuiButtonCycle(15, leftX, topY + 96, 176, 20, "gui.srparasites.worldsettings.mushroom_trees", new String[]{"gui.srparasites.worldsettings.mushroom_trees.on", "gui.srparasites.worldsettings.mushroom_trees.off"}, this.pendingMushroomTreesEnabled ? 0 : 1);
      this.mushroomTreesBtn.visible = pendingStarType == 1;
      this.fracturedTerrainBtn = new GuiButtonCycle(16, leftX, topY + 120, 176, 20, "gui.srparasites.worldsettings.fractured", new String[]{"gui.srparasites.worldsettings.fractured.on", "gui.srparasites.worldsettings.fractured.off"}, this.pendingFracturedTerrainEnabled ? 0 : 1);
      this.fracturedTerrainBtn.visible = pendingStarType == 1;
      this.buttons.add(this.difficultyBtn);
      this.buttons.add(this.meteorBtn);
      this.buttons.add(this.starTypeBtn);
      this.buttons.add(this.mushroomTreesBtn);
      this.buttons.add(this.fracturedTerrainBtn);
      this.buttons.add(new Button(0, centerX - 100, this.height - 28, 200, 20, I18n.get("gui.srparasites.worldsettings.done", new Object[0])));
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 0) {
         boolean coldStar = pendingStarType == 1;
         boolean mushroomTrees = coldStar && this.pendingMushroomTreesEnabled;
         boolean fracturedTerrain = coldStar && this.pendingFracturedTerrainEnabled;
         SRPStarWorldEvents.markCreatingWorld(pendingStarType, mushroomTrees, fracturedTerrain);
         SRPWorldEntitySpawner.starType = pendingStarType;
         this.minecraft.setScreen(this.parent);
      } else {
         if (button instanceof GuiButtonCycle) {
            GuiButtonCycle cyc = (GuiButtonCycle)button;
            cyc.cycle();
         }

         if (button.field_146127_k == 12) {
            SRPConfigWorld.meteorActive = !SRPConfigWorld.meteorActive;
            SRPWorldEntitySpawner.triggerSPAWNING = SRPConfigWorld.meteorActive;
         }

         if (button.field_146127_k == 14) {
            pendingStarType = (pendingStarType + 1) % 2;
            SRPWorldEntitySpawner.starType = pendingStarType;
            boolean coldStar = pendingStarType == 1;
            if (this.mushroomTreesBtn != null) {
               this.mushroomTreesBtn.visible = coldStar;
            }

            if (!coldStar) {
               this.pendingFracturedTerrainEnabled = false;
            }

            if (this.fracturedTerrainBtn != null) {
               this.fracturedTerrainBtn.visible = coldStar;
            }
         }

         if (button.field_146127_k == 15) {
            this.pendingMushroomTreesEnabled = !this.pendingMushroomTreesEnabled;
         }

         if (button.field_146127_k == 16) {
            if (pendingStarType == 1) {
               this.pendingFracturedTerrainEnabled = !this.pendingFracturedTerrainEnabled;
            } else {
               this.pendingFracturedTerrainEnabled = false;
            }
         }

         if (button.field_146127_k == 10) {
            SRPWorldEntitySpawner.choiceNUMBER = (SRPWorldEntitySpawner.choiceNUMBER + 1) % 4;
         }

         if (button.field_146127_k == 20) {
            this.minecraft.setScreen(new GuiSRPConfigView(this, SRPConfigFile.GENERAL));
         } else if (button.field_146127_k == 21) {
            this.minecraft.setScreen(new GuiSRPConfigView(this, SRPConfigFile.WORLD));
         } else if (button.field_146127_k == 22) {
            this.minecraft.setScreen(new GuiSRPConfigView(this, SRPConfigFile.SYSTEMS));
         } else if (button.field_146127_k == 23) {
            this.minecraft.setScreen(new GuiSRPConfigView(this, SRPConfigFile.MOBS));
         }
      }
   }

   private void syncButtonToOption(GuiButtonCycle button, String targetKey) {
      if (button != null) {
         for(int i = 0; i < 8; ++i) {
            if (targetKey.equals(button.getCurrentOptionKey())) {
               return;
            }

            button.cycle();
         }

      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.syncButtonToOption(this.meteorBtn, SRPConfigWorld.meteorActive ? "gui.srparasites.worldsettings.meteor.on" : "gui.srparasites.worldsettings.meteor.off");
      String difficultyKey;
      switch (SRPWorldEntitySpawner.choiceNUMBER) {
         case 0:
            difficultyKey = "gui.srparasites.worldsettings.difficulty.easy";
            break;
         case 1:
         default:
            difficultyKey = "gui.srparasites.worldsettings.difficulty.normal";
            break;
         case 2:
            difficultyKey = "gui.srparasites.worldsettings.difficulty.hard";
            break;
         case 3:
            difficultyKey = "gui.srparasites.worldsettings.difficulty.impossible";
      }

      this.syncButtonToOption(this.difficultyBtn, difficultyKey);
      String starTypeKey;
      switch (pendingStarType) {
         case 0:
         default:
            starTypeKey = "gui.srparasites.worldsettings.star.normal";
            break;
         case 1:
            starTypeKey = "gui.srparasites.worldsettings.star.cold";
      }

      this.syncButtonToOption(this.starTypeBtn, starTypeKey);
      if (this.mushroomTreesBtn != null) {
         this.mushroomTreesBtn.visible = pendingStarType == 1;
         this.syncButtonToOption(this.mushroomTreesBtn, this.pendingMushroomTreesEnabled ? "gui.srparasites.worldsettings.mushroom_trees.on" : "gui.srparasites.worldsettings.mushroom_trees.off");
      }

      if (this.fracturedTerrainBtn != null) {
         boolean coldStar = pendingStarType == 1;
         this.fracturedTerrainBtn.visible = coldStar;
         if (!coldStar) {
            this.pendingFracturedTerrainEnabled = false;
         }

         this.syncButtonToOption(this.fracturedTerrainBtn, this.pendingFracturedTerrainEnabled ? "gui.srparasites.worldsettings.fractured.on" : "gui.srparasites.worldsettings.fractured.off");
      }

      this.renderBackground();
      this.drawCenteredString(this.font, I18n.get("gui.srparasites.worldsettings.title", new Object[0]), this.width / 2, 20, 16777215);
      this.drawCenteredString(this.font, I18n.get("gui.srparasites.worldsettings.subtitle", new Object[0]), this.width / 2, 34, 11184810);
      GuiSRPWorldPreview.draw(this.minecraft, this.previewX, this.previewY, this.previewW, this.previewH, SRPWorldEntitySpawner.choiceNUMBER, SRPConfigWorld.meteorActive, pendingStarType, partialTicks);
      super.render(mouseX, mouseY, partialTicks);
      this.drawTooltips(mouseX, mouseY);
   }

   private void drawTooltips(int mouseX, int mouseY) {
      if (this.difficultyBtn != null && this.difficultyBtn.func_146115_a()) {
         String opt = this.difficultyBtn.getCurrentOptionKey();
         if ("gui.srparasites.worldsettings.challenge.off".equals(opt)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.challenge.off", new Object[0])), mouseX, mouseY);
         }

         if ("gui.srparasites.worldsettings.difficulty.easy".equals(opt)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.difficulty.easy", new Object[0])), mouseX, mouseY);
         } else if ("gui.srparasites.worldsettings.difficulty.normal".equals(opt)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.difficulty.normal", new Object[0])), mouseX, mouseY);
         } else if ("gui.srparasites.worldsettings.difficulty.hard".equals(opt)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.difficulty.hard", new Object[0])), mouseX, mouseY);
         } else if ("gui.srparasites.worldsettings.difficulty.impossible".equals(opt)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.difficulty.impossible", new Object[0])), mouseX, mouseY);
         } else if (this.starTypeBtn != null && this.starTypeBtn.func_146115_a()) {
            String optKey = this.starTypeBtn.getCurrentOptionKey();
            if ("gui.srparasites.worldsettings.star.cold".equals(optKey)) {
               this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.star.cold", new Object[0])), mouseX, mouseY);
            } else {
               this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.star.normal", new Object[0])), mouseX, mouseY);
            }

            return;
         }

      } else if (this.challengeBtn != null && this.challengeBtn.func_146115_a()) {
         String optKey = this.challengeBtn.getCurrentOptionKey();
         if ("gui.srparasites.worldsettings.challenge.c1".equals(optKey)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.challenge.c1", new Object[0])), mouseX, mouseY);
         } else if ("gui.srparasites.worldsettings.challenge.c2".equals(optKey)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.challenge.c2", new Object[0])), mouseX, mouseY);
         } else if ("gui.srparasites.worldsettings.challenge.c3".equals(optKey)) {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.challenge.c3", new Object[0])), mouseX, mouseY);
         } else {
            this.renderTooltip(Arrays.asList(I18n.get("gui.srparasites.worldsettings.tooltip.challenge", new Object[0])), mouseX, mouseY);
         }

      } else if (this.meteorBtn != null && this.meteorBtn.func_146115_a()) {
         int dayTicks = SRPConfig.dayTickValue > 0 ? SRPConfig.dayTickValue : 24000;
         int gateTicks = SRPConfig.spawnDays;
         int checkTicks = SRPConfigWorld.meteorTick;
         double gateDays = (double)gateTicks / (double)dayTicks;
         double checkDays = (double)checkTicks / (double)dayTicks;
         double chancePct = SRPConfigWorld.meteorChance * (double)100.0F;
         this.renderTooltip(Arrays.asList(TextFormatting.RED + I18n.get("gui.srparasites.worldsettings.meteor", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.meteor", new Object[]{String.format("%.2f", gateDays), String.format("%.3f", checkDays), String.format("%,d", checkTicks), String.format("%.2f", chancePct)}), SRPConfigWorld.meteorActive ? TextFormatting.DARK_RED + I18n.get("gui.srparasites.worldsettings.tooltip.meteor.active", new Object[0]) : TextFormatting.DARK_GREEN + I18n.get("gui.srparasites.worldsettings.tooltip.meteor.inactive", new Object[0])), mouseX, mouseY);
      } else if (this.starTypeBtn != null && this.starTypeBtn.func_146115_a()) {
         String optKey = this.starTypeBtn.getCurrentOptionKey();
         if ("gui.srparasites.worldsettings.star.cold".equals(optKey)) {
            this.renderTooltip(Arrays.asList(TextFormatting.AQUA + I18n.get("gui.srparasites.worldsettings.star.cold", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.star.cold.1", new Object[0]), TextFormatting.BLUE + I18n.get("gui.srparasites.worldsettings.tooltip.star.cold.2", new Object[0]), TextFormatting.WHITE + I18n.get("gui.srparasites.worldsettings.tooltip.star.cold.3", new Object[0])), mouseX, mouseY);
         } else if ("gui.srparasites.worldsettings.star.warm".equals(optKey)) {
            this.renderTooltip(Arrays.asList(TextFormatting.GOLD + I18n.get("gui.srparasites.worldsettings.star.warm", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.star.warm.1", new Object[0]), TextFormatting.YELLOW + I18n.get("gui.srparasites.worldsettings.tooltip.star.warm.2", new Object[0]), TextFormatting.RED + I18n.get("gui.srparasites.worldsettings.tooltip.star.warm.3", new Object[0])), mouseX, mouseY);
         } else {
            this.renderTooltip(Arrays.asList(TextFormatting.GREEN + I18n.get("gui.srparasites.worldsettings.star.normal", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.star.normal.1", new Object[0]), TextFormatting.WHITE + I18n.get("gui.srparasites.worldsettings.tooltip.star.normal.2", new Object[0])), mouseX, mouseY);
         }

      } else if (this.mushroomTreesBtn != null && this.mushroomTreesBtn.visible && this.mushroomTreesBtn.func_146115_a()) {
         this.renderTooltip(Arrays.asList(TextFormatting.DARK_GREEN + I18n.get("gui.srparasites.worldsettings.mushroom_trees", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.mushroom_trees.1", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.mushroom_trees.2", new Object[0]), this.pendingMushroomTreesEnabled ? TextFormatting.RED + I18n.get("gui.srparasites.worldsettings.tooltip.mushroom_trees.warning", new Object[0]) : TextFormatting.GREEN + I18n.get("gui.srparasites.worldsettings.tooltip.mushroom_trees.off", new Object[0])), mouseX, mouseY);
      } else if (this.fracturedTerrainBtn != null && this.fracturedTerrainBtn.visible && this.fracturedTerrainBtn.func_146115_a()) {
         this.renderTooltip(Arrays.asList(TextFormatting.DARK_RED + I18n.get("gui.srparasites.worldsettings.fractured", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.fractured.1", new Object[0]), TextFormatting.GRAY + I18n.get("gui.srparasites.worldsettings.tooltip.fractured.2", new Object[0]), this.pendingFracturedTerrainEnabled ? TextFormatting.RED + I18n.get("gui.srparasites.worldsettings.tooltip.fractured.warning", new Object[0]) : TextFormatting.GREEN + I18n.get("gui.srparasites.worldsettings.tooltip.fractured.off", new Object[0])), mouseX, mouseY);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}

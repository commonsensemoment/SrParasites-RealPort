package com.example.scapeandrunparasites.bestiary.client.gui;

import com.example.scapeandrunparasites.bestiary.blocks.BlockBestiaryEntry;
import com.example.scapeandrunparasites.bestiary.blocks.SRPBlockCompendiumRegistry;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

public class BlocksPage extends Screen {
   private final PlayerEntity player;
   private final Screen parent;
   private boolean isJumbled;
   private final List<BlockBestiaryEntry> discoveredBlocks = new ArrayList();
   private int scroll = 0;
   private static final ResourceLocation TEX_BACKGROUND = new ResourceLocation("srparasites", "textures/gui/bestiary/blocks_background.png");
   private static final ResourceLocation TEX_SLOT = new ResourceLocation("srparasites", "textures/gui/bestiary/slot.png");
   private static final int GRID_TOP = 40;
   private static final int GRID_BOTTOM = 210;
   private static final int CELL_SIZE = 20;
   private static final int CELL_PADDING = 4;
   private static final int CELL_STRIDE = 24;
   private static final int GAP_COLS = 4;
   private static final int GRID_Y_OFFSET = 8;
   private static final int PAGE_INNER_SHIFT = 10;

   private String distort(String s) {
      return GuiDistortionHelper.jamTextIfNeeded(s, this.isJumbled);
   }

   public BlocksPage(PlayerEntity player, Screen parent) {
      this.player = player;
      this.parent = parent;
   }

   public void init() {
      super.init();
      this.buttons.clear();
      this.isJumbled = GuiDistortionHelper.isDistortionActive(this.minecraft);
      this.buttons.add(new Button(1, 10, 10, 60, 20, this.distort("< " + I18n.get("bestiary.blocks.home", new Object[0]))));
      this.syncDiscoveredBlocks();
   }

   private void syncDiscoveredBlocks() {
      this.discoveredBlocks.clear();
      IBestiaryProgress prog = (IBestiaryProgress)this.player.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (prog != null) {
         for(BlockBestiaryEntry entry : SRPBlockCompendiumRegistry.all()) {
            if (prog.hasSeenBlock(entry.id)) {
               this.discoveredBlocks.add(entry);
            }
         }

         Collections.sort(this.discoveredBlocks, new Comparator<BlockBestiaryEntry>() {
            public int compare(BlockBestiaryEntry a, BlockBestiaryEntry b) {
               String an = I18n.get(a.nameKey, new Object[0]);
               String bn = I18n.get(b.nameKey, new Object[0]);
               return an.compareToIgnoreCase(bn);
            }
         });
         this.scroll = 0;
      }
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 1) {
         if (this.parent != null) {
            this.minecraft.setScreen(this.parent);
         } else {
            this.minecraft.setScreen((Screen)null);
         }

      }
   }

   public void func_146274_d() throws IOException {
      super.func_146274_d();
      int dWheel = Mouse.getEventDWheel();
      if (dWheel != 0) {
         int direction = (int)Math.signum((float)dWheel);
         int maxScroll = this.getMaxScroll();
         this.scroll -= direction * 12;
         if (this.scroll < 0) {
            this.scroll = 0;
         }

         if (this.scroll > maxScroll) {
            this.scroll = maxScroll;
         }

      }
   }

   private int getColumns() {
      int gapWidth = 96;
      int availableWidth = this.width - 40 - gapWidth;
      int cols = availableWidth / 24;
      if (cols < 2) {
         cols = 2;
      }

      return cols;
   }

   private int getMaxScroll() {
      if (this.discoveredBlocks.isEmpty()) {
         return 0;
      } else {
         int cols = this.getColumns();
         int rows = (this.discoveredBlocks.size() + cols - 1) / cols;
         int contentHeight = rows * 24;
         int viewHeight = 170;
         return Math.max(0, contentHeight - viewHeight);
      }
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.minecraft.getInstance().bind(TEX_BACKGROUND);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      int marginTop = 10;
      int marginBottom = 10;
      int marginSides = 20;
      int bgWidth = this.width - marginSides * 2;
      int bgHeight = this.height - marginTop - marginBottom;
      float texW = 256.0F;
      float texH = 256.0F;
      RenderSystem.pushMatrix();
      RenderSystem.translatef((float)marginSides, (float)marginTop, 0.0F);
      RenderSystem.scalef((float)bgWidth / texW, (float)bgHeight / texH, 1.0F);
      this.blit(0, 0, 0, 0, (int)texW, (int)texH);
      RenderSystem.popMatrix();
      int titleY = 22;
      int subtitleY = 32;
      this.drawCenteredString(this.font, this.distort(I18n.get("bestiary.blocks.title", new Object[0])), this.width / 2, titleY, 16777215);
      this.drawCenteredString(this.font, this.distort(I18n.get("bestiary.blocks.subtitle", new Object[0])), this.width / 2, subtitleY, 11184810);
      this.drawBlockGrid(mouseX, mouseY, partialTicks);
      super.render(mouseX, mouseY, partialTicks);
   }

   private void drawBlockGrid(int mouseX, int mouseY, float partialTicks) {
      if (this.discoveredBlocks.isEmpty()) {
         this.drawCenteredString(this.font, this.distort(I18n.get("bestiary.blocks.empty", new Object[0])), this.width / 2, 125, 6710886);
      } else {
         int slotsPerRow = this.getColumns();
         int leftCols = slotsPerRow / 2;
         int var10000 = slotsPerRow - leftCols;
         int gapWidthPx = 96;
         int totalRowWidth = slotsPerRow * 24 + gapWidthPx;
         int startX = (this.width - totalRowWidth) / 2;
         int yTop = 48 - this.scroll;
         BlockBestiaryEntry hovered = null;
         float t = ((float)this.player.tickCount + partialTicks) / 10.0F;
         RenderHelper.func_74520_c();
         RenderSystem.func_179091_B();

         for(int i = 0; i < this.discoveredBlocks.size(); ++i) {
            BlockBestiaryEntry entry = (BlockBestiaryEntry)this.discoveredBlocks.get(i);
            int row = i / slotsPerRow;
            int indexInRow = i % slotsPerRow;
            boolean isRightPage = indexInRow >= leftCols;
            int colLocal = isRightPage ? indexInRow - leftCols : indexInRow;
            int leftStartX = startX + 10;
            int rightStartX = startX + leftCols * 24 + gapWidthPx - 10;
            int cellX = isRightPage ? rightStartX + colLocal * 24 : leftStartX + colLocal * 24;
            int cellY = yTop + row * 24;
            if (cellY + 20 >= 40 && cellY <= 210) {
               boolean isHovered = mouseX >= cellX && mouseX <= cellX + 20 && mouseY >= cellY && mouseY <= cellY + 20;
               this.minecraft.getInstance().bind(TEX_SLOT);
               RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               blit(cellX, cellY, 0.0F, 0.0F, 20, 20, 20.0F, 20.0F);
               int iconSize = 16;
               int cellOffset = 2;
               int iconX = cellX + 2;
               int iconY = cellY + 2;
               float wiggleX = 0.0F;
               float wiggleY = 0.0F;
               if (isHovered) {
                  hovered = entry;
                  wiggleX = (float)Math.sin((double)(t * 2.0F)) * 0.4F;
                  wiggleY = (float)Math.sin((double)(t * 3.0F)) * 0.6F;
               }

               ItemStack stack = entry.icon;
               RenderSystem.pushMatrix();
               RenderSystem.translatef(wiggleX, wiggleY, 0.0F);
               Minecraft.getInstance().func_175599_af().func_180450_b(stack, iconX, iconY);
               RenderSystem.popMatrix();
               if (isHovered) {
                  RenderSystem.disableLighting();
                  RenderSystem.disableDepthTest();
                  fill(cellX - 1, cellY - 1, cellX + 20 + 1, cellY, -2130706433);
                  fill(cellX - 1, cellY, cellX, cellY + 20 + 1, -2130706433);
                  fill(cellX + 20, cellY, cellX + 20 + 1, cellY + 20 + 1, -2130706433);
                  fill(cellX - 1, cellY + 20, cellX + 20 + 1, cellY + 20 + 1, -2130706433);
                  RenderSystem.enableDepthTest();
                  RenderSystem.enableLighting();
               }
            }
         }

         RenderHelper.func_74518_a();
         if (hovered != null) {
            List<String> tooltip = new ArrayList();
            tooltip.add(this.distort(I18n.get(hovered.nameKey, new Object[0])));
            String lore = this.distort(I18n.get(hovered.loreKey, new Object[0]));
            if (!hovered.loreKey.equals(lore)) {
               tooltip.add(TextFormatting.GRAY + lore);
            }

            this.renderTooltip(tooltip, mouseX, mouseY);
            RenderSystem.disableLighting();
         }

      }
   }

   public boolean isPauseScreen() {
      return false;
   }
}

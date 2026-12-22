package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.container.ContainerInfuserFurnace;
import com.example.scapeandrunparasites.entity.tile.TileEntityInfuserFurnace;
import net.minecraft.util.ResourceLocation;

public class GuiInfuserFurnace extends GuiContainer {
   private static final ResourceLocation TEX_BG = new ResourceLocation("srparasites", "textures/gui/infuser_furnace.png");
   private final InventoryPlayer playerInv;
   private final TileEntityInfuserFurnace te;
   private static final int VANILLA_ARROW_X = 79;
   private static final int VANILLA_ARROW_Y = 35;
   private static final int ARROW_SHIFT_LEFT = 24;

   public GuiInfuserFurnace(InventoryPlayer playerInv, TileEntityInfuserFurnace te) {
      super(new ContainerInfuserFurnace(playerInv, te, playerInv.field_70458_d));
      this.playerInv = playerInv;
      this.te = te;
      this.imageWidth = 176;
      this.imageHeight = 166;
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      this.font.draw(I18n.get(this.te.getString(), new Object[0]), 8, 6, 4210752);
      this.font.draw(I18n.get("container.inventory", new Object[0]), 8, this.imageHeight - 96 + 2, 4210752);
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      int x = (this.width - this.imageWidth) / 2;
      int y = (this.height - this.imageHeight) / 2;
      this.minecraft.getInstance().bind(TEX_BG);
      this.blit(x, y, 0, 0, 176, 166);
      this.minecraft.getInstance().bind(TEX_BG);
      int smelt = Math.min(this.getCookScaled(this.te.getField(2), 24), 24);
      if (smelt > 0) {
         this.blit(x + 80, y + 35, 176, 14, smelt + 1, 16);
      }

      if (this.te.isBurning()) {
         int k = this.getBurnLeftScaled(13);
         this.blit(x + 56, y + 36 + 12 - k, 176, 12 - k, 14, k + 1);
      }

      int infuse = this.getCookScaled(this.te.getField(3), 24);
      if (infuse > 0) {
         this.blit(x + 80, y + 35, 176, 14, infuse + 1, 16);
      }

   }

   private int getCookScaled(int cook, int pixels) {
      return cook <= 0 ? 0 : cook * pixels / 200;
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      super.render(mouseX, mouseY, partialTicks);
      this.func_191948_b(mouseX, mouseY);
   }

   private int getBurnLeftScaled(int pixels) {
      int cur = this.te.getField(1);
      if (cur <= 0) {
         cur = 200;
      }

      int burn = this.te.getField(0);
      return burn <= 0 ? 0 : burn * pixels / cur;
   }
}

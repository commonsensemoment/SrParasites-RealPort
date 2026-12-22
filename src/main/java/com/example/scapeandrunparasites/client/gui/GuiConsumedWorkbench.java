package com.example.scapeandrunparasites.client.gui;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GuiConsumedWorkbench extends GuiContainer implements IRecipeShownListener {
   private static final ResourceLocation CRAFTING_TEX = new ResourceLocation("textures/gui/container/crafting_table.png");
   private final GuiRecipeBook recipeBookGui = new GuiRecipeBook();
   private boolean widthTooNarrow;
   private final InventoryPlayer playerInv;
   private GuiButtonImage recipeButton;

   public void func_192043_J_() {
      this.recipeBookGui.func_193948_e();
   }

   public GuiConsumedWorkbench(InventoryPlayer playerInv, World world, BlockPos pos) {
      super(new ContainerConsumedWorkbench(playerInv, world, pos));
      this.playerInv = playerInv;
   }

   private ContainerConsumedWorkbench getCW() {
      return (ContainerConsumedWorkbench)this.field_147002_h;
   }

   public void init() {
      this.widthTooNarrow = this.width < 379;
      super.init();
      this.recipeBookGui.func_194303_a(this.width, this.height, this.minecraft, this.widthTooNarrow, this.getCW().field_75162_e);
      this.leftPos = this.recipeBookGui.func_193011_a(this.widthTooNarrow, this.width, this.imageWidth);
      int btnX = this.leftPos + 5;
      int btnY = this.topPos + 34;
      this.recipeButton = new GuiButtonImage(10, btnX, btnY, 20, 18, 0, 0, 0, CRAFTING_TEX) {
         public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
               this.isHovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
               mc.getInstance().bind(GuiConsumedWorkbench.CRAFTING_TEX);
               int u = 0;
               int v = this.isHovered ? 187 : 168;
               this.blit(this.x, this.y, 0, v, this.width, this.height);
            }
         }
      };
      this.buttons.add(this.recipeButton);
   }

   public void func_73876_c() {
      super.func_73876_c();
      this.recipeBookGui.func_193957_d();
   }

   public void func_146281_b() {
      super.func_146281_b();
      this.recipeBookGui.func_191871_c();
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 10) {
         this.recipeBookGui.func_193014_a(this.widthTooNarrow, this.getCW().field_75162_e);
         this.recipeBookGui.func_191866_a();
         this.leftPos = this.recipeBookGui.func_193011_a(this.widthTooNarrow, this.width, this.imageWidth);
         this.recipeButton.func_191746_c(this.leftPos + 5, this.topPos + 34);
      } else {
         super.func_146284_a(button);
      }
   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (!this.recipeBookGui.func_191859_a(typedChar, keyCode)) {
         super.charTyped(typedChar, keyCode);
      }

   }

   public void func_184098_a(Slot slotIn, int slotId, int mouseButton, ClickType type) {
      super.func_184098_a(slotIn, slotId, mouseButton, type);
      this.recipeBookGui.func_191874_a(slotIn);
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      if (!this.recipeBookGui.func_191862_a(mouseX, mouseY, mouseButton)) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
      }

   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      if (this.recipeBookGui.func_191878_b() && this.widthTooNarrow) {
         this.recipeBookGui.func_191861_a(mouseX, mouseY, partialTicks);
         super.render(mouseX, mouseY, partialTicks);
      } else {
         super.render(mouseX, mouseY, partialTicks);
         this.recipeBookGui.func_191861_a(mouseX, mouseY, partialTicks);
      }

      this.func_191948_b(mouseX, mouseY);
      this.recipeBookGui.func_191876_c(this.leftPos, this.topPos, mouseX, mouseY);
   }

   protected void func_146979_b(int mouseX, int mouseY) {
      this.font.draw(I18n.get("container.crafting", new Object[0]), 28, 6, 4210752);
      this.font.draw(this.playerInv.getDisplayName().func_150260_c(), 8, this.imageHeight - 96 + 2, 4210752);
   }

   protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
      Minecraft.getInstance().getInstance().bind(CRAFTING_TEX);
      int i = this.leftPos;
      int j = this.topPos;
      this.blit(i, j, 0, 0, this.imageWidth, this.imageHeight);
   }

   public GuiRecipeBook func_194310_f() {
      return this.recipeBookGui;
   }
}

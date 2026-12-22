package com.example.scapeandrunparasites.client.gui;

import net.minecraft.client.Minecraft;

public class GuiButtonCycle extends Button {
   private final String labelKey;
   private final String[] optionKeys;
   private int index;

   public GuiButtonCycle(int buttonId, int x, int y, int width, int height, String labelKey, String[] optionKeys, int defaultIndex) {
      super(buttonId, x, y, width, height, "");
      this.labelKey = labelKey;
      this.optionKeys = optionKeys;
      this.index = this.clampIndex(defaultIndex);
      this.updateDisplayString();
   }

   private int clampIndex(int i) {
      if (this.optionKeys != null && this.optionKeys.length != 0) {
         if (i < 0) {
            return 0;
         } else {
            return i >= this.optionKeys.length ? this.optionKeys.length - 1 : i;
         }
      } else {
         return 0;
      }
   }

   public void cycle() {
      if (this.optionKeys != null && this.optionKeys.length != 0) {
         this.index = (this.index + 1) % this.optionKeys.length;
         this.updateDisplayString();
      }
   }

   public int getIndex() {
      return this.index;
   }

   public String getCurrentOptionKey() {
      return this.optionKeys != null && this.optionKeys.length != 0 ? this.optionKeys[this.index] : "";
   }

   public void updateDisplayString() {
      String label = I18n.get(this.labelKey, new Object[0]);
      String option = this.optionKeys != null && this.optionKeys.length > 0 ? I18n.get(this.optionKeys[this.index], new Object[0]) : "";
      this.getMessage() = label + ": " + option;
   }

   public void renderButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
      this.updateDisplayString();
      super.renderButton(mc, mouseX, mouseY, partialTicks);
   }

   private void drawScaledCenteredString(Minecraft mc, String text, int centerX, int centerY, int maxWidth, int color) {
      int textWidth = mc.font.width(text);
      if (textWidth <= maxWidth) {
         mc.font.func_175063_a(text, (float)centerX - (float)textWidth / 2.0F, (float)centerY, color);
      } else {
         float scale = (float)maxWidth / (float)textWidth;
         GL11.glPushMatrix();
         GL11.glTranslatef((float)centerX, (float)centerY, 0.0F);
         GL11.glScalef(scale, scale, 1.0F);
         mc.font.func_175063_a(text, (float)(-textWidth) / 2.0F, 0.0F, color);
         GL11.glPopMatrix();
      }
   }
}

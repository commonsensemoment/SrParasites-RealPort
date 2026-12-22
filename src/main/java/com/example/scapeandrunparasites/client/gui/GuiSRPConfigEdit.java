package com.example.scapeandrunparasites.client.gui;

import java.io.IOException;

public class GuiSRPConfigEdit extends Screen {
   private final GuiSRPConfigView parent;
   private final SRPConfigList.Entry entry;
   private GuiTextField field;
   private static final int BTN_CANCEL = 0;
   private static final int BTN_APPLY = 1;

   public GuiSRPConfigEdit(GuiSRPConfigView parent, SRPConfigList.Entry entry) {
      this.parent = parent;
      this.entry = entry;
   }

   public void init() {
      this.buttons.clear();
      int cx = this.width / 2;
      this.field = new GuiTextField(7001, this.font, cx - 140, 70, 280, 20);
      this.field.func_146203_f(256);
      this.field.setValue(this.entry.value == null ? "" : this.entry.value);
      this.field.func_146195_b(true);
      this.buttons.add(new Button(0, cx - 140, this.height - 28, 138, 20, I18n.get("gui.cancel", new Object[0])));
      this.buttons.add(new Button(1, cx + 2, this.height - 28, 138, 20, I18n.get("gui.srparasites.config.apply", new Object[0])));
   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 0) {
         this.minecraft.setScreen(this.parent);
      } else {
         if (button.field_146127_k == 1) {
            String newVal = this.field.getValue();
            this.parent.applyEditedValue(this.entry, newVal);
            this.minecraft.setScreen(this.parent);
         }

      }
   }

   protected void charTyped(char typedChar, int keyCode) throws IOException {
      if (this.field == null || !this.field.func_146201_a(typedChar, keyCode)) {
         super.charTyped(typedChar, keyCode);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.field != null) {
         this.field.func_146192_a(mouseX, mouseY, mouseButton);
      }

   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      this.drawCenteredString(this.font, I18n.get("gui.srparasites.config.edit.title", new Object[0]), this.width / 2, 20, 16777215);
      this.drawString(this.font, I18n.get("gui.srparasites.config.edit.key", new Object[]{this.entry.category, this.entry.key}), this.width / 2 - 140, 44, 11184810);
      if (this.field != null) {
         this.field.func_146194_f();
         this.field.func_146178_a();
      }

      this.drawString(this.font, I18n.get("gui.srparasites.config.edit.todo", new Object[0]), this.width / 2 - 140, 98, 8947848);
      super.render(mouseX, mouseY, partialTicks);
   }

   public boolean isPauseScreen() {
      return false;
   }
}

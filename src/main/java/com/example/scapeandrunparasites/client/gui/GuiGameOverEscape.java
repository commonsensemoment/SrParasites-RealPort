package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.client.EscapeClientState;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.network.msg.C2SRequestEscape;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class GuiGameOverEscape extends GuiGameOver {
   private static final int BTN_ESCAPE = 911;
   private Button escapeBtn;

   public GuiGameOverEscape() {
      super((ITextComponent)null);
   }

   public void init() {
      super.init();
      if (EscapeClientState.OFFER) {
         int min = Math.max(0, SRPConfigWorld.escapeMinDistance);
         int max = Math.max(min, SRPConfigWorld.escapeMaxDistance);
         String label = new net.minecraft.util.text.TranslationTextComponent("gui.srparasites.escape_button").getString() + min + "-" + max + " " + new net.minecraft.util.text.TranslationTextComponent("gui.srparasites.escape_button_blocks").getString();
         int x = this.width / 2 - 100;
         int bottom = 0;

         for(Button b : this.buttons) {
            bottom = Math.max(bottom, b.y + b.height);
         }

         int y = bottom + 6;
         this.escapeBtn = new Button(911, x, y, 200, 20, label);
         this.buttons.add(this.escapeBtn);
      }

   }

   protected void func_146284_a(Button button) throws IOException {
      if (button.field_146127_k == 911) {
         SRPNetwork.CHANNEL.sendToServer(new C2SRequestEscape());
         Minecraft.getInstance().player.func_71004_bE();
      } else {
         super.func_146284_a(button);
      }

   }

   @OnlyIn(Dist.CLIENT)
   public static class OpenHook {
      @SubscribeEvent
      public void onOpen(GuiOpenEvent e) {
         if (e.getGui() instanceof GuiGameOver && EscapeClientState.OFFER && !(e.getGui() instanceof GuiGameOverEscape)) {
            e.setGui(new GuiGameOverEscape());
         }

      }
   }
}

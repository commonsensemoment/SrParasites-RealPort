package com.example.scapeandrunparasites.client;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DerivedDistortionTextHandler {
   @SubscribeEvent
   public void onItemTooltip(ItemTooltipEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (GuiDistortionHelper.shouldDistortItemTooltips(mc)) {
         if (event.getToolTip() != null && !event.getToolTip().isEmpty()) {
            List<String> lines = event.getToolTip();

            for(int i = 0; i < lines.size(); ++i) {
               String s = (String)lines.get(i);
               if (s != null && !s.isEmpty()) {
                  lines.set(i, GuiDistortionHelper.jamText(s));
               }
            }

         }
      }
   }
}

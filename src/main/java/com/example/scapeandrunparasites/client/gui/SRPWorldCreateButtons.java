package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class SRPWorldCreateButtons {
   private static final int BTN_SRP_WORLD_SETTINGS = 50001;
   private static final boolean ENABLE_SRP_WORLD_SETTINGS_BUTTON = true;

   private SRPWorldCreateButtons() {
   }

   @SubscribeEvent
   public static void onInitGuiPost(GuiScreenEvent.InitGuiEvent.Post e) {
      if (SRPConfig.worldGIU) {
         if (e.getGui() instanceof GuiCreateWorld) {
            layoutSrpButton(e.getButtonList());
         }
      }
   }

   private static Button findMoreWorldOptionsButton(List<Button> buttons) {
      String moreOptions = I18n.get("selectWorld.moreWorldOptions", new Object[0]);

      for(Button b : buttons) {
         if (b != null && b.getMessage() != null && b.getMessage().startsWith(moreOptions)) {
            return b;
         }
      }

      return null;
   }

   @SubscribeEvent
   public static void onActionPerformedPost(GuiScreenEvent.ActionPerformedEvent.Post e) {
      if (SRPConfig.worldGIU) {
         if (e.getGui() instanceof GuiCreateWorld) {
            layoutSrpButton(e.getButtonList());
            if (e.getButton() != null) {
               if (isOnMainCreateWorldPage(e.getButtonList())) {
                  if (e.getButton().field_146127_k == 50001) {
                     GuiCreateWorld parent = (GuiCreateWorld)e.getGui();
                     Minecraft.getInstance().setScreen(new GuiSRPWorldSettings(parent));
                  }

               }
            }
         }
      }
   }

   private static void layoutSrpButton(List<Button> buttons) {
      Button srp = findButton(buttons, 50001);
      if (srp == null) {
         srp = new Button(50001, 0, 0, 150, 20, I18n.get("gui.srparasites.worldsettings.open", new Object[0]));
         buttons.add(srp);
      }

      srp.getMessage() = I18n.get("gui.srparasites.worldsettings.open", new Object[0]);
      Button more = findMoreWorldOptionsButton(buttons);
      if (more != null) {
         srp.x = more.x;
         srp.y = more.y - 24;
         srp.width = more.width;
         srp.height = more.height;
         srp.visible = true;
         srp.active = true;
      } else {
         srp.visible = false;
         srp.active = false;
      }

   }

   private static Button findButton(List<Button> buttons, int id) {
      for(Button b : buttons) {
         if (b != null && b.field_146127_k == id) {
            return b;
         }
      }

      return null;
   }

   private static boolean isOnMainCreateWorldPage(List<Button> buttons) {
      String moreOptions = I18n.get("selectWorld.moreWorldOptions", new Object[0]);

      for(Button b : buttons) {
         if (b != null && b.getMessage() != null && b.getMessage().startsWith(moreOptions)) {
            return true;
         }
      }

      return false;
   }

   @SubscribeEvent
   public static void onActionPerformedPre(GuiScreenEvent.ActionPerformedEvent.Pre e) {
      if (e.getGui() instanceof GuiCreateWorld) {
         if (e.getButton() != null) {
            List<Button> buttons = e.getButtonList();
            Button srp = findButton(buttons, 50001);
            if (srp != null) {
               String moreOptions = I18n.get("selectWorld.moreWorldOptions", new Object[0]);
               String done = I18n.get("gui.done", new Object[0]);
               String clicked = e.getButton().getMessage() == null ? "" : e.getButton().getMessage();
               if (clicked.startsWith(moreOptions)) {
                  srp.visible = false;
                  srp.active = false;
               }
            }
         }
      }
   }
}

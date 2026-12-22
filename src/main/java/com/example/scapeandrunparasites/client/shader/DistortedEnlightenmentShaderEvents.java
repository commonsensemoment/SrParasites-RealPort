package com.example.scapeandrunparasites.client.shader;

import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class DistortedEnlightenmentShaderEvents {
   private static boolean wasActive = false;

   private DistortedEnlightenmentShaderEvents() {
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc != null && mc.level != null && mc.player != null) {
            boolean active = mc.player.hasEffect(SRPPotions.DISTORTED_ENLIGHTENMENT_E);
            if (active) {
               BreatheShaderManager.get().enableFor(8);
               wasActive = true;
            } else if (wasActive) {
               BreatheShaderManager.get().disable();
               wasActive = false;
            }

         } else {
            if (wasActive) {
               BreatheShaderManager.get().disable();
               wasActive = false;
            }

         }
      }
   }
}

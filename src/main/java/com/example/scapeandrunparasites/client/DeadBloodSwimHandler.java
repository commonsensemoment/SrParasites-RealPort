package com.example.scapeandrunparasites.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class DeadBloodSwimHandler {
   private static boolean isHeadInDeadBlood(PlayerEntity p) {
      return DeadBloodFogHandler.isEyeInDeadBlood(p, (double)Minecraft.getInstance().func_184121_ak());
   }

   @SubscribeEvent
   public void onPlayerTick(TickEvent.PlayerTickEvent e) {
      if (e.phase == Phase.END) {
         if (e.player != null) {
            PlayerEntity p = e.player;
            if (p.level.isClientSide && isHeadInDeadBlood(p)) {
               KeyBinding jump = Minecraft.getInstance().options.keyJump;
               if (jump.func_151470_d()) {
                  p.yd = Math.min(p.yd + 0.045, 0.12);
               }
            }

         }
      }
   }
}

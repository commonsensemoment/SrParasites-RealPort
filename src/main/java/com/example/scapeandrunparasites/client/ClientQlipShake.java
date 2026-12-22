package com.example.scapeandrunparasites.client;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientQlipShake {
   public static final ClientQlipShake INSTANCE = new ClientQlipShake();
   private static final int RAMP_UP_TICKS = 10;
   private static final int HOLD_TICKS = 10;
   private static final int FADE_TICKS = 20;
   private static final int TOTAL_TICKS = 40;
   private int ticksLeft = 0;
   private final Random rng = new Random();
   private int delayLeft = 0;
   private int elapsed = 40;
   private boolean darkScreen;
   private boolean shakeScreen;
   private float shakeScreenValue;
   private int durationShake;

   private ClientQlipShake() {
   }

   public void triggerDelayed(int durationTicks, int delayTicks, boolean dark, boolean shake, float value) {
      this.shakeScreen = shake;
      this.darkScreen = dark;
      this.durationShake = durationTicks;
      this.shakeScreenValue = value;
      this.delayLeft = Math.max(this.delayLeft, Math.max(0, delayTicks));
      if (this.elapsed == 40) {
         this.elapsed = 0;
      }

      if (this.elapsed >= 10) {
         this.elapsed = 10;
      }

   }

   @SubscribeEvent
   public void onClientTick(TickEvent.ClientTickEvent e) {
      if (e.phase == Phase.END) {
         if (Minecraft.getInstance().player != null) {
            if (this.delayLeft > 0) {
               --this.delayLeft;
            } else if (this.elapsed < 40) {
               ++this.elapsed;
            }

         }
      }
   }

   private float intensity() {
      --this.durationShake;
      if (this.delayLeft <= 0 && this.elapsed > 0 && this.elapsed <= 40) {
         if (this.elapsed <= 10) {
            return (float)this.elapsed / 10.0F;
         } else {
            int afterRamp = this.elapsed - 10;
            if (afterRamp <= 10) {
               return 1.0F;
            } else if (this.durationShake > 0) {
               this.elapsed = 30;
               return 1.0F;
            } else {
               int afterHold = afterRamp - 10;
               return Math.max(0.0F, 1.0F - (float)afterHold / 20.0F);
            }
         }
      } else {
         return 0.0F;
      }
   }

   @SubscribeEvent
   public void onCameraSetup(EntityViewRenderEvent.CameraSetup e) {
      float k = this.intensity();
      if (!(k <= 0.0F) && this.shakeScreen) {
         float strengthDeg = this.shakeScreenValue * k;
         e.setYaw(e.getYaw() + (this.rng.nextFloat() - 0.5F) * 2.0F * strengthDeg);
         e.setPitch(e.getPitch() + (this.rng.nextFloat() - 0.5F) * 2.0F * strengthDeg);
         e.setRoll(e.getRoll() + (this.rng.nextFloat() - 0.5F) * 2.0F * strengthDeg * 0.7F);
      }
   }

   @SubscribeEvent
   public void onOverlayPost(RenderGameOverlayEvent.Post e) {
      if (this.darkScreen) {
         if (e.getType() == ElementType.ALL) {
            float k = this.intensity();
            if (!(k <= 0.0F)) {
               int w = e.getResolution().getGuiScaledWidth();
               int h = e.getResolution().getGuiScaledHeight();
               float maxAlpha = 0.6F;
               int a = (int)(maxAlpha * k * 255.0F) << 24;
               AbstractGui.fill(0, 0, w, h, 0 | a);
            }
         }
      }
   }
}

package com.example.scapeandrunparasites.client.weather;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class SRPBlizzardDirectionClient {
   private static final ResourceLocation SWITCH_SOUND = new ResourceLocation("srparasites", "blizzard_reverse");
   private static boolean reverseRequested = false;
   private static int committedDirection = 1;
   private static float motion = 1.0F;
   private static float previousMotion = 1.0F;
   private static boolean braking = false;
   private static int holdTicks = 0;
   private static double motionPhase = (double)0.0F;
   private static double previousMotionPhase = (double)0.0F;
   private static float blackBlend = 0.0F;
   private static float previousBlackBlend = 0.0F;
   private static boolean fadingBackToWhite = false;

   private SRPBlizzardDirectionClient() {
   }

   public static void setReverseRequested(boolean reverse) {
      if (reverseRequested != reverse) {
         reverseRequested = reverse;
         playSwitchSound();
         int desiredDirection = reverse ? -1 : 1;
         if (desiredDirection != committedDirection) {
            braking = true;
            holdTicks = 0;
            if (reverse) {
               fadingBackToWhite = false;
            }
         } else if (braking) {
            braking = false;
            holdTicks = 0;
         }

      }
   }

   public static float getMotion(float partialTicks) {
      return previousMotion + (motion - previousMotion) * partialTicks;
   }

   public static double getMotionPhase(float partialTicks) {
      return previousMotionPhase + (motionPhase - previousMotionPhase) * (double)partialTicks;
   }

   public static float getBlackBlend(float partialTicks) {
      return previousBlackBlend + (blackBlend - previousBlackBlend) * partialTicks;
   }

   public static boolean isReversed() {
      return committedDirection < 0;
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            previousMotion = motion;
            previousMotionPhase = motionPhase;
            previousBlackBlend = blackBlend;
            int desiredDirection = reverseRequested ? -1 : 1;
            if (desiredDirection != committedDirection) {
               braking = true;
            }

            if (braking) {
               float magnitude = Math.abs(motion);
               magnitude = Math.max(0.0F, magnitude - 0.065F);
               motion = magnitude * (float)committedDirection;
               if (reverseRequested && committedDirection > 0) {
                  blackBlend = Math.min(1.0F, blackBlend + 0.075F);
               }

               if (magnitude <= 0.001F) {
                  motion = 0.0F;
                  if (!reverseRequested && committedDirection < 0) {
                     fadingBackToWhite = true;
                  }

                  if (fadingBackToWhite) {
                     blackBlend = Math.max(0.0F, blackBlend - 0.125F);
                  }

                  boolean colorReady = reverseRequested ? blackBlend >= 0.999F : blackBlend <= 0.001F;
                  if (desiredDirection == committedDirection) {
                     braking = false;
                     holdTicks = 0;
                  } else if (!colorReady) {
                     holdTicks = 0;
                  } else if (holdTicks < 8) {
                     ++holdTicks;
                  } else {
                     committedDirection = desiredDirection;
                     braking = false;
                     holdTicks = 0;
                     fadingBackToWhite = false;
                  }
               }
            } else {
               float target = (float)committedDirection;
               if (motion < target) {
                  motion = Math.min(target, motion + 0.045F);
               } else if (motion > target) {
                  motion = Math.max(target, motion - 0.045F);
               }

               if (committedDirection < 0) {
                  blackBlend = Math.min(1.0F, blackBlend + 0.08F);
               } else {
                  blackBlend = Math.max(0.0F, blackBlend - 0.08F);
               }
            }

            motionPhase += (double)motion;
         } else {
            reset();
         }
      }
   }

   private static void playSwitchSound() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         SoundEvent sound = (SoundEvent)SoundEvent.field_187505_a.func_82594_a(SWITCH_SOUND);
         if (sound != null) {
            mc.getSoundManager().func_147682_a(new SoundBlizzardReverse(sound, mc.player));
         }
      }
   }

   public static void reset() {
      reverseRequested = false;
      committedDirection = 1;
      motion = 1.0F;
      previousMotion = 1.0F;
      braking = false;
      holdTicks = 0;
      motionPhase = (double)0.0F;
      previousMotionPhase = (double)0.0F;
      blackBlend = 0.0F;
      previousBlackBlend = 0.0F;
      fadingBackToWhite = false;
   }
}

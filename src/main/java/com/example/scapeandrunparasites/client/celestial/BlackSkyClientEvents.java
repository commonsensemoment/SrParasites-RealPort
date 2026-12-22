package com.example.scapeandrunparasites.client.celestial;

import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class BlackSkyClientEvents {
   private static boolean mutedMusic = false;
   private static float oldMusicVolume = 1.0F;
   private static DarkDaysRumbleSound rumbleSound = null;

   private BlackSkyClientEvents() {
   }

   @SubscribeEvent
   public static void onFogColors(EntityViewRenderEvent.FogColors e) {
      if (SRPConfigWorld.enableCelestialObjects) {
         if (BlackSkyClient.isDarkDaysActive()) {
            if (!CelestialSkyRenderer.isSRPDarkDaysShaderPackActive()) {
               e.setRed(0.0F);
               e.setGreen(0.0F);
               e.setBlue(0.0F);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onFogDensity(EntityViewRenderEvent.FogDensity e) {
      if (SRPConfigWorld.enableCelestialObjects) {
         if (BlackSkyClient.isDarkDaysActive()) {
            if (!CelestialSkyRenderer.isSRPDarkDaysShaderPackActive()) {
               e.setDensity(0.003F);
               e.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent e) {
      if (e.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc != null && mc.options != null) {
            boolean active = mc.level != null && mc.player != null && BlackSkyClient.isDarkDaysActive();
            if (active) {
               if (!mutedMusic) {
                  oldMusicVolume = mc.options.func_186711_a(SoundCategory.MUSIC);
                  mutedMusic = true;
               }

               mc.options.func_186712_a(SoundCategory.MUSIC, 0.0F);
               if (rumbleSound == null || !mc.getSoundManager().func_147692_c(rumbleSound)) {
                  rumbleSound = new DarkDaysRumbleSound();
                  mc.getSoundManager().func_147682_a(rumbleSound);
               }

            } else {
               rumbleSound = null;
               if (mutedMusic) {
                  mc.options.func_186712_a(SoundCategory.MUSIC, oldMusicVolume);
                  mutedMusic = false;
               }

            }
         }
      }
   }
}

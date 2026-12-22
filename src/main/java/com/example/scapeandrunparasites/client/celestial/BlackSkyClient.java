package com.example.scapeandrunparasites.client.celestial;

import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.client.Minecraft;

public final class BlackSkyClient {
   private BlackSkyClient() {
   }

   public static boolean isDarkDaysActive() {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null && mc.level != null) {
         if (!mc.level.dimensionType().natural()) {
            return false;
         } else {
            int dim = SRPSaveData.getDimId(mc.level);
            return CelestialPhaseClient.getActiveIds(dim).contains("dark_days") || CelestialPhaseClient.getForcedIds(dim).contains("dark_days");
         }
      } else {
         return false;
      }
   }

   public static boolean isBlackSkyActive() {
      return isDarkDaysActive();
   }
}

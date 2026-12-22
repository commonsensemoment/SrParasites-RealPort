package com.example.scapeandrunparasites.client.weather;

import com.example.scapeandrunparasites.client.world.SRPClientStarWorldState;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

public final class SRPBlizzardClient {
   private SRPBlizzardClient() {
   }

   public static boolean isColdWorld() {
      Minecraft mc = Minecraft.getInstance();
      return mc.level != null && mc.level.field_73011_w != null && SRPSaveData.getDimId(mc.level) == 0 ? SRPClientStarWorldState.isCold() : false;
   }

   public static float getIntensity(float partialTicks) {
      Minecraft mc = Minecraft.getInstance();
      return !isColdWorld() ? 0.0F : MathHelper.clamp(mc.level.func_72819_i(partialTicks), 0.0F, 1.0F);
   }
}

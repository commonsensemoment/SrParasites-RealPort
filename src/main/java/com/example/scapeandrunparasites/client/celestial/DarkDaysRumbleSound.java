package com.example.scapeandrunparasites.client.celestial;

import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.util.SoundCategory;

public class DarkDaysRumbleSound extends MovingSound {
   public DarkDaysRumbleSound() {
      super(SRPSounds.DARK_DAYS_RUMBLE.get(), SoundCategory.AMBIENT);
      this.field_147659_g = true;
      this.field_147665_h = 0;
      this.field_147662_b = 0.75F;
      this.field_147663_c = 1.0F;
      this.field_147666_i = AttenuationType.NONE;
   }

   public void tick() {
      Minecraft mc = Minecraft.getInstance();
      EntityPlayerSP player = mc.player;
      if (player != null && BlackSkyClient.isDarkDaysActive()) {
         this.field_147660_d = (float)player.getX();
         this.field_147661_e = (float)player.getY();
         this.field_147658_f = (float)player.getZ();
      } else {
         this.field_147668_j = true;
      }
   }
}

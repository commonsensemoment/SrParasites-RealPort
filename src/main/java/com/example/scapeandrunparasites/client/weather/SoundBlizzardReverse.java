package com.example.scapeandrunparasites.client.weather;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

public class SoundBlizzardReverse extends MovingSound {
   private final PlayerEntity player;

   public SoundBlizzardReverse(SoundEvent sound, PlayerEntity player) {
      super(sound, SoundCategory.WEATHER);
      this.player = player;
      this.field_147659_g = false;
      this.field_147665_h = 0;
      this.field_147662_b = 1.0F;
      this.field_147663_c = 1.0F;
      this.field_147666_i = AttenuationType.NONE;
      this.updatePosition();
   }

   public void tick() {
      if (this.player != null && !this.player.removed && this.player.level != null) {
         this.updatePosition();
      } else {
         this.field_147668_j = true;
      }
   }

   private void updatePosition() {
      this.field_147660_d = (float)this.player.getX();
      this.field_147661_e = (float)(this.player.getY() + (double)this.player.getStandingEyeHeight());
      this.field_147658_f = (float)this.player.getZ();
   }
}

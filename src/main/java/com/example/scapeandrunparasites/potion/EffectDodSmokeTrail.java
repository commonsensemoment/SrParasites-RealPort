package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;

public class EffectDodSmokeTrail extends SRPEffectBase {
   public EffectDodSmokeTrail() {
      super("dod_smoke_trail", false, 4210752, 0, 0);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (entity.level instanceof ServerWorld) {
         int remaining = entity.getEffect(SRPPotions.DOD_SMOKE_TRAIL_E).getDuration();
         if (entity.onGround && remaining <= 10) {
            entity.removeEffect(SRPPotions.DOD_SMOKE_TRAIL_E);
         } else {
            ServerWorld ws = (ServerWorld)entity.level;
            double x = entity.getX();
            double y = entity.getY() + (double)entity.getStandingEyeHeight();
            double z = entity.getZ();
            ws.func_180505_a(ParticleTypes.SMOKE_NORMAL, false, x, y, z, 6, 0.15, 0.15, 0.15, 0.02, new int[0]);
         }
      }
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}

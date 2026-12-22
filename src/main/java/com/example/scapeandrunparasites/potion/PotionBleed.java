package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.world.server.ServerWorld;

public class PotionBleed extends SRPEffectBase {
   public PotionBleed(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         ServerWorld ws = (ServerWorld)entity.level;
         ws.func_180505_a(ParticleTypes.DAMAGE_INDICATOR, false, entity.getX(), entity.getY(), entity.getZ(), 1, 0.15, 0.3, 0.15, (double)0.0F, new int[0]);
         float damage = entity.getMaxHealth() * SRPConfigSystems.bleedingDamage;
         if (entity.getX() != entity.xo || entity.getZ() != entity.zo) {
            damage *= (float)(amplifier + 1);
         }

         damage = Math.min(damage, SRPConfigSystems.bleedingDamageCap);
         entity.hurt(DamageSource.MAGIC, damage);
      }
   }
}

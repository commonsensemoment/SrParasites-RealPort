package com.example.scapeandrunparasites.item.hijacked;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;

public final class HijackedHitEffects {
   public static final int BLEED_TICKS = 100;
   public static final int BLEED_AMP = 0;
   public static final int RAGE_TICKS = 60;
   public static final int RAGE_AMP = 0;
   public static final float PARASITE_BONUS_DAMAGE = 3.0F;

   private HijackedHitEffects() {
   }

   public static void apply(LivingEntity attacker, LivingEntity target) {
      if (target != null && !target.removed) {
         target.addEffect(new EffectInstance(SRPPotions.BLEED_E.get(), 100, 0, false, true));
         if (target instanceof EntityParasiteBase) {
            DamageSource src = attacker instanceof PlayerEntity ? DamageSource.playerAttack((PlayerEntity)attacker) : DamageSource.mobAttack(attacker);
            target.hurt(src, 3.0F);
         }

         float max = target.getMaxHealth();
         if (max > 0.0F && target.getHealth() <= max * 0.1F) {
            target.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 60, 0, false, true));
         }

      }
   }
}

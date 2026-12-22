package com.example.scapeandrunparasites.world.celestial.effects;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.world.celestial.ICelestialEventEffect;
import javax.annotation.Nullable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.EntityPredicates;
import net.minecraft.world.World;

public class EffectTwentySeven implements ICelestialEventEffect {
   private static final int DURATION = 12000;

   public void onNightStart(World world, int dim, int phase, long nightIndex) {
      for(EntityParasiteBase parasite : world.func_175644_a(EntityParasiteBase.class, EntityPredicates.field_94557_a)) {
         parasite.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 12000, 1, false, false));
      }

   }

   public void onParasiteSpawn(EntityParasiteBase parasite, @Nullable LivingEntity spawner) {
      parasite.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 12000, 1, false, false));
   }
}

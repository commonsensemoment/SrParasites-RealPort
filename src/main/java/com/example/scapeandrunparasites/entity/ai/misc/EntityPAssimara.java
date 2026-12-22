package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

public abstract class EntityPAssimara extends EntityPInfected {
   public EntityPAssimara(EntityType<? extends EntityPAssimara> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = SRPAttributes.XP_INFECTED;
      this.damageCap = SRPConfig.assimaraCap;
      this.canD = SRPConfig.assimaradespawn;
      this.MiniDamage = SRPConfig.assimaraMinDamage;
      this.oneMindDeathValue = SRPConfig.assimaraOneMindDeathV;
      this.foodSteal = 0.5F;
      this.valueEvDeath = SRPConfig.assimaraLoosingEPValue;
      this.thisMelting = false;
      this.setScentHPMultiplier(2.5F);
   }

   public void setHost(String mobname) {
   }
}

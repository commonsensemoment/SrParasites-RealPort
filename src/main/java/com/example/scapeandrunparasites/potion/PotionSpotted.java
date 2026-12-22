package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;

public class PotionSpotted extends SRPEffectBase {
   public PotionSpotted(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         this.effectSpotted(entity, amplifier);
      }
   }

   private void effectSpotted(LivingEntity entity, int amplifier) {
      if (entity.tickCount % 200 == 0) {
         if (entity instanceof PlayerEntity) {
            PlayerEntity pa = (PlayerEntity)entity;
            if (pa.isSpectator() || pa.isCreative()) {
               return;
            }
         }

         if (entity instanceof EntityParasiteBase || SRPWorldData.get(entity.level).nearestInfectionValue(entity.blockPosition(), true) < SRPConfigWorld.originSpotted) {
            entity.removeEffect(SRPPotions.SPOT_E);
            return;
         }

         int test = 32;
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entity.blockPosition())).inflate((double)test, (double)16.0F, (double)test);
         List<EntityParasiteBase> moblist = entity.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
         EntityParasiteBase pin = moblist.isEmpty() ? null : (EntityParasiteBase)moblist.get(0);
         if (pin == null) {
            return;
         }

         List<Entity> serverList = entity.level.field_72996_f;
         int parasiteCount = 0;

         for(Entity value : serverList) {
            if (value instanceof EntityParasiteBase) {
               ++parasiteCount;
            }
         }

         if (parasiteCount >= SRPConfig.worldMobCap) {
            return;
         }

         String[] mobs = new String[]{""};
         int min = 2;
         int max = 4;
         if (entity instanceof EntityPInfected) {
            mobs = new String[]{"srparasites:sim_bigspider", "srparasites:sim_human", "srparasites:sim_cow", "srparasites:sim_sheep", "srparasites:sim_wolf", "srparasites:sim_pig", "srparasites:sim_villager", "srparasites:sim_horse", "srparasites:sim_bear", "srparasites:sim_enderman"};
            min = 2;
            max = 4;
         } else if (entity instanceof EntityPPrimitive) {
            mobs = new String[]{"srparasites:sim_bigspider", "srparasites:sim_human", "srparasites:sim_cow", "srparasites:sim_sheep", "srparasites:sim_wolf", "srparasites:sim_pig", "srparasites:sim_villager", "srparasites:sim_horse", "srparasites:sim_bear", "srparasites:sim_enderman", "srparasites:pri_longarms", "srparasites:pri_manducater", "srparasites:pri_reeker", "srparasites:pri_yelloweye", "srparasites:pri_summoner", "srparasites:pri_bolster", "srparasites:pri_arachnida", "srparasites:pri_vermin", "srparasites:pri_viscera"};
            min = 2;
            max = 3;
         } else if (entity instanceof EntityPAdapted) {
            mobs = new String[]{"srparasites:pri_longarms", "srparasites:pri_manducater", "srparasites:pri_reeker", "srparasites:pri_yelloweye", "srparasites:pri_summoner", "srparasites:pri_bolster", "srparasites:pri_arachnida", "srparasites:pri_vermin", "srparasites:pri_viscera", "srparasites:ada_longarms", "srparasites:ada_manducater", "srparasites:ada_reeker", "srparasites:ada_yelloweye", "srparasites:ada_summoner", "srparasites:ada_bolster", "srparasites:ada_arachnida", "srparasites:ada_vermin", "srparasites:ada_viscera"};
            min = 1;
            max = 3;
         } else if (entity instanceof EntityPPure) {
            mobs = new String[]{"srparasites:ada_longarms", "srparasites:ada_manducater", "srparasites:ada_reeker", "srparasites:ada_yelloweye", "srparasites:ada_summoner", "srparasites:ada_bolster", "srparasites:ada_arachnida", "srparasites:ada_vermin", "srparasites:ada_viscera", "srparasites:overseer", "srparasites:vigilante", "srparasites:warden", "srparasites:bomber_light", "srparasites:marauder", "srparasites:monarch", "srparasites:grunt"};
            min = 1;
            max = 2;
         }

         if (mobs[0].equals("")) {
            return;
         }

         ParasiteEventEntity.spawnUnitFromRof(entity.level, entity, this.getRandomPosInCircle(entity.level.random, entity.blockPosition(), (double)5.0F), mobs, min, max);
      }

   }
}

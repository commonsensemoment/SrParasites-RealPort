package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;

public class PotionPrey extends SRPEffectBase {
   public PotionPrey(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         if (entity instanceof PlayerEntity) {
            PlayerEntity pa = (PlayerEntity)entity;
            if (pa.isSpectator() || pa.isCreative()) {
               return;
            }
         }

         if (entity.tickCount % 80 == 0) {
            List<Entity> serverList = entity.level.field_72996_f;
            int count = 0;

            for(Entity listedEntity : serverList) {
               if (listedEntity instanceof EntityParasiticScent) {
                  ++count;
               }
            }

            if (count > SRPConfigSystems.scentCap) {
               return;
            }

            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entity.getX(), entity.getY(), entity.getZ(), entity.getX() + (double)1.0F, entity.getY() + (double)1.0F, entity.getZ() + (double)1.0F)).inflate((double)64.0F);

            for(EntityParasiticScent mob : entity.level.getEntitiesOfClass(EntityParasiticScent.class, axisalignedbb)) {
               if (mob.getTargetToKill() == entity && mob.getCanFollow()) {
                  return;
               }
            }

            byte phase = SRPSaveData.get(entity.level).getEvolutionPhase(SRPSaveData.getDimId(entity.level));
            EntityParasiticScent nut = new EntityParasiticScent(entity.level, 1, entity);
            nut.copyPosition(entity);
            nut.setScentLife(SRPConfigSystems.scentLifeObserver * 20);
            nut.increaseDanger(ParasiteEventEntity.getScentBonus(phase), true);
            nut.setScentReaction(ParasiteEventEntity.getScentReactionBonus(phase), false);
            nut.setCanFollow(true);
            entity.level.addFreshEntity(nut);
         }

      }
   }
}

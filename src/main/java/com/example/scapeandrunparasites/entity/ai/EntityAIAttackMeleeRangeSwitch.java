package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAIAttackMeleeRangeSwitch extends Goal {
    private EntityParasiteBase parent;
    private float distance;
   private boolean generation;

   public EntityAIAttackMeleeRangeSwitch(EntityParasiteBase in, float meleeDistance) {
      this.parent = in;
      this.distance = meleeDistance * meleeDistance;
      this.generation = false;
   }

   public EntityAIAttackMeleeRangeSwitch(EntityParasiteBase in, float meleeDistance, boolean checkGen) {
      this.parent = in;
      this.distance = meleeDistance * meleeDistance;
      this.generation = checkGen;
   }

   public boolean canUse() {
      if (this.parent.srpTicks >= 10) {
         return false;
      } else if (!this.generation) {
         if (this.parent.getTarget() != null) {
            return true;
         } else {
            this.parent.setWorkTask(true);
            return false;
         }
      } else {
         return this.parent.getTarget() != null && this.parent.getGeneMod(5);
      }
   }

   public void tick() {
      if (this.parent.getTarget() != null) {
         LivingEntity entitylivingbase = this.parent.getTarget();
         if (entitylivingbase.distanceToSqr(this.parent) < (double)this.distance && this.parent.canSee(entitylivingbase)) {
            this.parent.setWorkTask(true);
         } else {
            this.parent.setWorkTask(false);
         }
      }

   }
}


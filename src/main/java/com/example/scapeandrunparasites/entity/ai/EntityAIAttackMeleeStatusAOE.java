package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;

public class EntityAIAttackMeleeStatusAOE extends EntityAIAttackMeleeStatus {
    private double attack;
    private boolean ignoreM;

   public EntityAIAttackMeleeStatusAOE(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD, double attackD) {
      super(creature, speedIn, useLongMemory, runningD);
      this.attack = attackD * attackD;
      this.ignoreM = false;
   }

   public EntityAIAttackMeleeStatusAOE(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD, double attackD, boolean IM) {
      super(creature, speedIn, useLongMemory, runningD);
      this.attack = attackD * attackD;
      this.ignoreM = IM;
   }

   protected void checkAndPerformAttack(LivingEntity target, double distance) {
      if (!this.isTargetParasite(target)) {
         if (distance <= this.attack && this.attacker.canSee(target)) {
            if (!this.ignoreM) {
               this.attacker.getNavigation().moveTo(target, (double)0.0F);
            }

            if (this.attackTick <= 0) {
               this.attackTick = this.attacker.getAttackSpeed();
               EntityCutomAttack thisA = (EntityCutomAttack)this.attacker;
               thisA.attackEntityAsMobAOE(target);
            }
         }

      }
   }
}


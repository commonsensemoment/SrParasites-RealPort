package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import java.util.EnumSet;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

public class EntityAIAttackRangedStatus extends Goal {
    private final EntityParasiteBase entityHost;
    private final IRangedAttackMob rangedAttackEntityHost;
    private LivingEntity attackTarget;
   private int rangedAttackTime = -1;
    private final double entityMoveSpeed;
    private int seeTime;
    private final int maxRangedAttackTime;
    private final float attackRadius;
    private final float maxAttackDistance;
   private boolean pullAway;

   public EntityAIAttackRangedStatus(IRangedAttackMob attacker, double movespeed, int maxAttackTime, float maxAttackDistanceIn, boolean away) {
      if (!(attacker instanceof LivingEntity)) {
         throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
      } else {
         this.rangedAttackEntityHost = attacker;
         this.entityHost = (EntityParasiteBase)attacker;
         this.entityMoveSpeed = movespeed;
         this.maxRangedAttackTime = maxAttackTime;
         this.attackRadius = maxAttackDistanceIn;
         this.maxAttackDistance = maxAttackDistanceIn * maxAttackDistanceIn;
         this.pullAway = away;
         this.setFlags(3);
      }
   }

    public EntityAIAttackRangedStatus(IRangedAttackMob attacker, double movespeed, int IntervalMin, int maxAttackTime, float maxAttackDistanceIn) {
        this.rangedAttackTime = -1;
        if (!(attacker instanceof LivingEntity)) {
            throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
        } else {
            this.rangedAttackEntityHost = attacker;
            this.entityHost = (EntityParasiteBase) attacker;
            this.entityMoveSpeed = movespeed;
            this.attackIntervalMin = IntervalMin;
            this.maxRangedAttackTime = maxAttackTime;
            this.attackRadius = maxAttackDistanceIn;
            this.maxAttackDistance = maxAttackDistanceIn * maxAttackDistanceIn;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }
    }

   public boolean canUse() {
      if (!this.entityHost.onGround) {
         return false;
      } else {
         LivingEntity entitylivingbase = this.entityHost.getTarget();
         if (entitylivingbase != null && !this.entityHost.shouldWorkTask()) {
            this.attackTarget = entitylivingbase;
            return true;
         } else {
            return false;
         }
      }
   }

    @Override
    public boolean canContinueToUse() {
        return (this.canUse() || !this.entityHost.getNavigation().isDone()) && !this.entityHost.shouldWorkTask();
    }

   public void stop() {
   }

   public void tick() {
      if (this.entityHost.srpTicks == 10) {
         if (this.entityHost.getGeneMod(3)) {
            this.entityHost.setParasiteStatus(2);
         } else {
            this.entityHost.setParasiteStatus(1);
         }
      }

      if (this.attackTarget == null) {
         this.stop();
      } else if (!this.attackTarget.isAlive()) {
         this.stop();
      } else {
         double d0 = this.entityHost.distanceToSqr(this.attackTarget.getX(), this.attackTarget.getBoundingBox().minY, this.attackTarget.getZ());
         boolean flag = this.entityHost.getSensing().canSee(this.attackTarget);
         boolean flag2 = d0 <= (double)this.maxAttackDistance;
         if (flag) {
            ++this.seeTime;
         } else {
            this.seeTime = 0;
         }

         if (this.entityHost.srpTicks == 10) {
            double follo = this.entityHost.getAttribute(Attributes.FOLLOW_RANGE).getValue();
            if (d0 > follo * follo) {
               this.entityHost.setTarget((LivingEntity)null);
               return;
            }
         }

         if (flag2 && this.seeTime >= 10) {
            this.entityHost.getNavigation().stop();
         } else {
            this.entityHost.getNavigation().moveTo(this.attackTarget, this.entityMoveSpeed);
         }

         if (d0 <= (double)25.0F && this.pullAway) {
            double deltaX = this.attackTarget.getX() - this.entityHost.getX();
            double deltaY = this.attackTarget.getY() - this.entityHost.getY();
            double deltaZ = this.attackTarget.getZ() - this.entityHost.getZ();
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
            if (distance == (double)0.0F) {
               return;
            }

            deltaX /= distance;
            deltaY /= distance;
            deltaZ /= distance;
            double strength = 0.08;
            EntityParasiteBase var10000 = this.entityHost;
            var10000.xd -= deltaX * strength;
            var10000 = this.entityHost;
            var10000.yd -= deltaY * strength;
            var10000 = this.entityHost;
            var10000.zd -= deltaZ * strength;
         }

         this.entityHost.getLookControl().setLookAt(this.attackTarget, 30.0F, 30.0F);
         if (this.entityHost.hasEffect(SRPPotions.RAGE_E.get())) {
            --this.rangedAttackTime;
         }

         if (--this.rangedAttackTime <= 0) {
            if (!flag) {
               return;
            }

            if (flag && flag2) {
               float f = MathHelper.sqrt(d0) / this.attackRadius;
               float lvt_5_1_ = MathHelper.clamp(f, 0.1F, 1.0F);
               this.rangedAttackEntityHost.performRangedAttack(this.attackTarget, lvt_5_1_);
               this.entityHost.resetIdleTime();
               this.rangedAttackTime = this.maxRangedAttackTime;
            }
         } else if (this.rangedAttackTime < 0) {
         }
      }

   }
}


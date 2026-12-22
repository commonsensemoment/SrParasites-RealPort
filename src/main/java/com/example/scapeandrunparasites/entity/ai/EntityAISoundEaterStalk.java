package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public class EntityAISoundEaterStalk extends Goal {
   private final EntityInfHuman mob;
   private final double hearingRangeSq;
   private int ticksSinceNoise = 0;
   private static final int QUIET_THRESHOLD_TICKS = 100;

   public EntityAISoundEaterStalk(EntityInfHuman mob, double hearingRange) {
      this.mob = mob;
      this.hearingRangeSq = hearingRange * hearingRange;
      this.setFlags(0);
   }

   public boolean canUse() {
      return this.mob.getSkin() == 111;
   }

   public boolean canContinueToUse() {
      return this.mob.getSkin() == 111 && !this.mob.removed;
   }

   public void start() {
      this.ticksSinceNoise = 0;
   }

   public void stop() {
      this.ticksSinceNoise = 0;
   }

   public void tick() {
      if (!this.mob.level.isClientSide) {
         this.mob.tickSoundMemory();
         PlayerEntity nearest = this.mob.level.getNearestPlayer(this.mob, Math.sqrt(this.hearingRangeSq));
         if (nearest != null && (nearest.isSpectator() || nearest.abilities.instabuild)) {
            nearest = null;
         }

         boolean noisy = false;
         boolean canSee = false;
         if (nearest != null && nearest.isAlive() && this.mob.distanceToSqr(nearest) <= this.hearingRangeSq) {
            noisy = this.isTargetNoisy(nearest);
            canSee = this.mob.canSee(nearest);
         }

         if (nearest != null && nearest.isAlive() && !(this.mob.distanceToSqr(nearest) > this.hearingRangeSq)) {
            if (noisy) {
               this.ticksSinceNoise = 0;
               BlockPos soundPos = new BlockPos(nearest.getX(), nearest.getY(), nearest.getZ());
               this.mob.notifyHeardSound(soundPos, 100);
               if (canSee) {
                  if (this.mob.getTarget() != nearest) {
                     this.mob.setTarget(nearest);
                  }
               } else if (this.mob.getTarget() == nearest) {
                  this.mob.setTarget((LivingEntity)null);
                  this.mob.getNavigation().stop();
               }
            } else if (!canSee) {
               if (this.mob.getTarget() instanceof PlayerEntity) {
                  this.mob.setTarget((LivingEntity)null);
                  this.mob.getNavigation().stop();
               }

               ++this.ticksSinceNoise;
               if (this.ticksSinceNoise >= 100) {
                  this.forceDropAggro();
               }
            } else {
               this.ticksSinceNoise = 0;
            }
         } else {
            ++this.ticksSinceNoise;
            if (this.ticksSinceNoise >= 100) {
               this.forceDropAggro();
            }
         }

         if (this.mob.getTarget() == null) {
            BlockPos soundPos = this.mob.getHeardSoundPos();
            if (soundPos != null) {
               double sx = (double)soundPos.getX() + (double)0.5F;
               double sy = (double)soundPos.getY();
               double sz = (double)soundPos.getZ() + (double)0.5F;
               if (this.mob.distanceToSqr(sx, sy, sz) < (double)2.0F) {
                  this.mob.clearHeardSound();
               } else {
                  this.mob.getNavigation().moveTo(sx, sy, sz, 1.2);
               }
            }
         }

      }
   }

   private void forceDropAggro() {
      this.mob.setTarget((LivingEntity)null);
      this.mob.setLastHurtByMob((LivingEntity)null);
      this.mob.getNavigation().stop();
      this.ticksSinceNoise = 0;
   }

   private boolean isTargetNoisy(LivingEntity t) {
      if (!(t instanceof PlayerEntity)) {
         return false;
      } else {
         PlayerEntity p = (PlayerEntity)t;
         if (!p.isSpectator() && !p.abilities.instabuild) {
            if (p.isShiftKeyDown()) {
               return false;
            } else if (p.isSprinting()) {
               return true;
            } else if (p.isUsingItem()) {
               return true;
            } else if (!p.field_82175_bq && p.field_110158_av <= 0) {
               if (Math.abs(p.yd) > 0.08) {
                  return true;
               } else {
                  double dx = p.xd;
                  double dz = p.zd;
                  double speedSq = dx * dx + dz * dz;
                  return speedSq > 0.003;
               }
            } else {
               return true;
            }
         } else {
            return false;
         }
      }
   }
}

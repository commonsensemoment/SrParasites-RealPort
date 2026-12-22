package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.EffectInstance;
import net.minecraft.world.World;

public class EntityAIAttackMeleeStatus extends Goal {
    World world;
    protected EntityParasiteBase attacker;
    protected int attackTick;
    double speedTowardsTarget;
    boolean longMemory;
    Path path;
    private int delayCounter;
    private double targetX;
    private double targetY;
    private double targetZ;
    private double blockDistance;
   private int failedPathFindingPenalty = 0;
   private boolean canPenalize = false;

    public EntityAIAttackMeleeStatus(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD) {
        this.attacker = creature;
        this.world = creature.level;
        this.speedTowardsTarget = speedIn;
        this.longMemory = useLongMemory;
        this.blockDistance = runningD * runningD;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (entitylivingbase == null) {
            return false;
        } else if (entitylivingbase.isAlive() && this.attacker.shouldWorkTask()) {
            if (this.canPenalize) {
                if (0 >= --this.delayCounter) {
                    this.path = this.attacker.getNavigation().createPath(entitylivingbase, 0);
                    this.delayCounter = 4 + this.attacker.getRandom().nextInt(7);
                    return this.path != null;
                } else {
                    return true;
                }
            } else {
                this.path = this.attacker.getNavigation().createPath(entitylivingbase, 0);
                if (this.path != null) {
                    return true;
                } else {
                    return this.getAttackReachSqr(entitylivingbase) >= this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
                }
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (entitylivingbase == null) {
            return false;
        } else if (entitylivingbase.isAlive() && this.attacker.shouldWorkTask()) {
            if (!this.longMemory) {
                return !this.attacker.getNavigation().isDone();
            } else if (!this.attacker.isWithinRestriction(entitylivingbase.blockPosition())) {
                return false;
            } else {
                return !(entitylivingbase instanceof PlayerEntity) || !((PlayerEntity) entitylivingbase).isSpectator() && !((PlayerEntity) entitylivingbase).isCreative();
            }
        } else {
            return false;
        }
    }

   public void start() {
      LivingEntity entitylivingbase = this.attacker.getTarget();
      if (this.attacker.getParasiteStatus() <= 2 && this.attacker.getLLeap() < 1) {
         if ((this.attacker.distanceToSqr(entitylivingbase) > this.blockDistance || this.attacker.getAttackCooldownAni() == 0) && this.attacker.getGeneMod(3)) {
            this.attacker.getNavigation().moveTo(this.path, this.speedTowardsTarget);
            this.attacker.setParasiteStatus(2);
            this.attacker.setAttackCooldownAni(0);
         } else {
            this.attacker.getNavigation().moveTo(this.path, (double)1.0F);
            this.attacker.setParasiteStatus(1);
         }
      }

      this.delayCounter = 0;
   }

    @Override
    public void stop() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (entitylivingbase instanceof PlayerEntity && (((PlayerEntity) entitylivingbase).isSpectator() || ((PlayerEntity) entitylivingbase).isCreative())) {
            this.attacker.setTarget((LivingEntity) null);
        }

        this.attacker.getNavigation().stop();
    }

   public void tick() {
      LivingEntity entitylivingbase = this.attacker.getTarget();
      if (entitylivingbase != null) {
         this.attacker.getLookControl().setLookAt(entitylivingbase, 30.0F, 30.0F);
         double d0 = this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
         --this.delayCounter;
         if ((this.longMemory || this.attacker.getSensing().canSee(entitylivingbase)) && this.delayCounter <= 0 && (this.targetX == (double)0.0F && this.targetY == (double)0.0F && this.targetZ == (double)0.0F || entitylivingbase.distanceToSqr(this.targetX, this.targetY, this.targetZ) >= (double)1.0F || this.attacker.getRandom().nextFloat() < 0.05F)) {
            this.targetX = entitylivingbase.getX();
            this.targetY = entitylivingbase.getBoundingBox().minY;
            this.targetZ = entitylivingbase.getZ();
            this.delayCounter = 4 + this.attacker.getRandom().nextInt(7);
            if (this.canPenalize) {
               this.delayCounter += this.failedPathFindingPenalty;
               if (this.attacker.getNavigation().getPath() != null) {
                  PathPoint finalPathPoint = this.attacker.getNavigation().getPath().getEndNode();
                  if (finalPathPoint != null && entitylivingbase.distanceToSqr((double)finalPathPoint.x, (double)finalPathPoint.y, (double)finalPathPoint.z) < (double)1.0F) {
                     this.failedPathFindingPenalty = 0;
                  } else {
                     this.failedPathFindingPenalty += 10;
                  }
               } else {
                  this.failedPathFindingPenalty += 10;
               }
            }

            if (d0 > (double)1024.0F) {
               this.delayCounter += 10;
            } else if (d0 > (double)256.0F) {
               this.delayCounter += 5;
            }

            if (this.attacker.getParasiteStatus() <= 2 && this.attacker.getLLeap() < 1) {
               if ((this.attacker.distanceToSqr(entitylivingbase) > this.blockDistance || this.attacker.getAttackCooldownAni() == 0) && this.attacker.getGeneMod(3)) {
                  if (!this.attacker.getNavigation().moveTo(entitylivingbase, this.speedTowardsTarget)) {
                     this.delayCounter += 15;
                  }

                  this.attacker.setParasiteStatus(2);
                  this.attacker.setAttackCooldownAni(0);
               } else {
                  if (!this.attacker.getNavigation().moveTo(entitylivingbase, (double)1.0F)) {
                     this.delayCounter += 15;
                  }

                  this.attacker.setParasiteStatus(1);
               }
            }
         }

         --this.attackTick;
         if (this.attackTick > 0 && this.attacker.hasEffect(SRPPotions.PIVOT_E.get())) {
            this.attackTick -= this.attacker.getEffect(SRPPotions.PIVOT_E.get()).getAmplifier() * 2;
         }

         this.checkAndPerformAttack(entitylivingbase, d0);
      }
   }

   protected void checkAndPerformAttack(LivingEntity target, double distance) {
      double d0 = this.getAttackReachSqr(target);
      if (distance <= d0 && this.attackTick <= 0 && this.attacker.canSee(target)) {
         this.attackTick = this.attacker.getAttackSpeed();
         this.attacker.doHurtTarget(target);
      }

   }

    protected double getAttackReachSqr(LivingEntity attackTarget) {
        return (double) (this.attacker.getBbWidth() * 2.0F * this.attacker.getBbWidth() * 2.0F + attackTarget.getBbWidth());
    }

    protected boolean isTargetParasite(LivingEntity target) {
        if (SRPConfigSystems.useOneMind && target instanceof EntityParasiteBase) {
            if (((EntityParasiteBase) target).getTarget() instanceof EntityParasiteBase) {
                this.attacker.setTarget((LivingEntity) null);
                return true;
            } else {
                if (SRPPotions.applySense(this.attacker, 200, this.attacker.distanceToSqr(target), SRPConfigSystems.oneMinRangeCap)) {
                    this.attacker.setTarget(((EntityParasiteBase) target).getTarget());
                } else {
                    this.attacker.setTarget((LivingEntity) null);
                }

                return true;
            }
        } else {
            return false;
        }
    }
}


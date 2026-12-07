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
    private int failedPathFindingPenalty;
    private boolean canPenalize;
    private int attackCooldown;

    public EntityAIAttackMeleeStatus(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD) {
        this.failedPathFindingPenalty = 0;
        this.canPenalize = false;
        this.attacker = creature;
        this.world = creature.level;
        this.speedTowardsTarget = speedIn;
        this.longMemory = useLongMemory;
        this.blockDistance = runningD * runningD;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.attackCooldown = 20;
    }

    public EntityAIAttackMeleeStatus(EntityParasiteBase creature, double speedIn, boolean useLongMemory, double runningD, int attCool) {
        this(creature, speedIn, useLongMemory, runningD);
        this.attackCooldown = attCool;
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

    @Override
    public void start() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (entitylivingbase != null && 2 >= this.attacker.getParasiteStatus() && 1 > this.attacker.getLLeap()) {
            if (!(this.attacker.distanceToSqr(entitylivingbase) > this.blockDistance) && this.attacker.getAttackCooldownAni() != 0) {
                this.attacker.getNavigation().moveTo(this.path, 1.0D);
                this.attacker.setParasiteStatus(1);
            } else {
                this.attacker.getNavigation().moveTo(this.path, this.speedTowardsTarget);
                this.attacker.setParasiteStatus(2);
                this.attacker.setAttackCooldownAni(0);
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

    @Override
    public void tick() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (entitylivingbase != null) {
            this.attacker.getLookControl().setLookAt(entitylivingbase, 30.0F, 30.0F);
            double d0 = this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
            --this.delayCounter;
            if ((this.longMemory || this.attacker.getSensing().canSee(entitylivingbase)) && 0 >= this.delayCounter && (this.targetX == 0.0D && this.targetY == 0.0D && this.targetZ == 0.0D || entitylivingbase.distanceToSqr(this.targetX, this.targetY, this.targetZ) >= 1.0D || 0.05F > this.attacker.getRandom().nextFloat())) {
                this.targetX = entitylivingbase.getX();
                this.targetY = entitylivingbase.getBoundingBox().minY;
                this.targetZ = entitylivingbase.getZ();
                this.delayCounter = 4 + this.attacker.getRandom().nextInt(7);
                if (this.canPenalize) {
                    this.delayCounter += this.failedPathFindingPenalty;
                    if (this.attacker.getNavigation().getPath() != null) {
                        PathPoint finalPathPoint = this.attacker.getNavigation().getPath().getEndNode();
                        if (finalPathPoint != null && 1.0D > entitylivingbase.distanceToSqr((double) finalPathPoint.x, (double) finalPathPoint.y, (double) finalPathPoint.z)) {
                            this.failedPathFindingPenalty = 0;
                        } else {
                            this.failedPathFindingPenalty += 10;
                        }
                    } else {
                        this.failedPathFindingPenalty += 10;
                    }
                }

                if (d0 > 1024.0D) {
                    this.delayCounter += 10;
                } else if (d0 > 256.0D) {
                    this.delayCounter += 5;
                }

                if (2 >= this.attacker.getParasiteStatus() && 1 > this.attacker.getLLeap()) {
                    if (!(this.attacker.distanceToSqr(entitylivingbase) > this.blockDistance) && this.attacker.getAttackCooldownAni() != 0) {
                        if (!this.attacker.getNavigation().moveTo(entitylivingbase, 1.0D)) {
                            this.delayCounter += 15;
                        }

                        this.attacker.setParasiteStatus(1);
                    } else {
                        if (!this.attacker.getNavigation().moveTo(entitylivingbase, this.speedTowardsTarget)) {
                            this.delayCounter += 15;
                        }

                        this.attacker.setParasiteStatus(2);
                        this.attacker.setAttackCooldownAni(0);
                    }
                }
            }

            --this.attackTick;
            if (this.attackTick > 0 && this.attacker.hasEffect(SRPPotions.PIVOT_E.get())) {
                EffectInstance pivot = this.attacker.getEffect(SRPPotions.PIVOT_E.get());
                if (pivot != null) {
                    this.attackTick -= pivot.getAmplifier() * 2;
                }
            }

            this.checkAndPerformAttack(entitylivingbase, d0);
        }
    }

    protected void checkAndPerformAttack(LivingEntity target, double distance) {
        double d0 = this.getAttackReachSqr(target);
        if (!this.isTargetParasite(target)) {
            if (d0 >= distance && 0 >= this.attackTick && this.attacker.canSee(target)) {
                this.attackTick = this.attackCooldown;
                this.attacker.doHurtTarget(target);
            }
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


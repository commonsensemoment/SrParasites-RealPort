package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class EntityAIAttackVenkrol extends Goal {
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
    protected final int attackInterval = 20;
    private int failedPathFindingPenalty = 0;
    private boolean canPenalize = false;

    public EntityAIAttackVenkrol(EntityParasiteBase creature, double speedIn, boolean useLongMemory) {
        this.attacker = creature;
        this.world = creature.level;
        this.speedTowardsTarget = speedIn;
        this.longMemory = useLongMemory;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (!this.attacker.shouldWorkTask()) {
            return false;
        } else if (entitylivingbase == null) {
            return false;
        } else if (!entitylivingbase.isAlive()) {
            return false;
        } else if (this.canPenalize) {
            if (0 >= --this.delayCounter) {
                this.delayCounter = 4 + this.attacker.getRandom().nextInt(7);
                return this.path != null;
            } else {
                return true;
            }
        } else if (this.path != null) {
            return true;
        } else {
            return this.getAttackReachSqr(entitylivingbase) >= this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
        }
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (!this.attacker.shouldWorkTask()) {
            return false;
        } else if (entitylivingbase == null) {
            return false;
        } else if (!entitylivingbase.isAlive()) {
            return false;
        } else if (!this.longMemory) {
            return !this.attacker.getNavigation().isDone();
        } else if (!this.attacker.isWithinRestriction(entitylivingbase.blockPosition())) {
            return false;
        } else {
            return !(entitylivingbase instanceof PlayerEntity) || !((PlayerEntity) entitylivingbase).isSpectator() && !((PlayerEntity) entitylivingbase).isCreative();
        }
    }

    @Override
    public void start() {
        this.attacker.setParasiteStatus(1);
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
        if (entitylivingbase == null) {
            return;
        }
        double d0 = this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
        --this.delayCounter;
        if ((this.longMemory || this.attacker.getSensing().canSee(entitylivingbase)) && 0 >= this.delayCounter && (this.targetX == 0.0D && this.targetY == 0.0D && this.targetZ == 0.0D || entitylivingbase.distanceToSqr(this.targetX, this.targetY, this.targetZ) >= 1.0D || 0.05F > this.attacker.getRandom().nextFloat())) {
            this.targetX = entitylivingbase.getX();
            this.targetY = entitylivingbase.getBoundingBox().minY;
            this.targetZ = entitylivingbase.getZ();
            this.delayCounter = 4 + this.attacker.getRandom().nextInt(7);
            if (this.canPenalize) {
                this.delayCounter += this.failedPathFindingPenalty;
                this.failedPathFindingPenalty += 10;
            }

            if (d0 > 1024.0D) {
                this.delayCounter += 10;
            } else if (d0 > 256.0D) {
                this.delayCounter += 5;
            }

            this.attacker.setParasiteStatus(1);
        }

        this.attacker.setParasiteStatus(1);
        this.attackTick = Math.max(this.attackTick - 1, 0);
        this.checkAndPerformAttack(entitylivingbase, d0);
    }

    protected void checkAndPerformAttack(LivingEntity target, double distance) {
        double d0 = this.getAttackReachSqr(target);
        if (d0 >= distance && 0 >= this.attackTick) {
            this.attackTick = 20;
            this.attacker.swing(Hand.MAIN_HAND);
            this.attacker.doHurtTarget(target);
        }
    }

    protected double getAttackReachSqr(LivingEntity attackTarget) {
        return (double) (this.attacker.getBbWidth() * 2.0F * this.attacker.getBbWidth() * 2.0F + attackTarget.getBbWidth());
    }
}


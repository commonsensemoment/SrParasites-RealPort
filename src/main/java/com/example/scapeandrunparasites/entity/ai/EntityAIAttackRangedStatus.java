package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import java.util.EnumSet;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

public class EntityAIAttackRangedStatus extends Goal {
    private final EntityParasiteBase entityHost;
    private final IRangedAttackMob rangedAttackEntityHost;
    private LivingEntity attackTarget;
    private int rangedAttackTime;
    private final double entityMoveSpeed;
    private int seeTime;
    private final int attackIntervalMin;
    private final int maxRangedAttackTime;
    private final float attackRadius;
    private final float maxAttackDistance;

    public EntityAIAttackRangedStatus(IRangedAttackMob attacker, double movespeed, int maxAttackTime, float maxAttackDistanceIn) {
        this(attacker, movespeed, maxAttackTime, maxAttackTime, maxAttackDistanceIn);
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

    @Override
    public boolean canUse() {
        LivingEntity entitylivingbase = this.entityHost.getTarget();
        if (entitylivingbase != null && !this.entityHost.shouldWorkTask()) {
            this.attackTarget = entitylivingbase;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return (this.canUse() || !this.entityHost.getNavigation().isDone()) && !this.entityHost.shouldWorkTask();
    }

    @Override
    public void stop() {
        this.attackTarget = null;
        this.seeTime = 0;
        this.rangedAttackTime = -1;
    }

    @Override
    public void tick() {
        this.entityHost.setParasiteStatus(2);
        if (this.attackTarget == null) {
            this.stop();
        } else if (!this.attackTarget.isAlive()) {
            this.stop();
        } else {
            double d0 = this.entityHost.distanceToSqr(this.attackTarget.getX(), this.attackTarget.getBoundingBox().minY, this.attackTarget.getZ());
            boolean flag = this.entityHost.getSensing().canSee(this.attackTarget);
            if (flag) {
                ++this.seeTime;
            } else {
                this.seeTime = 0;
            }

            if ((double) this.maxAttackDistance >= d0 && this.seeTime >= 20) {
                this.entityHost.getNavigation().stop();
            } else {
                this.entityHost.getNavigation().moveTo(this.attackTarget, this.entityMoveSpeed);
            }

            if (this.entityHost.hasEffect(SRPPotions.RAGE_E.get())) {
                --this.rangedAttackTime;
            }

            if (--this.rangedAttackTime == 0) {
                if (!flag) {
                    return;
                }

                float f = MathHelper.sqrt(d0) / this.attackRadius;
                float lvt_5_1_ = MathHelper.clamp(f, 0.1F, 1.0F);
                this.rangedAttackEntityHost.performRangedAttack(this.attackTarget, lvt_5_1_);
                this.entityHost.setNoActionTime(0);
                this.rangedAttackTime = MathHelper.floor(f * (float) (this.maxRangedAttackTime - this.attackIntervalMin) + (float) this.attackIntervalMin);
            } else if (0 > this.rangedAttackTime) {
                float f2 = MathHelper.sqrt(d0) / this.attackRadius;
                this.rangedAttackTime = MathHelper.floor(f2 * (float) (this.maxRangedAttackTime - this.attackIntervalMin) + (float) this.attackIntervalMin);
            }
        }
    }
}


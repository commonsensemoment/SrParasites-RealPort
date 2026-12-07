package com.example.scapeandrunparasites.entity.ai;

import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.pathfinding.GroundPathNavigator;

public class EntityAISwimmingDiving extends Goal {
    private final MobEntity parent;
    private double yMotion;

    public EntityAISwimmingDiving(MobEntity parentIn, double y) {
        this.parent = parentIn;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP));
        this.yMotion = y;
        if (parentIn.getNavigation() instanceof GroundPathNavigator) {
            ((GroundPathNavigator) parentIn.getNavigation()).setCanFloat(true);
        } else if (parentIn.getNavigation() instanceof FlyingPathNavigator) {
            ((FlyingPathNavigator) parentIn.getNavigation()).setCanOpenDoors(true);
        }
    }

    @Override
    public boolean canUse() {
        if (!this.parent.isInWater() && !this.parent.isInLava()) {
            return false;
        } else {
            if (this.parent.getTarget() != null) {
                LivingEntity target = this.parent.getTarget();
                if ((target.isInWater() || target.isInLava()) && 25.0D > target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ()) && -1.0D > target.getY() - this.parent.getY()) {
                    this.parent.setDeltaMovement(this.parent.getDeltaMovement().add(0.0D, -this.yMotion, 0.0D));
                    return false;
                }
            }
            return true;
        }
    }

    @Override
    public void tick() {
        if (0.8F > this.parent.getRandom().nextFloat()) {
            this.parent.getJumpControl().jump();
        }
    }
}



package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.world.World;

public class EntityAIParasiteFollow extends Goal {
    private final EntityParasiteBase tameable;
    private LivingEntity owner;
    World world;
    private final double followSpeed;
    private final PathNavigator petPathfinder;
    private int timeToRecalcPath;
    double minBlockDistance;
    double maxBlockDistance;
    private float oldWaterCost;
    private boolean canSendOrder;

    public EntityAIParasiteFollow(EntityParasiteBase tameableIn, double followSpeedIn, double mindistance, double maxdistance, boolean send) {
        this.tameable = tameableIn;
        this.world = tameableIn.level;
        this.followSpeed = followSpeedIn;
        this.petPathfinder = tameableIn.getNavigation();
        this.minBlockDistance = mindistance * mindistance;
        this.maxBlockDistance = maxdistance * maxdistance;
        this.canSendOrder = send;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        EntityParasiteBase entitylivingbase = this.tameable.getParasiteFollowing();
        if (entitylivingbase == null) {
            return false;
        } else if (this.minBlockDistance > this.tameable.distanceToSqr(entitylivingbase)) {
            return false;
        } else {
            this.owner = entitylivingbase;
            return true;
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.owner.isAlive()) {
            this.tameable.setParasiteToFollow((EntityParasiteBase) null);
            return false;
        } else {
            return !this.petPathfinder.isDone() && this.tameable.distanceToSqr(this.owner) > this.maxBlockDistance;
        }
    }

    @Override
    public void start() {
        this.timeToRecalcPath = 0;
        this.oldWaterCost = this.tameable.getPathfindingMalus(PathNodeType.WATER);
        this.tameable.setPathfindingMalus(PathNodeType.WATER, 0.0F);
    }

    @Override
    public void stop() {
        this.petPathfinder.stop();
        this.tameable.setPathfindingMalus(PathNodeType.WATER, this.oldWaterCost);
    }

    @Override
    public void tick() {
        this.tameable.getLookControl().setLookAt(this.owner, 10.0F, (float) this.tameable.getMaxHeadXRot());
        if (this.tameable.getTarget() != null && this.canSendOrder && this.tameable.getParasiteFollowing() != null && this.tameable.getParasiteFollowing().getTarget() == null && !(this.tameable.getTarget() instanceof EntityParasiteBase)) {
            this.tameable.getParasiteFollowing().setTarget(this.tameable.getTarget());
        }

        if (0 >= --this.timeToRecalcPath) {
            this.timeToRecalcPath = 10;
            if (!this.petPathfinder.moveTo(this.owner, this.followSpeed)) {
                this.tameable.setParasiteToFollow((EntityParasiteBase) null);
            }
        }
    }
}
package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.math.vector.Vector3d;

public class EntityAIAvoidEntityStatus<T extends Entity> extends Goal {
    private final Predicate<Entity> canBeSeenSelector;
    protected EntityParasiteBase entity;
    private final double farSpeed;
    protected T closestLivingEntity;
    private final float avoidDistance;
    private Path path;
    private final PathNavigator navigation;
    private final Class<T> classToAvoid;
    private final Predicate<? super T> avoidTargetSelector;

    public EntityAIAvoidEntityStatus(EntityParasiteBase entityIn, Class<T> classToAvoidIn, float avoidDistanceIn, double farSpeedIn) {
        this(entityIn, classToAvoidIn, (e) -> true, avoidDistanceIn, farSpeedIn);
    }

    public EntityAIAvoidEntityStatus(EntityParasiteBase entityIn, Class<T> classToAvoidIn, Predicate<? super T> avoidTargetSelectorIn, float avoidDistanceIn, double farSpeedIn) {
        this.canBeSeenSelector = new Predicate<Entity>() {
            @Override
            public boolean test(@Nullable Entity p_apply_1_) {
                return p_apply_1_ != null && p_apply_1_.isAlive() && EntityAIAvoidEntityStatus.this.entity.getSensing().canSee(p_apply_1_) && !EntityAIAvoidEntityStatus.this.entity.isAlliedTo(p_apply_1_);
            }
        };
        this.entity = entityIn;
        this.classToAvoid = classToAvoidIn;
        this.avoidTargetSelector = avoidTargetSelectorIn;
        this.avoidDistance = avoidDistanceIn;
        this.farSpeed = farSpeedIn;
        this.navigation = entityIn.getNavigation();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        List<T> list = this.entity.level.getEntitiesOfClass(this.classToAvoid, this.entity.getBoundingBox().inflate((double) this.avoidDistance, 3.0D, (double) this.avoidDistance), (target) ->
                EntityPredicates.NO_CREATIVE_OR_SPECTATOR.test(target) && this.canBeSeenSelector.test(target) && this.avoidTargetSelector.test(target));
        if (!list.isEmpty() && !this.entity.shouldWorkTask()) {
            this.closestLivingEntity = list.get(0);
            Vector3d vec3d = RandomPositionGenerator.getPosAvoid(this.entity, 16, 7, this.closestLivingEntity.position());
            if (vec3d == null) {
                return false;
            } else if (this.closestLivingEntity.distanceToSqr(vec3d.x, vec3d.y, vec3d.z) < this.closestLivingEntity.distanceToSqr(this.entity)) {
                return false;
            } else {
                this.path = this.navigation.createPath(vec3d.x, vec3d.y, vec3d.z, 0);
                return this.path != null;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return !this.navigation.isDone();
    }

    @Override
    public void start() {
        this.navigation.moveTo(this.path, this.farSpeed);
    }

    @Override
    public void stop() {
        this.closestLivingEntity = null;
    }

    @Override
    public void tick() {
        this.entity.getNavigation().setSpeedModifier(this.farSpeed);
    }
}


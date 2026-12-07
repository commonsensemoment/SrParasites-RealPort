package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

public class EntityAIAttackMeleeRanged extends Goal {
    private final EntityParasiteBase parentEntity;
    private double minDistance;
    private double maxDistance;
    private double prepDistance;
    private boolean pulling;
    private float str;

    public EntityAIAttackMeleeRanged(EntityParasiteBase in, double minD, double maxD, double prepD, boolean pull, float str) {
        this.parentEntity = in;
        this.minDistance = minD;
        this.maxDistance = maxD;
        this.prepDistance = prepD;
        this.pulling = pull;
        this.str = str;
    }

    @Override
    public boolean canUse() {
        return this.parentEntity.getTarget() != null;
    }

    @Override
    public void stop() {
        this.parentEntity.setParasiteStatus(0);
    }

    @Override
    public void tick() {
        if (this.parentEntity.getTarget() == null) {
            this.stop();
        } else {
            LivingEntity entitylivingbase = this.parentEntity.getTarget();
            if (this.prepDistance * this.prepDistance > entitylivingbase.distanceToSqr(this.parentEntity) && this.parentEntity.canSee(entitylivingbase)) {
                this.parentEntity.setParasiteStatus(15);
                if (this.maxDistance * this.maxDistance > entitylivingbase.distanceToSqr(this.parentEntity) && entitylivingbase.distanceToSqr(this.parentEntity) > this.minDistance * this.minDistance && this.parentEntity.tickCount % 20 == 0) {
                    float f = (float) MathHelper.atan2(entitylivingbase.getZ() - this.parentEntity.getZ(), entitylivingbase.getX() - this.parentEntity.getX());
                    EntityDamage entityevokerfangs = new EntityDamage(this.parentEntity.level, entitylivingbase.getX(), entitylivingbase.getY(), entitylivingbase.getZ(), f, this.parentEntity, 1.0F, this.pulling, 1.0F);
                    this.parentEntity.level.addFreshEntity(entityevokerfangs);
                }
            } else {
                this.parentEntity.setParasiteStatus(0);
            }
        }
    }
}


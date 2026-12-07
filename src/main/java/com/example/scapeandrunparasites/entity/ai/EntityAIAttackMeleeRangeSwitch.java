package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAIAttackMeleeRangeSwitch extends Goal {
    private EntityParasiteBase parent;
    private float distance;

    public EntityAIAttackMeleeRangeSwitch(EntityParasiteBase in, float meleeDistance) {
        this.parent = in;
        this.distance = meleeDistance;
    }

    @Override
    public boolean canUse() {
        return this.parent.getTarget() != null;
    }

    @Override
    public void tick() {
        if (this.parent.getTarget() != null) {
            LivingEntity entitylivingbase = this.parent.getTarget();
            if (this.distance > entitylivingbase.distanceTo(this.parent) && this.parent.canSee(entitylivingbase)) {
                this.parent.setWorkTask(true);
            } else {
                this.parent.setWorkTask(false);
            }
        }
    }
}


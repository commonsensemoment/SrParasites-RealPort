package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.EnumSet;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAIAttackSwell extends Goal {
    EntityParasiteBase swellingParasite;
    LivingEntity creeperAttackTarget;
    double distance;

    public EntityAIAttackSwell(EntityParasiteBase in) {
        this.swellingParasite = in;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        this.distance = 9.0D;
    }

    public EntityAIAttackSwell(EntityParasiteBase in, double dis) {
        this(in);
        this.distance = dis;
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        LivingEntity entitylivingbase = this.swellingParasite.getTarget();
        return this.swellingParasite.getSelfeState() > 0 || entitylivingbase != null && this.distance > this.swellingParasite.distanceToSqr(entitylivingbase);
    }

    @Override
    public void start() {
        this.swellingParasite.getNavigation().stop();
        this.creeperAttackTarget = this.swellingParasite.getTarget();
    }

    @Override
    public void stop() {
        this.creeperAttackTarget = null;
    }

    @Override
    public void tick() {
        if (this.creeperAttackTarget == null) {
            this.swellingParasite.setSelfeState(-1);
        } else if (this.swellingParasite.distanceToSqr(this.creeperAttackTarget) > 49.0D) {
            this.swellingParasite.setSelfeState(-1);
        } else if (!this.swellingParasite.getSensing().canSee(this.creeperAttackTarget)) {
            this.swellingParasite.setSelfeState(-1);
        } else {
            this.swellingParasite.setSelfeState(1);
        }
    }
}

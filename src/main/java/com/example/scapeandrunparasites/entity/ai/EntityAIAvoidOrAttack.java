package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;

public class EntityAIAvoidOrAttack extends Goal {
    private final EntityParasiteBase parent;
    private int tickss;
    private float light;

    public EntityAIAvoidOrAttack(EntityParasiteBase in, float lightR) {
        this.parent = in;
        this.tickss = 20;
        this.light = lightR;
        this.parent.setWorkTask(false);
    }

    @Override
    public boolean canUse() {
        --this.tickss;
        if (0 > this.tickss) {
            this.tickss = 20;
            return this.parent.getParasiteFollowing() == null;
        } else {
            return false;
        }
    }

    @Override
    public void tick() {
        float f = this.parent.getBrightness();
        if (this.parent.hasEffect(Effects.NIGHT_VISION) && 16 > this.parent.getParasiteType()) {
            this.parent.setWorkTask(true);
        } else {
            if (f >= this.light) {
                boolean flag = true;
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate(10.0D, 2.0D, 10.0D);

                for (EntityParasiteBase mob : this.parent.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
                    if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive()) {
                        if (flag) {
                            flag = false;
                            this.parent.setWorkTask(true);
                        }

                        if (this.parent.getParasiteFollowing() == null) {
                            if (mob.getParasiteFollowing() == null) {
                                this.parent.setParasiteToFollow(mob);
                            } else if (mob.getParasiteFollowing().getParasiteType() >= 11) {
                                this.parent.setParasiteToFollow(mob.getParasiteFollowing());
                            }
                        }

                        mob.setWorkTask(true);
                    }
                }

                if (flag) {
                    this.parent.setWorkTask(false);
                }
            } else {
                this.parent.setWorkTask(true);
            }
        }
    }
}


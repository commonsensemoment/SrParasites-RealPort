package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

public class EntityAIEvadeDash extends Goal {
    private final EntityParasiteBase parent;
    private int eCooldown;
    private int cooldown;
    private int eDuration;
    private int tracker;
    private boolean inC;
    private int blockDistance;
    private double dash;
    private int maxDis;

    public EntityAIEvadeDash(EntityParasiteBase in, int cooldown, int duration, int distance) {
        this.parent = in;
        this.tracker = 0;
        this.eCooldown = cooldown;
        this.cooldown = cooldown + 1;
        this.eDuration = duration;
        this.blockDistance = distance * distance;
        this.inC = false;
        this.dash = 3.0D;
        this.maxDis = 225;
    }

    public EntityAIEvadeDash(EntityParasiteBase in, int cooldown, int duration, int distance, double dash, int maxD) {
        this(in, cooldown, duration, distance);
        this.dash = dash;
        this.maxDis = maxD * maxD;
    }

    @Override
    public boolean canUse() {
        return (this.parent.getTarget() != null || this.inC) && this.parent.getParasiteStatus() > 0 && 3 > this.parent.getParasiteStatus() && this.parent.isOnGround();
    }

    @Override
    public void stop() {
        this.cooldown = 0;
        this.tracker = 0;
        this.inC = false;
        this.parent.xxa = 0.0F;
    }

    @Override
    public void tick() {
        LivingEntity target = this.parent.getTarget();
        if (target != null || this.inC) {
            if (this.inC) {
                ++this.tracker;
                if (this.tracker >= this.eDuration) {
                    this.parent.xxa = 0.0F;
                    this.tracker = 0;
                    this.cooldown = 0;
                    this.inC = false;
                }
            } else if (target != null) {
            if (this.parent.distanceToSqr(target) > (double)this.blockDistance && this.parent.canSee(target) && this.parent.distanceToSqr(target) < (double)this.maxDis && this.cooldown < this.eCooldown) {
                    ++this.cooldown;
                }

                if (this.cooldown >= this.eCooldown) {
                    this.parent.particleStatus((byte) 10);
                    double dd0 = target.getX() - this.parent.getX();
                    double dd1 = target.getZ() - this.parent.getZ();
                    float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                    double i = 0.0D;
                    double j = 0.0D;
                    if (this.parent.level.random.nextBoolean()) {
                        i = this.dash;
                    } else {
                        j = this.dash;
                    }

                    this.parent.setDeltaMovement(
                            this.parent.getDeltaMovement().x + dd0 / (double) f * this.dash * 0.8D + this.parent.getDeltaMovement().x * 0.2D + i,
                            this.parent.getDeltaMovement().y,
                            this.parent.getDeltaMovement().z + dd1 / (double) f * this.dash * 0.8D + this.parent.getDeltaMovement().z * 0.2D + j
                    );
                    this.parent.getNavigation().stop();
                    this.stop();
                }
            }
        }
    }
}


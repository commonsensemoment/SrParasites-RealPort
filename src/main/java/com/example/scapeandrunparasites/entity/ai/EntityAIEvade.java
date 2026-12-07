package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.MathHelper;

public class EntityAIEvade extends Goal {
    private final EntityParasiteBase parent;
    private int eCooldown;
    private int cooldown;
    private int eDuration;
    private int tracker;
    private boolean inC;
    private int blockDistance;

    public EntityAIEvade(EntityParasiteBase in, int cooldown, int duration, int distance) {
        this.parent = in;
        this.tracker = 0;
        this.eCooldown = cooldown;
        this.cooldown = cooldown + 1;
        this.eDuration = duration;
        this.blockDistance = distance * distance;
        this.inC = false;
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
        if ((target != null || this.inC) && !this.parent.hasEffect(Effects.MOVEMENT_SLOWDOWN)) {
            if (this.inC) {
                ++this.tracker;
                if (this.tracker >= this.eDuration) {
                    this.parent.xxa = 0.0F;
                    this.tracker = 0;
                    this.cooldown = 0;
                    this.inC = false;
                }
            } else if (target != null) {
                if (this.parent.distanceToSqr(target) > (double) this.blockDistance && this.parent.canSee(target) && 225.0D > this.parent.distanceToSqr(target)) {
                    ++this.cooldown;
                }

                if (this.cooldown >= this.eCooldown && this.parent.xxa == 0.0F) {
                    int i = this.parent.getRandom().nextInt(2) == 0 ? 1 : -1;
                    this.parent.xxa = (float) i;
                    this.inC = true;
                    double dd0 = target.getX() - this.parent.getX();
                    double dd1 = target.getZ() - this.parent.getZ();
                    float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                    this.parent.setDeltaMovement(
                            this.parent.getDeltaMovement().x + dd0 / (double) f * 1.77D * 0.8D + this.parent.getDeltaMovement().x * 0.2D,
                            0.2D + (double) this.parent.getBbHeight() * 0.1D,
                            this.parent.getDeltaMovement().z + dd1 / (double) f * 1.77D * 0.8D + this.parent.getDeltaMovement().z * 0.2D
                    );
                    this.parent.getNavigation().stop();
                }
            }
        }
    }
}
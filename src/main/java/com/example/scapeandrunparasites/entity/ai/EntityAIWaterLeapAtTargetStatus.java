package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;

public class EntityAIWaterLeapAtTargetStatus extends Goal {
    private EntityParasiteBase leaper;
    private float leapMotionY;
    private float targetY;
    private double jumpSpeed;
    private int jCooldown;
    private int jumpR;
    private int attackTimer = 0;
    private int attacking = 0;
    private double targetX;
    private double targetZ;

    public EntityAIWaterLeapAtTargetStatus(EntityParasiteBase leapingEntity, float leapMotionYIn, double speed, int distance, int cooldown, int jumpDamageRange) {
        this.leaper = leapingEntity;
        this.leapMotionY = leapMotionYIn;
        this.jumpSpeed = speed;
        this.jCooldown = cooldown;
        this.jumpR = jumpDamageRange;
    }

    @Override
    public boolean canUse() {
        return this.leaper.isInWater() || this.leaper.isInLava() || this.attacking >= 1;
    }

    @Override
    public void tick() {
        if (this.leaper.getTarget() != null && this.leaper.shouldWorkTask()) {
            if (this.leaper.getTarget().isAlive() && 2 >= this.leaper.getParasiteStatus()) {
                LivingEntity entitylivingbase = this.leaper.getTarget();
                ++this.attackTimer;
                if (this.attackTimer >= this.jCooldown && this.attacking == 0) {
                    ++this.attacking;
                    this.targetX = entitylivingbase.getX();
                    this.targetZ = entitylivingbase.getZ();
                    this.targetY = (float) (entitylivingbase.getY() - this.leaper.getY()) * 0.07F;
                    if (0.0F >= this.targetY) {
                        this.targetY = 0.0F;
                    }
                }
            } else if (this.attackTimer > 0) {
                --this.attackTimer;
            }
        } else if (this.attackTimer > 0) {
            --this.attackTimer;
        }

        if (this.attacking >= 1) {
            ++this.attacking;
            if (this.attacking == 2 && this.leaper.isOnGround()) {
                this.leaper.setParasiteStatus(10);
                if (this.leaper.getNavigation().getPath() != null) {
                    this.leaper.getNavigation().stop();
                }

                double d0 = this.targetX - this.leaper.getX();
                double d1 = this.targetZ - this.leaper.getZ();
                double f = (double) MathHelper.sqrt(d0 * d0 + d1 * d1);
                this.leaper.setDeltaMovement(
                        this.leaper.getDeltaMovement().x + d0 / f * this.jumpSpeed * 0.9D + this.leaper.getDeltaMovement().x * 0.3D,
                        (double) this.leapMotionY + (double) this.targetY,
                        this.leaper.getDeltaMovement().z + d1 / f * this.jumpSpeed * 0.9D + this.leaper.getDeltaMovement().z * 0.3D
                );
            }

            if (this.attacking >= 3 && this.leaper.isOnGround()) {
                if (this.jumpR != 0) {
                    AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.leaper.getX(), this.leaper.getY(), this.leaper.getZ(), this.leaper.getX() + 1.0D, this.leaper.getY() + 1.0D, this.leaper.getZ() + 1.0D)).inflate((double) this.jumpR, 2.0D, (double) this.jumpR);

                    for (LivingEntity mob : this.leaper.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                        if (mob != this.leaper && !(mob instanceof EntityParasiteBase)) {
                            mob.knockback(2.5F, this.leaper.getX() - mob.getX(), this.leaper.getZ() - mob.getZ());
                            this.leaper.doHurtTarget(mob);
                        }
                    }
                }

                this.attacking = 0;
                this.attackTimer = 0;
                this.leaper.setParasiteStatus(2);
            }
        }
    }
}

package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityAIAttackProjectile extends Goal {
    private final EntityParasiteBase parentEntity;
    private int attackTimer;
    private int cooldown;
    private int shootingTimes;
    private int shootingUpdate;
    private int tickInterval;
    private int heighA;
    private boolean canShootH;

    public EntityAIAttackProjectile(EntityParasiteBase parent, int cooldown, int tickInter, int shootingTim) {
        this(parent, cooldown, tickInter, shootingTim, false);
    }

    public EntityAIAttackProjectile(EntityParasiteBase parent, int cooldown, int tickInter, int shootingTim, boolean homming) {
        this.parentEntity = parent;
        this.attackTimer = 0;
        this.cooldown = cooldown;
        this.shootingTimes = shootingTim;
        this.shootingUpdate = 0;
        this.tickInterval = tickInter;
        this.canShootH = homming;
    }

    @Override
    public boolean canUse() {
        return this.parentEntity.getTarget() != null;
    }

    @Override
    public void stop() {
        this.shootingUpdate = 0;
        this.attackTimer = 0;
    }

    @Override
    public void tick() {
        if (this.parentEntity.getTarget() != null && 3 > this.parentEntity.getParasiteStatus()) {
            if (!this.parentEntity.getTarget().isAlive()) {
                this.attackTimer = 0;
            } else {
                LivingEntity entitylivingbase = this.parentEntity.getTarget();
                if (this.parentEntity.getParasiteStatus() == 0) {
                    this.parentEntity.setParasiteStatus(1);
                }

                if (4225.0D > entitylivingbase.distanceToSqr(this.parentEntity) && this.parentEntity.canSee(entitylivingbase)) {
                    ++this.attackTimer;
                    if (this.parentEntity.hasEffect(SRPPotions.RAGE_E.get())) {
                        ++this.attackTimer;
                    }

                    if (this.attackTimer == this.cooldown - 10) {
                        EntityCanShoot shooter = (EntityCanShoot) this.parentEntity;
                        shooter.playProjSound();
                    }

                    if (this.attackTimer > this.cooldown) {
                        if (this.shootingTimes > this.shootingUpdate) {
                            if (this.attackTimer % this.tickInterval == 0) {
                                this.shoot(entitylivingbase, this.parentEntity.level);
                                ++this.shootingUpdate;
                            }
                        } else {
                            this.attackTimer = 0;
                            this.shootingUpdate = 0;
                        }
                    }
                } else if (this.attackTimer > 0) {
                    --this.attackTimer;
                }
            }
        } else {
            this.attackTimer = 0;
        }
    }

    private void shoot(LivingEntity entitylivingbase, World world) {
        if (!entitylivingbase.isOnGround() && this.canShootH) {
            ++this.heighA;
        } else {
            this.heighA = 0;
        }

        if (5 >= this.heighA) {
            Vector3d vec3d = this.parentEntity.getViewVector(1.0F);
            double d2 = entitylivingbase.getX() - (this.parentEntity.getX() + vec3d.x);
            double d3 = entitylivingbase.getBoundingBox().minY + (double) (entitylivingbase.getBbHeight() / 2.0F) - (0.5D + this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F));
            double d4 = entitylivingbase.getZ() - (this.parentEntity.getZ() + vec3d.z);
            EntityCanShoot shooter = (EntityCanShoot) this.parentEntity;
            Entity entitylargefireball = shooter.getProj(d2, d3, d4);
            entitylargefireball.setPos(
                    this.parentEntity.getX() + vec3d.x,
                    this.parentEntity.getY() + (double) this.parentEntity.getEyeHeight() - 0.2D,
                    this.parentEntity.getZ() + vec3d.z
            );
            world.addFreshEntity(entitylargefireball);
            this.parentEntity.setNoActionTime(0);
        }
    }
}


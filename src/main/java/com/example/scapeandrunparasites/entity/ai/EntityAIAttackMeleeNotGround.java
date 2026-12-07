package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

public class EntityAIAttackMeleeNotGround extends Goal {
    protected EntityParasiteBase attacker;
    protected int attackTick;
    private double attack;
    private double track;
    private int cooldown;
    private int currentCD;
    private double speed;
    private boolean needAir;

    public EntityAIAttackMeleeNotGround(EntityParasiteBase creature, double attackD, double tracking, double spee, boolean air) {
        this.attacker = creature;
        this.attack = attackD * attackD;
        this.track = tracking * tracking;
        this.cooldown = 0;
        this.currentCD = 80;
        this.speed = spee;
        this.needAir = air;
    }

    public EntityAIAttackMeleeNotGround(EntityParasiteBase creature, double attackD, double tracking, double spee, boolean air, int cd) {
        this(creature, attackD, tracking, spee, air);
        this.currentCD = cd;
    }

    @Override
    public boolean canUse() {
        return this.attacker.getTarget() != null;
    }

    @Override
    public void tick() {
        LivingEntity entitylivingbase = this.attacker.getTarget();
        if (entitylivingbase != null) {
            if (!entitylivingbase.isAlive()) {
                this.attacker.setTarget((LivingEntity) null);
            } else {
                if (this.needAir) {
                    if (this.attacker.isInWater()) {
                        return;
                    }
                } else if (!this.attacker.isInWater()) {
                    return;
                }

                ++this.cooldown;
                if (this.cooldown >= this.currentCD) {
                    this.attacker.getLookControl().setLookAt(entitylivingbase, 30.0F, 30.0F);
                    double d0 = this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
                    if (this.track > this.attacker.distanceToSqr(entitylivingbase) && this.attacker.canSee(entitylivingbase)) {
                        double dd0 = entitylivingbase.getX() - this.attacker.getX();
                        double dd1 = entitylivingbase.getZ() - this.attacker.getZ();
                        double yy = entitylivingbase.getY() >= this.attacker.getY() ? 1.0D : -1.0D;
                        float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                        double mx = this.attacker.getDeltaMovement().x + dd0 / (double) f * this.speed + this.attacker.getDeltaMovement().x * this.speed;
                        double mz = this.attacker.getDeltaMovement().z + dd1 / (double) f * this.speed + this.attacker.getDeltaMovement().z * this.speed;
                        double my = 0.2D * yy;
                        this.attackTick = Math.max(this.attackTick - 1, 0);
                        this.checkAndPerformAttack(entitylivingbase, d0);
                        if (!this.needAir && entitylivingbase.getY() >= this.attacker.getY() + 1.0D) {
                            my -= 0.2D;
                        }
                        this.attacker.setDeltaMovement(mx, my, mz);

                        if (this.cooldown > 140) {
                            this.cooldown = 0;
                        }
                    }
                }
            }
        }
    }

    protected void checkAndPerformAttack(LivingEntity target, double distance) {
        if (this.attack >= distance && 0 >= this.attackTick) {
            this.attackTick = 20;
            EntityCutomAttack thisA = (EntityCutomAttack) this.attacker;
            thisA.attackEntityAsMobAOE(target);
        }
    }
}


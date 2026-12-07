package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class EntityAIFlightAttack extends Goal {
    private static final EntityPredicate PLAYER_TARGET_PREDICATE = (new EntityPredicate()).allowUnseeable();
    private final EntityParasiteBase parent;
    private int delay;
    private double distance;
    private boolean xRay;
    private int fromF;

    public EntityAIFlightAttack(EntityParasiteBase in, double distance) {
        this.parent = in;
        this.delay = 0;
        this.distance = distance * distance;
    }

    public EntityAIFlightAttack(EntityParasiteBase in, double distance, boolean ignoreSee, int floorS) {
        this(in, distance);
        this.xRay = ignoreSee;
        this.fromF = floorS;
    }

    @Override
    public boolean canUse() {
        return this.parent.getWait() == 0 && this.parent.tickCount % 20 == 0;
    }

    @Override
    public void tick() {
        if (this.parent.getTarget() != null) {
            if (this.parent.getTarget() instanceof EntityParasiteBase) {
                this.parent.setTarget((LivingEntity) null);
                this.delay = 0;
                this.parent.setParasiteStatus(0);
                if (this.parent.getParasiteType() != 61) {
                    this.parent.getMoveControl().setWantedPosition(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 1.0D);
                }
                return;
            }

            if (this.parent.level.getEntity(this.parent.getTarget().getId()) == null) {
                this.parent.setTarget((LivingEntity) null);
                this.delay = 0;
                this.parent.setParasiteStatus(0);
                if (this.parent.getParasiteType() != 61) {
                    this.parent.getMoveControl().setWantedPosition(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 1.0D);
                }
                return;
            }

            LivingEntity target = this.parent.getTarget();
            if (target instanceof PlayerEntity && !this.canAttackPlayer((PlayerEntity) target)) {
                this.parent.setTarget((LivingEntity) null);
                this.delay = 0;
                this.parent.setParasiteStatus(0);
            }

            if (!this.parent.canSee(target)) {
                if (this.xRay) {
                    if (this.parent.level.random.nextInt(5) == 0) {
                        ++this.delay;
                    }
                } else {
                    ++this.delay;
                }
            } else if (target.distanceToSqr(this.parent) >= this.distance) {
                ++this.delay;
            } else {
                this.delay = 0;
            }

            if (this.delay >= 6) {
                this.parent.setTarget((LivingEntity) null);
                this.parent.setParasiteStatus(0);
                this.delay = 0;
                if (this.parent.getParasiteType() != 61) {
                    this.parent.getMoveControl().setWantedPosition(this.parent.getX(), this.parent.getY(), this.parent.getZ(), 1.0D);
                }
            }
        } else {
            this.attackSurr();
        }
    }

    protected void attackSurr() {
        BlockPos posi = this.parent.blockPosition();
        if (this.fromF != 0 && this.parent.level.random.nextInt(this.fromF) == 0) {
            posi = ParasiteEventEntity.getFloor(this.parent.level, posi, 25);
            if (posi == null) {
                posi = this.parent.blockPosition();
            }
        }

        ModifiableAttributeInstance followAttr = this.parent.getAttribute(Attributes.FOLLOW_RANGE);
        double range = followAttr != null ? followAttr.getValue() : 32.0D;
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(posi)).inflate(range);

        for (LivingEntity mob : this.parent.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob != null) {
                if (mob instanceof PlayerEntity) {
                    if (this.canAttackPlayer((PlayerEntity) mob)) {
                        this.parent.setTarget(mob);
                        return;
                    }
                } else if (mob instanceof MobEntity
                        && SRPConfig.mobattacking
                        && !ParasiteEventEntity.checkEntity((MobEntity) mob, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite)
                        && (this.fromF == 0 || !(mob.distanceToSqr(this.parent) > this.distance))
                        && mob != this.parent
                        && this.canTargetEntity(mob)
                        && (this.parent.canSee(mob) || this.xRay)
                        && 1024.0D > mob.distanceToSqr(this.parent)
                        && mob.isAlive()
                        && this.parent.canAttackType(mob.getType())) {
                    this.parent.setTarget(mob);
                    this.parent.setParasiteStatus(1);
                    return;
                }
            }
        }
    }

    private boolean canTargetEntity(LivingEntity in) {
        return !(in instanceof EntityParasiteBase) && !(in instanceof AnimalEntity) && !(in instanceof CreeperEntity) && !(in instanceof WaterMobEntity);
    }

    private boolean canAttackPlayer(PlayerEntity in) {
        return in.abilities.invulnerable ? false : PLAYER_TARGET_PREDICATE.test(this.parent, in);
    }
}


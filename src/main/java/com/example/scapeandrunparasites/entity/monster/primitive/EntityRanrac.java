package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityRanrac extends EntityPPrimitive {
    private static final DataParameter<Integer> TARGET_ENTITY = EntityDataManager.defineId(EntityRanrac.class, DataSerializers.INT);
    private LivingEntity targetedEntity;
    private int pulling;
    private boolean canPull;
    private boolean leapTo;
    private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityRanrac.class, DataSerializers.BYTE);
    private int border;
    private boolean skillpulling;

    public EntityRanrac(EntityType<? extends EntityRanrac> type, World worldIn) {
        super(type, worldIn);
        this.maxUpStep = 1.0F;
        this.canPull = true;
    }

    public EntityRanrac(World worldIn) {
        this(SRPEntities.RANRAC.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 38;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095D));
        this.goalSelector.addGoal(2, new EntityAISkill(this, 10, 300, 7, true, 1));
        this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 8.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
        this.goalSelector.addGoal(2, new EntityAIEvade(this, 55, 10, 4));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.RANRAC_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.RANRAC_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.RANRAC_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.RANRAC_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TARGET_ENTITY, 0);
        this.entityData.define(CLIMBING, (byte) 0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityRanracAdapted(this.level), true, true);
        }

        if (!this.level.isClientSide) {
            if (!this.canPull) {
                --this.pulling;
                if (this.pulling == 0) {
                    this.canPull = true;
                }
            }

            if (this.getTarget() != null) {
                if (!this.getTarget().isAlive()) {
                    this.setTarget((LivingEntity) null);
                    this.setTargetedEntity(0);
                    this.setParasiteStatus(0);
                } else if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) > 36.0D && this.canPull) {
                    ++this.pulling;
                    if (this.pulling > 140) {
                        this.setParasiteStatus(2);
                        this.setTargetedEntity(0);
                        this.canPull = false;
                    }
                } else {
                    if (this.leapTo) {
                        int i = this.random.nextInt(2) == 0 ? 1 : -1;
                        this.xxa = (float) i;
                        double dd0 = this.getTarget().getX() - this.getX();
                        double dd1 = this.getTarget().getZ() - this.getZ();
                        float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                        Vector3d m = this.getDeltaMovement();
                        this.setDeltaMovement(
                                m.x + dd0 / (double) f * 2.77D * 0.8D + m.x * 0.2D,
                                0.2D + (double) this.getBbHeight() * 0.1D,
                                m.z + dd1 / (double) f * 2.77D * 0.8D + m.z * 0.2D
                        );
                        this.getNavigation().stop();
                        this.leapTo = false;
                        this.pulling += 20;
                        this.canPull = false;
                    }

                    this.setParasiteStatus(2);
                    this.setTargetedEntity(0);
                }
            } else {
                this.setParasiteStatus(0);
                this.setTargetedEntity(0);
            }
        }

        if (this.getTargetedEntity() != null && this.distanceToSqr(this.getTargetedEntity()) > 36.0D) {
            LivingEntity target = this.getTargetedEntity();
            target.stopRiding();
            double str = 0.4D;
            Vector3d tm = target.getDeltaMovement();
            double mx = tm.x + (Math.signum(this.getX() - target.getX()) * str - tm.x) * str;
            double mz = tm.z + (Math.signum(this.getZ() - target.getZ()) * str - tm.z) * str;
            double my = tm.y;
            str = 0.012D;
            if (target.getY() > this.getY() + 1.0D) {
                my -= (Math.signum(this.getY() - target.getY()) * str - tm.y) * str;
            } else if (this.getY() > target.getY()) {
                my += (Math.signum(this.getY() - target.getY()) * str - tm.y) * str;
            }
            target.setDeltaMovement(mx, my, mz);
        }

        if (!this.level.isClientSide) {
            this.setBesideClimbableBlock(this.horizontalCollision);
        }
    }

    @Override
    protected void doPush(Entity entityIn) {
        super.doPush(entityIn);
        if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
        }
    }

    public boolean isBesideClimbableBlock() {
        return (this.entityData.get(CLIMBING) & 1) != 0;
    }

    public void setBesideClimbableBlock(boolean climbing) {
        byte b0 = this.entityData.get(CLIMBING);
        if (this.getTarget() != null) {
            if (!this.canSee(this.getTarget())) {
                if (100.0D > this.distanceToSqr(this.getTarget())) {
                    b0 = (byte) (b0 & -2);
                    this.entityData.set(CLIMBING, b0);
                    return;
                }
            } else if (this.getY() > this.getTarget().getY() + 1.0D) {
                b0 = (byte) (b0 & -2);
                this.entityData.set(CLIMBING, b0);
                return;
            }
        }

        if (climbing) {
            b0 = (byte) (b0 | 1);
        } else {
            b0 = (byte) (b0 & -2);
        }
        this.entityData.set(CLIMBING, b0);
    }

    @Override
    public boolean onClimbable() {
        return this.isBesideClimbableBlock();
    }

    @Override
    protected PathNavigator createNavigation(World worldIn) {
        return new PathNavigateClimberStatus(this, worldIn);
    }

    public void setTargetedEntity(int entityId) {
        if (this.canPull || entityId == 0) {
            this.leapTo = entityId != 0;
            this.entityData.set(TARGET_ENTITY, entityId);
        }
    }
    public boolean hasTargetedEntity() {
        return this.canPull && this.entityData.get(TARGET_ENTITY) != 0;
    }
    @Nullable
    public LivingEntity getTargetedEntity() {
        if (!this.hasTargetedEntity()) {
            return null;
        } else if (this.level.isClientSide) {
            if (this.targetedEntity != null) {
                return this.targetedEntity;
            } else {
                Entity entity = this.level.getEntity(this.entityData.get(TARGET_ENTITY));
                if (entity instanceof LivingEntity) {
                    this.targetedEntity = (LivingEntity) entity;
                    return this.targetedEntity;
                } else {
                    return null;
                }
            }
        } else {
            return this.getTarget();
        }
    }
    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (TARGET_ENTITY.equals(key)) {
            this.targetedEntity = null;
        }
    }
    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag) {
            if (entityIn instanceof LivingEntity) {
                switch (this.getSkin()) {
                    case 5:
                        SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
                        break;
                    case 6:
                        SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity) entityIn, 40, 0);
                        break;
                }
            }
            this.canPull = false;
            this.pulling = 80;
        }
        return flag;
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.5F;
    }
    @Override
    public void die(DamageSource cause) {
        if (!this.level.isClientSide) {
            if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
                super.die(cause);
            } else if (1 > ParasiteEventWorld.numberofColonies(this.level) && !this.canChangeVariant) {
                super.die(cause);
            } else {
                ParasiteEventEntity.checkColony(this.level, cause, this);
                ParasiteEventEntity.spawnNext(this, new EntityLesh(this.level), true, false);
            }
        }
    }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityRanracAdapted(this.level), true, true);
        }
    }
    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        boolean flag = super.scaryOrbEffect(in, mobs);
        if (flag) {
            ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.arachnidaOrbEffects, mobs);
        }
        return flag;
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
            switch (this.random.nextInt(3)) {
                case 0:
                    this.setSkin(5);
                    break;
                case 1:
                    this.setSkin(6);
                    break;
                case 2:
                    this.setSkin(7);
                    break;
            }
        }
        return floo;
    }
    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillpulling;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillpulling = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.pullingE();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void pullingE() {
        if (this.onGround && this.canPull) {
            if (this.hasTargetedEntity()) {
                this.skillpulling = true;
                this.border = 0;
            } else {
                this.setParasiteStatus(11);
                this.getNavigation().stop();
                if (this.tickCount % 20 == 0) {
                    ++this.border;
                    if (this.getTarget() == null || !this.canSee(this.getTarget())) {
                        this.skillpulling = true;
                        this.setParasiteStatus(0);
                        this.border = 0;
                    } else {
                        LivingEntity entitylivingbase = this.getTarget();
                        Vector3d vec3d = this.getViewVector(1.0F);
                        double d2 = entitylivingbase.getX() - (this.getX() + vec3d.x);
                        double d3 = entitylivingbase.getBoundingBox().maxY + (double) (entitylivingbase.getBbHeight() + 0.8F) - (0.5D + this.getY() + (double) this.getBbHeight());
                        double d4 = entitylivingbase.getZ() - (this.getZ() + vec3d.z);
                        EntityProjectilePullball ball = new EntityProjectilePullball(this.level, this, d2, d3, d4, (byte) 1);
                        ball.setPos(this.getX() + vec3d.x, this.getY() + (double) this.getEyeHeight() - 0.2D, this.getZ() + vec3d.z);
                        this.level.addFreshEntity(ball);
                        if (this.border > 5) {
                            this.skillpulling = true;
                            this.setParasiteStatus(0);
                            this.border = 0;
                            this.pulling = 60;
                        }
                    }
                }
            }
        } else {
            this.skillpulling = true;
            this.setParasiteStatus(0);
            this.border = 0;
        }
    }
    public void resetPullSkill() {
        this.skillpulling = true;
        this.border = 0;
    }
}

package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackSwell;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import java.util.EnumSet;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityButhol extends EntityParasiteBase implements EntityCanFly {
    private EntityAIFlightLimits flightLimit;
    private int maxY;
    protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityButhol.class, DataSerializers.BYTE);

    public EntityButhol(EntityType<? extends EntityButhol> type, World worldIn) {
        super(type, worldIn);
        this.maxY = SRPAttributes.BUTHOL_MAXY;
        this.flightLimit = new EntityAIFlightLimits(this, this.maxY, true);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate<LivingEntity>) null, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        }

        this.moveControl = new AIMoveControl(this);
        this.setNoGravity(true);
        this.xpReward = SRPAttributes.XP_INFECTED * 2;
        this.goalSelector.removeGoal(this.folow);
        if (this.maxY != 256) {
            this.goalSelector.addGoal(3, this.flightLimit);
        }

        this.fuseTime = 30;
        this.killcount = -10.0D;
        this.type = 31;
    }

    public EntityButhol(World worldIn) {
        this(SRPEntities.BUTHOL.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 11;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(2, new EntityAIAttackSwell(this));
        this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, 32.0D));
        this.goalSelector.addGoal(4, new AIChargeAttack());
        this.goalSelector.addGoal(6, new AIMoveRandom());
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.BUTHOL_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.BUTHOL_ARMOR)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.BUTHOL_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.BUTHOL_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.onGround && !this.level.isClientSide) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
        }
    }

    @Override
    protected void tickDeath() {
        if (this.isOnFire()) {
            super.tickDeath();
        } else {
            this.setSelfeState(1);
            this.dyingBurst(true, 1);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        return false;
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
        return 2.4F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.CARRIER_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.CARRIER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.CARRIER_DEATH.get();
    }

    @Override
    public void move(MoverType type, Vector3d pos) {
        super.move(type, pos);
        this.checkInsideBlocks();
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.lastActiveTime = this.timeSinceIgnited;
            this.dyingBurst(false, 1);
        }
        this.setNoGravity(true);
        super.tick();
    }

    @Override
    protected void selfExplode() {
        boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level, this) && SRPConfigMobs.ButholGriefing;
        ParasiteEventEntity.createExplosion(this.level, this, this.getX(), this.getY(), this.getZ(), 4.0F, flag);
        if (!this.level.isClientSide) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(4.0D);
            if (this.getSkin() == 1) {
                ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
                float dmg = dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F;
                for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                    if (!(mob instanceof EntityParasiteBase)) {
                        mob.hurt(DamageSource.MAGIC, dmg);
                        SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 400, 1);
                     mob.addEffect(new EffectInstance(SRPPotions.VOMIT_E, 400, 0, false, true));
                    }
                }
                this.playSound(SRPSounds.BUTHOL_BOOM.get(), 1.0F, 1.0F);
                this.dead = true;
                this.remove();
                this.spawnLingeringCloud();
            } else {
                for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                    if (!(mob instanceof EntityParasiteBase)) {
                        SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 400, 1);
                     mob.addEffect(new EffectInstance(SRPPotions.VOMIT_E, 400, 0, false, true));
                    }
                }
                this.playSound(SRPSounds.BUTHOL_BOOM.get(), 1.0F, 1.0F);
                this.dead = true;
                this.remove();
                this.spawnLingeringCloud();
               ParasiteSummon.spawnM(this, SRPConfigMobs.butholMobs, 0, false, this.getCustomName());
            }
        }
    }

    private void spawnLingeringCloud() {
        EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
        if (this.getSkin() == 1) {
            entityareaeffectcloud.setRadius(this.orbHeight * 3.5F, 0.5F);
            entityareaeffectcloud.setWaitTime(10);
            entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() / 2);
            entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
            entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 2));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 3600, 2, false, false));
        } else {
            entityareaeffectcloud.setRadius(this.orbHeight * 3.5F, 0.5F);
            entityareaeffectcloud.setWaitTime(10);
            entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() / 2);
            entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
            entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 3600, 0, false, false));
        }
        this.level.addFreshEntity(entityareaeffectcloud);
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
            this.setSkin(1);
        }
        return floo;
    }
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VEX_FLAGS, (byte) 0);
    }
    private boolean getVexFlag(int mask) {
        int i = this.entityData.get(VEX_FLAGS);
        return (i & mask) != 0;
    }
    private void setVexFlag(int mask, boolean value) {
        int i = this.entityData.get(VEX_FLAGS);
        if (value) {
            i |= mask;
        } else {
            i &= ~mask;
        }
        this.entityData.set(VEX_FLAGS, (byte) (i & 255));
    }
    public boolean isCharging() {
        return this.getVexFlag(1);
    }
    public void setCharging(boolean charging) {
        this.setVexFlag(1, charging);
    }
    class AIMoveControl extends MovementController {
        public AIMoveControl(EntityButhol vex) {
            super(vex);
        }
        @Override
        public void tick() {
            if (this.operation == MovementController.Action.MOVE_TO) {
                double d0 = this.wantedX - EntityButhol.this.getX();
                double d1 = this.wantedY - EntityButhol.this.getY();
                double d2 = this.wantedZ - EntityButhol.this.getZ();
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                d3 = (double) MathHelper.sqrt(d3);
                if (EntityButhol.this.getBoundingBox().getSize() > d3) {
                    this.operation = MovementController.Action.WAIT;
                    EntityButhol.this.setDeltaMovement(EntityButhol.this.getDeltaMovement().scale(0.5D));
                } else {
                    EntityButhol.this.setDeltaMovement(EntityButhol.this.getDeltaMovement().add(d0 / d3 * 0.05D * this.speedModifier, d1 / d3 * 0.05D * this.speedModifier, d2 / d3 * 0.05D * this.speedModifier));
                    if (EntityButhol.this.getTarget() == null) {
                        EntityButhol.this.yRot = -((float) MathHelper.atan2(EntityButhol.this.getDeltaMovement().x, EntityButhol.this.getDeltaMovement().z)) * (180.0F / (float) Math.PI);
                        EntityButhol.this.yBodyRot = EntityButhol.this.yRot;
                    } else {
                        double d4 = EntityButhol.this.getTarget().getX() - EntityButhol.this.getX();
                        double d5 = EntityButhol.this.getTarget().getZ() - EntityButhol.this.getZ();
                        EntityButhol.this.yRot = -((float) MathHelper.atan2(d4, d5)) * (180.0F / (float) Math.PI);
                        EntityButhol.this.yBodyRot = EntityButhol.this.yRot;
                    }
                }
            }
        }
    }
    class AIMoveRandom extends Goal {
        public AIMoveRandom() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }
        @Override
        public boolean canUse() {
            return !EntityButhol.this.getMoveControl().hasWanted() && EntityButhol.this.random.nextInt(7) == 0;
        }
        @Override
        public boolean canContinueToUse() {
            return false;
        }
        @Override
        public void tick() {
            BlockPos blockpos = EntityButhol.this.blockPosition();
            for (int i = 0; 3 > i; ++i) {
                BlockPos blockpos1 = blockpos.offset(EntityButhol.this.random.nextInt(15) - 7, EntityButhol.this.random.nextInt(11) - 5, EntityButhol.this.random.nextInt(15) - 7);
                if (EntityButhol.this.level.isEmptyBlock(blockpos1)) {
                    EntityButhol.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 0.25D);
                    if (EntityButhol.this.getTarget() == null) {
                        EntityButhol.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }
    class AIChargeAttack extends Goal {
        public AIChargeAttack() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }
        @Override
        public boolean canUse() {
            if (EntityButhol.this.getTarget() != null && !EntityButhol.this.getMoveControl().hasWanted() && EntityButhol.this.random.nextInt(7) == 0) {
                return EntityButhol.this.distanceToSqr(EntityButhol.this.getTarget()) > 4.0D;
            }
            return false;
        }
        @Override
        public boolean canContinueToUse() {
            return EntityButhol.this.getMoveControl().hasWanted() && EntityButhol.this.isCharging() && EntityButhol.this.getTarget() != null && EntityButhol.this.getTarget().isAlive();
        }
        @Override
        public void start() {
            LivingEntity entitylivingbase = EntityButhol.this.getTarget();
            if (entitylivingbase != null) {
                Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                EntityButhol.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.0D);
                EntityButhol.this.setCharging(true);
            }
        }
        @Override
        public void stop() {
            EntityButhol.this.setCharging(false);
        }
        @Override
        public void tick() {
            LivingEntity entitylivingbase = EntityButhol.this.getTarget();
            if (entitylivingbase != null && entitylivingbase.isAlive()) {
                if (EntityButhol.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
                    EntityButhol.this.doHurtTarget(entitylivingbase);
                    EntityButhol.this.setCharging(false);
                } else {
                    double d0 = EntityButhol.this.distanceToSqr(entitylivingbase);
                    if (9.0D > d0) {
                        Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                        EntityButhol.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.0D);
                    }
                }
            }
        }
    }
}
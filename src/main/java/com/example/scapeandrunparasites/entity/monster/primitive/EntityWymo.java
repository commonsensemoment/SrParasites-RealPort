package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityWymo extends EntityPPrimitive implements EntityCutomAttack {
    private boolean open;
    private float buried;
    private int buriedC;
    private static final DataParameter<Boolean> UP = EntityDataManager.defineId(EntityWymo.class, DataSerializers.BOOLEAN);
    private float attackTimer;
    private boolean up;
    private float currentHeight = 0.25F;

    public EntityWymo(EntityType<? extends EntityWymo> type, World worldIn) {
        super(type, worldIn);
        this.goalSelector.removeGoal(this.folow);
        this.setPathfindingMalus(PathNodeType.WATER, -1.0F);
        this.canModRender = 0;
        this.buried = 4.6F;
        this.maxUpStep = 1.0F;
    }

    public EntityWymo(World worldIn) {
        this(SRPEntities.WYMO.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 37;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3D, false, 0.0D, 3.5D, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(UP, false);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(0.9F, this.currentHeight);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.WYMO_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.WYMO_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.WYMO_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.WYMO_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    public void aiStep() {
        if (this.isNoAi()) {
            this.setParasiteStatus(3);
            this.setBurrowed(true);
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.setBaseValue(0.0D);
            this.buriedC = 80;
            if (this.buriedC > 0) {
                --this.buriedC;
            }
            if (this.up) {
                this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
                if (this.attackTimer > 1.0F) {
                    this.up = false;
                }
            } else {
                this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
            }
            this.checkBurrowed();
        } else {
            super.aiStep();
            if (this.buriedC > 0) {
                --this.buriedC;
            }
            if (this.up) {
                this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
                if (this.attackTimer > 1.0F) {
                    this.up = false;
                }
            } else {
                this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
            }

            this.checkBurrowed();
            this.checkSpeed();
            this.teleportByGround();
            if (!this.getBurrowed() && (this.getX() != this.xo || this.getZ() != this.zo)) {
                this.spawnGroundParticles();
            }
        }
    }

    private void checkBurrowed() {
        if (this.getBurrowed()) {
            if (3.0F > this.currentHeight) {
                this.currentHeight += 0.13F;
                this.refreshDimensions();
            }

            if (this.buried >= 0.0F) {
                this.buried -= 0.18F;
                this.spawnGroundParticles();
                this.open = false;
            } else {
                this.open = true;
            }
        } else {
            if (this.currentHeight > 0.25F) {
                this.currentHeight -= 0.15F;
                this.refreshDimensions();
            }

            if (4.6F > this.buried) {
                this.buried += 0.18F;
                this.spawnGroundParticles();
                this.open = false;
            }
        }
    }

    private void checkSpeed() {
        if (!this.level.isClientSide) {
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (this.getTarget() != null) {
                if (1.0D >= this.distanceToSqr(this.getTarget())) {
                    this.setParasiteStatus(3);
                    this.setBurrowed(true);
                    if (speed != null) speed.setBaseValue(0.0D);
                    this.buriedC = 40;
                } else if (0 >= this.buriedC) {
                    this.setParasiteStatus(0);
                    this.setBurrowed(false);
                    if (speed != null) speed.setBaseValue(0.26D);
                }
            } else if (this.getBurrowed() && 0 >= this.buriedC) {
                this.setParasiteStatus(0);
                this.setBurrowed(false);
                if (speed != null) speed.setBaseValue(0.26D);
            }
        }
    }

    private void spawnGroundParticles() {
        BlockState state = this.level.getBlockState(this.blockPosition().below());
        if (state.getBlock() != Blocks.AIR) {
            for (int i = 0; 15 > i; ++i) {
                this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, state), this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 3.0F) - (double) this.getBbWidth(), this.getY(), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 3.0F) - (double) this.getBbWidth(), this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
            }
        }
    }

    private void teleportByGround() {
        if (this.srpTicks == 10 && !this.getBurrowed() && this.random.nextInt(3) == 0 && 0.25F >= this.currentHeight) {
            LivingEntity target = this.getTarget();
            if (target != null && target.distanceToSqr(this) > 49.0D && ParasiteEventEntity.teleportDigging(this, 10.0F, target.blockPosition(), 4, 1)) {
                this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 10, 30, false, false));
            }
        }
    }

    @Override
    public void push(double x, double y, double z) {
        if (this.getBurrowed()) {
            super.push(x, y, z);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) {
            return false;
        } else if (source == DamageSource.IN_WALL) {
            return false;
        } else if (source == DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, amount);
        } else if (!this.getBurrowed() && 1.0F > this.currentHeight) {
            if (source == DamageSource.DROWN) {
                return false;
            } else {
                return source.getEntity() == null ? super.hurt(source, amount) : false;
            }
        } else {
            return super.hurt(source, amount);
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        if (this.getBurrowed() && !(1.0F > this.currentHeight)) {
            boolean flag = super.doHurtTarget(entityIn);
            if (flag) {
                this.buriedC += 40;
            }
            return flag;
        } else if (entityIn == null) {
            return false;
        } else if (this.distanceToSqr(entityIn) > 4.0D) {
            return false;
        } else {
            this.setParasiteStatus(3);
            this.setBurrowed(true);
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.setBaseValue(0.0D);
            this.buriedC = 40;
            return false;
        }
    }

    @Override
    public boolean attackEntityAsMobAOE(Entity entityIn) {
        if (this.borderOrb != 0) {
            return false;
        } else {
            this.up = true;
            this.attackTimer = 0.0F;
            boolean flag = false;
            this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(1.5D);
            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                if (mob instanceof EntityParasiteBase) {
                    if (this.getTarget() == mob) {
                        this.setTarget((LivingEntity) null);
                        return false;
                    }
                } else if (mob != this && this.canSee(mob) && this.doHurtTarget(mob)) {
                    flag = true;
                }
            }
            return flag;
        }
    }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return sizeIn.height;
    }
    public boolean getBurrowed() {
        return this.entityData.get(UP);
    }
    public void setBurrowed(boolean in) {
        this.entityData.set(UP, in);
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return SRPSounds.MOBSILENCE.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.MOBSILENCE.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.MOBSILENCE.get();
    }
    @OnlyIn(Dist.CLIENT)
    public float getBurrowTimer() {
        return this.buried;
    }
    @OnlyIn(Dist.CLIENT)
    public boolean getOpen() {
        return this.open;
    }
    @OnlyIn(Dist.CLIENT)
    public float getAttackTimer() {
        return this.attackTimer;
    }
}

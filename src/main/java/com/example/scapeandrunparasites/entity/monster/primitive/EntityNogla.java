package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityNogla extends EntityPPrimitive {
    private int attacking;
    private double targetX;
    private double targetY;
    private double targetZ;
    private boolean skillCharge;

    public EntityNogla(EntityType<? extends EntityNogla> type, World worldIn) {
        super(type, worldIn);
        this.maxUpStep = 1.0F;
        this.skillCharge = false;
    }

    public EntityNogla(World worldIn) {
        this(SRPEntities.NOGLA.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 10;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095D));
        this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 8.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 32, 8, true, 1));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
        this.goalSelector.addGoal(2, new EntityAIEvade(this, 55, 10, 4));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.NOGLA_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.NOGLA_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.31234D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.NOGLA_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.NOGLA_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityNoglaAdapted(this.level), true, true);
        }
    }

    @Override
    protected void doPush(Entity entityIn) {
        super.doPush(entityIn);
        if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 2.4F;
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
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity) {
            ((LivingEntity) entityIn).addEffect(new EffectInstance(Effects.POISON, 100));
            switch (this.getSkin()) {
                case 5:
                    SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
                    break;
                case 6:
                    SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity) entityIn, 40, 0);
                    break;
            }
        }
        return flag;
    }

    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityNoglaAdapted(this.level), true, true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.NOGLA_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.NOGLA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.NOGLA_DEATH.get();
    }

    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        boolean flag = super.scaryOrbEffect(in, mobs);
        if (flag) {
            ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.noglaOrbEffects, mobs);
        }
        return flag;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
            switch (this.random.nextInt(4)) {
                case 0:
                    this.setSkin(5);
                    break;
                case 1:
                    this.setSkin(6);
                    break;
                case 2:
                    this.setSkin(1);
                    ModifiableAttributeInstance hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
                    ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
                    if (hpAttr != null) {
                        hpAttr.setBaseValue(SRPAttributes.NOGLA_HEALTH * 0.5D);
                        this.setHealth((float) hpAttr.getBaseValue());
                    }
                    if (dmgAttr != null) {
                        dmgAttr.setBaseValue(SRPAttributes.NOGLA_ATTACK_DAMAGE * 1.5D);
                    }
                    break;
                case 3:
                    this.setSkin(7);
                    break;
            }
        }
        return floo;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 100) {
            for (int i = 0; 1 >= i; ++i) {
                this.spawnParticles(ParticleTypes.FLAME);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillCharge;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillCharge = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.charge();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void charge() {
        ++this.attacking;
        this.miniCapA = true;
        if (20 > this.attacking) {
            this.level.broadcastEntityEvent(this, (byte) 100);
            if (this.attacking == 2) {
                float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
                this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
            }
            LivingEntity entitylivingbase = this.getTarget();
            if (entitylivingbase == null || !this.onGround || this.isInWater() || (entitylivingbase.getY() > this.getY() && entitylivingbase.isOnGround()) || !entitylivingbase.isAlive()) {
                this.skillCharge = true;
                this.attacking = 0;
                this.miniCapA = false;
                this.setParasiteStatus(0);
                return;
            }
            if (19 >= this.attacking) {
                double dis = (double) this.distanceTo(entitylivingbase);
                this.setParasiteStatus(3);
                this.getNavigation().stop();
                this.targetX = this.getX() + 15.0D * (entitylivingbase.getX() - this.getX()) / dis;
                this.targetY = this.getY() + 15.0D * (entitylivingbase.getY() - this.getY()) / dis;
                this.targetZ = this.getZ() + 15.0D * (entitylivingbase.getZ() - this.getZ()) / dis;
            }
        }
        if (this.attacking == 20) {
            this.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, 2.5D);
        }
        if (this.attacking >= 20) {
            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0D, 0.0D, 2.0D))) {
                if (mob != this && !(mob instanceof EntityParasiteBase)) {
                    float f = (float) MathHelper.atan2(mob.getZ() - this.getZ(), mob.getX() - this.getX());
                    EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), f, this, 1.0F, false, 0.5F);
                    this.level.addFreshEntity(damage);
                }
            }
        }
        this.skillBreakBlocks();
        if (!this.onGround) {
            this.setDeltaMovement(this.getDeltaMovement().x * 0.7D, this.getDeltaMovement().y, this.getDeltaMovement().z * 0.7D);
        }
        if (this.attacking >= 60 && this.getX() == this.xo && this.getZ() == this.zo) {
            this.attacking = 0;
            this.miniCapA = false;
            this.skillCharge = true;
            this.setParasiteStatus(2);
        }
    }
}
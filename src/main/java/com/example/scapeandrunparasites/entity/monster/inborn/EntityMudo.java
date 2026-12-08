package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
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
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.ClimberPathNavigator;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityMudo extends EntityParasiteBase {
    private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityMudo.class, DataSerializers.BYTE);

    public EntityMudo(EntityType<? extends MonsterEntity> type, World worldIn) {
        super(type, worldIn);
        this.type = 5;
        this.MiniDamage = SRPConfigMobs.mudoMinDamage;
        this.xpReward = SRPAttributes.XP_LiTTLE;
    }

    public EntityMudo(World worldIn) {
        this(SRPEntities.RUPTER.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 12;
    }

    @Override
    public void applyBonuses(int colony, int node, byte phase) {
        super.applyBonuses(colony, node, phase);
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));

        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, true, false,
                    entity -> !(entity instanceof WaterMobEntity)
                            && !(entity instanceof AnimalEntity)
                            && !(entity instanceof VillagerEntity)
                            && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite)));
        }

        if (SRPConfigSystems.useEvolution) {
            if (phase >= SRPConfigSystems.evolutionMudoAttack) {
                if (phase >= SRPConfigSystems.evolutionAssimilatedDehiding) {
                    this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                            entity -> !(entity instanceof MonsterEntity)
                                    && !(entity instanceof WaterMobEntity)
                                    && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite)));
                } else {
                    this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                            entity -> !entity.hasEffect(SRPPotions.COTH_E.get())
                                    && !(entity instanceof MonsterEntity)
                                    && !(entity instanceof WaterMobEntity)
                                    && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite)));
                }
            } else {
                this.goalSelector.addGoal(2, new EntityAIMudoInfest(this));
                this.goalSelector.addGoal(5, new AvoidEntityGoal<LivingEntity>(this, LivingEntity.class,
                        entity -> !(entity instanceof WaterMobEntity)
                                && !(entity instanceof EntityParasiteBase)
                                && !(entity instanceof AnimalEntity)
                                && !(entity instanceof VillagerEntity),
                        8.0F, 1.3D, 1.3D, net.minecraft.util.EntityPredicates.NO_CREATIVE_OR_SPECTATOR::test));
            }
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.setskillLeapValues(0.7F, 2.5D, 0);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.3D, false));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));

        if (SRPConfigMobs.mudoAnimalAttacking && !SRPConfigSystems.useEvolution) {
            this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AnimalEntity.class, true));
        }
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.MUDO_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.MUDO_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.MUDO_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.MUDO_KD_RESISTANCE)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.srpTicks == 10 && !this.level.isClientSide
                && this.killcount >= (double) SRPConfigMobs.mudoTunnelValue
                && SRPConfigMobs.mudoTunnelPhase > this.phaseCreated
                && this.random.nextInt(30) == 0) {
            if (this.getTarget() != null) return;

            BlockPos pos = this.blockPosition();
            BlockState below = this.level.getBlockState(pos.below());
            if (this.level.getBlockState(pos).isAir() && below.getMaterial().isSolid()) {
                this.level.setBlock(pos, SRPBlocks.buglin.get().defaultBlockState(), 3);
                this.killcount -= (double) SRPConfigMobs.mudoTunnelValue;
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity) {
            LivingEntity living = (LivingEntity) entityIn;
            switch (this.getSkin()) {
                case 5:
                    SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), living, 100, 0);
                    break;
                case 6:
                    SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), living, 100, 0);
                    break;
            }
            living.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 1));
            if (!living.hasEffect(SRPPotions.COTH_E.get())) {
                living.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
            }
        }
        return flag;
    }

    @Override
    public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
        if (this.killcount >= 0.0D) {
            ++this.killcount;
        }
        if (SRPConfigSystems.useEvolution) {
            SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueKill, true, this.level, true);
        }
        if (!entityLivingIn.hasEffect(SRPPotions.COTH_E.get())) {
            entityLivingIn.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
        }
        ParasiteEventEntity.convertEntity(entityLivingIn, entityLivingIn.getPersistentData(), true, SRPConfigSystems.COTHVictimParasite);
        this.addEffect(new EffectInstance(Effects.REGENERATION, 80, 0, false, false));
        this.setWait(10);
        if (!this.level.isClientSide && this.killcount > (double) SRPConfigMobs.mudoMangler && !this.dead && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityNuuh(this.level), true, false);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 60.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    @Override
    public double getMyRidingOffset() {
        return (double) (this.getBbHeight() * 0.5F);
    }
    @Override
    protected PathNavigator createNavigation(World worldIn) {
        return new ClimberPathNavigator(this, worldIn);
    }
    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
            this.setBesideClimbableBlock(this.horizontalCollision);
            if (this.srpTicks == 10 && this.killcount > (double) SRPConfigMobs.mudoMangler && ParasiteEventEntity.canSpawnNext) {
                ParasiteEventEntity.spawnNext(this, new EntityNuuh(this.level), true, true);
            }
        }
    }
    @Override
    protected void doPush(Entity entityIn) {
        super.doPush(entityIn);
        if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 100, 0);
        }
    }
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CLIMBING, (byte) 0);
    }
    @Override
    public boolean onClimbable() {
        return this.isBesideClimbableBlock();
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
        b0 = climbing ? (byte) (b0 | 1) : (byte) (b0 & -2);
        this.entityData.set(CLIMBING, b0);
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 0.8F;
    }
    @Override
    public void die(DamageSource cause) {
        if (!this.level.isClientSide) {
            if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
                super.die(cause);
            } else if ((1 > ParasiteEventWorld.numberofColonies(this.level) || !SRPConfigMobs.lodoEnabled) && !this.canChangeVariant) {
                super.die(cause);
            } else {
                ParasiteEventEntity.spawnNext(this, new EntityLodo(this.level), true, false);
                super.die(cause);
            }
        }
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
            this.setSkin(this.random.nextInt(2) == 0 ? 5 : 6);
        }
        return floo;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.MUDO_GROWL.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.MUDO_HURT.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.MUDO_DEATH.get();
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SRPSounds.SMALL_STEPS.get(), this.getSoundVolume(), this.getVoicePitch());
    }
    static class EntityAIMudoInfest extends Goal {
        private final EntityMudo parent;
        private int count;
        public EntityAIMudoInfest(EntityMudo animal) {
            this.parent = animal;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }
        @Override
        public boolean canUse() {
            ++this.count;
            if (this.count >= 20) {
                this.count = 0;
                return this.parent.getTarget() == null;
            }
            return false;
        }
        @Override
        public void tick() {
            AxisAlignedBB box = this.parent.getBoundingBox().inflate(10.0D, 2.0D, 10.0D);
            for (LivingEntity mob : this.parent.level.getEntitiesOfClass(LivingEntity.class, box)) {
                if ((mob instanceof AnimalEntity || mob instanceof VillagerEntity)
                        && !mob.hasEffect(SRPPotions.COTH_E.get())
                        && this.parent.canSee(mob)
                        && this.parent.getNavigation().moveTo(mob, 1.3D)
                        && 9.0D > this.parent.distanceToSqr(mob)) {
                    this.spawnLingeringCloud();
                    this.parent.playSound(SRPSounds.MUDO_CLOUD.get(), 2.0F, 1.0F);
                }
            }
        }
        private void spawnLingeringCloud() {
            AreaEffectCloudEntity cloud = new AreaEffectCloudEntity(this.parent.level, this.parent.getX(), this.parent.getY(), this.parent.getZ());
            cloud.setRadius(this.parent.getBbWidth() * 3.0F);
            cloud.setRadiusOnUse(-0.5F);
            cloud.setWaitTime(10);
            cloud.setDuration(cloud.getDuration() * 2);
            cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
            cloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 1, false, false));
            this.parent.level.addFreshEntity(cloud);
        }
    }
}
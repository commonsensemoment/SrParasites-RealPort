package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvadeDash;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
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
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityNuuh extends EntityPMalleable {
    private static final DataParameter<Byte> DATA_FLAGS_ID = EntityDataManager.defineId(EntityNuuh.class, DataSerializers.BYTE);

   public EntityNuuh(EntityType<? extends EntityNuuh> type, World worldIn) {
      super(type, worldIn);
      this.borderOrb = -1;
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      }

      this.xpReward = SRPAttributes.XP_PURE;
      this.type = 51;
      this.foodSteal = SRPConfig.pureFoodSteal;
      this.pointCap = SRPConfig.purePointCap;
      this.pointReduction = SRPConfig.purePointRed;
      this.chanceLearn = SRPConfig.pureChanceLe;
      this.chanceLearnFire = SRPConfig.pureChanceLeFire;
      this.DamageTypeCap = SRPConfig.purePointDamCap;
      this.MiniDamage = SRPConfigMobs.nuuhMinDamage;
      this.regen = SRPConfig.pureRegen * SRPConfig.globalHealthMultiplier;
      this.oneMindDeathValue = SRPConfig.pureOneMindDeathV;
      this.regenEff = 3;
      this.adaptationCap = 0.95F;
      this.attackSpeedT = 6;
   }

    public EntityNuuh(World worldIn) {
        this(SRPEntities.NUUH.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 76;
    }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      LivingEntity src = source.getEntity() instanceof LivingEntity ? (LivingEntity)source.getEntity() : null;
      boolean took = super.hurt(source, amount);
      if (this.level.isClientSide) {
         return took;
      } else {
         if (src instanceof PlayerEntity && this.isAlive()) {
            PlayerEntity player = (PlayerEntity)src;
            this.setLastHurtByMob(player);
            this.setTarget(player);
         }

         return took;
      }
   }

   public void aiStep() {
      super.aiStep();
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 20, 100, 5, true, 14));
      this.setskillLeapValues(0.8F, (double)2.0F, 0);
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
      this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new EntityAIEvadeDash(this, 10, 2, 1, (double)1.0F, 15));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.NUUH_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.NUUH_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.37D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.NUUH_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.NUUH_KD_RESISTANCE)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

   public boolean doHurtTarget(@Nonnull Entity target) {
      return super.doHurtTarget(target);
   }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 200.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    @Override
    public double getPassengersRidingOffset() {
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
        this.entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override
    public boolean onClimbable() {
        return this.isBesideClimbableBlock();
    }

    public boolean isBesideClimbableBlock() {
        return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
    }

    public void setBesideClimbableBlock(boolean climbing) {
        byte b0 = this.entityData.get(DATA_FLAGS_ID);
        if (this.getTarget() != null) {
            if (!this.canSee(this.getTarget())) {
                if (100.0D > this.distanceToSqr(this.getTarget())) {
                    b0 = (byte) (b0 & -2);
                    this.entityData.set(DATA_FLAGS_ID, b0);
                    return;
                }
            } else if (this.getY() > this.getTarget().getY() + 1.0D) {
                b0 = (byte) (b0 & -2);
                this.entityData.set(DATA_FLAGS_ID, b0);
                return;
            }
        }

        if (climbing) {
            b0 = (byte) (b0 | 1);
        } else {
            b0 = (byte) (b0 & -2);
        }
        this.entityData.set(DATA_FLAGS_ID, b0);
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
        return 0.9F;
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
                ParasiteEventEntity.spawnNext(this, new EntityMudo(this.level), true, false);
            }
        }
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
            switch (this.random.nextInt(2)) {
                case 0:
                    this.setSkin(5);
                    break;
                case 1:
                    this.setSkin(6);
                    break;
            }
        }
        return floo;
    }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.NUUH_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.NUUH_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.NUUH_DEATH.get();
   }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
    }
    protected SoundEvent getStepSound() {
        return SRPSounds.SMALL_STEPS.get();
    }
}
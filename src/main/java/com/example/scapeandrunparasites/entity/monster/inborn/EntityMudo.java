package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAvoidEntityStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAvoidOrAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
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
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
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

   public EntityMudo(EntityType<? extends EntityMudo> type, World worldIn) {
      super(type, worldIn);
      this.type = 5;
      this.MiniDamage = SRPConfigMobs.mudoMinDamage;
      this.xpReward = SRPAttributes.XP_LiTTLE;
      this.attackSpeedT = 10;
   }

    public EntityMudo(World worldIn) {
        this(SRPEntities.RUPTER.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 12;
    }

   public void applyBonuses(SRPSaveData sabe, World world) {
      super.applyBonuses(sabe, world);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      }

      if (SRPConfigSystems.useEvolution) {
         byte phase = sabe.getEvolutionPhase(SRPSaveData.getDimId(world));
         if (phase >= SRPConfigSystems.evolutionMudoAttack) {
            if (phase >= SRPConfigSystems.evolutionAssimilatedDehiding) {
               this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 10, true, false, new Predicate<MobEntity>() {
                  public boolean apply(@Nullable MobEntity entity) {
                     return !(entity instanceof MonsterEntity) && !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                  }
               }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
            } else {
               this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 10, true, false, new Predicate<MobEntity>() {
                  public boolean apply(@Nullable MobEntity entity) {
                     return !entity.hasEffect(SRPPotions.COTH_E.get()) && !(entity instanceof MonsterEntity) && !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                  }
               }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
            }
         } else {
            this.goalSelector.addGoal(2, new EntityAIMudoInfest(this, (double)1.0F));
            this.goalSelector.addGoal(4, new EntityAIAvoidOrAttack(this, 0.0F, 10, 2));
            this.goalSelector.addGoal(5, new EntityAIAvoidEntityStatus(this, MobEntity.class, new Predicate<MobEntity>() {
               public boolean apply(@Nullable MobEntity entity) {
                  return !(entity instanceof WaterMobEntity) && !(entity instanceof EntityParasiteBase) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity);
               }
            }, 8.0F, 1.3));
         }
      }

   }

   public void applyGene(boolean[] kool, float[] goon) {
   }

   public void setTarget(LivingEntity entitylivingbaseIn) {
      super.setTarget(entitylivingbaseIn);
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
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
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

   public int getMaxManualVariants() {
      return 8;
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
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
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
         data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueKill, true, this.level, true, 37);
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

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      if (!this.level.isClientSide) {
         this.rollTextureVariantWeighted();
      }

      return floo;
   }

   private void rollTextureVariantWeighted() {
      float r = this.random.nextFloat();
      if (!(this.random.nextDouble() < SRPConfig.variantChance) && this.phaseCreated < SRPConfigSystems.evolutionParasiteAlwaysVariant && !this.canChangeVariant) {
         if (r < 2.0E-4F) {
            this.setSkin(2);
         } else if (r < 0.05F) {
            this.setSkin(7);
         } else if (r < 0.15F) {
            this.setSkin(1);
         } else if (r < 0.25F) {
            this.setSkin(4);
         } else if (r < 0.4F) {
            this.setSkin(3);
         }
      } else {
         switch (this.random.nextInt(2)) {
            case 0:
               this.setSkin(5);
               break;
            case 1:
               this.setSkin(6);
         }
      }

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

      public EntityAIMudoInfest(EntityMudo animal, double speedIn) {
         this.parent = animal;
         this.count = 0;
         this.setFlags(3);
      }

      public boolean canUse() {
         ++this.count;
         if (this.count >= 20) {
            boolean tar = this.parent.getTarget() == null;
            boolean nav = this.parent.getNavigation().isDone();
            String na = "";
            if (!tar) {
               na = this.parent.getTarget().getString();
            }

            this.count = 0;
            return this.parent.getTarget() == null && this.parent.getNavigation().isDone();
         } else {
            return false;
         }
      }

      public void tick() {
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + (double)1.0F, this.parent.getY() + (double)1.0F, this.parent.getZ() + (double)1.0F)).inflate((double)12.0F, (double)3.0F, (double)12.0F);

         for(LivingEntity mob : this.parent.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob != this.parent && !(mob instanceof MonsterEntity)) {
               if (!mob.hasEffect(SRPPotions.COTH_E.get()) && this.parent.canSee(mob) && this.parent.getNavigation().moveTo(mob, 1.3) && this.parent.distanceToSqr(mob) < (double)9.0F) {
                  this.spawnLingeringCloud();
                  this.parent.playSound(SRPSounds.MUDO_CLOUD.get(), 2.0F, 1.0F);
               }

               if (!this.parent.getNavigation().isDone()) {
                  return;
               }
            }
         }

      }

      private void spawnLingeringCloud() {
         AreaEffectCloudEntity entityareaeffectcloud = new AreaEffectCloudEntity(this.parent.level, this.parent.getX(), this.parent.getY(), this.parent.getZ());
         entityareaeffectcloud.setRadius(this.parent.orbHeight * 4.0F);
         entityareaeffectcloud.setRadiusOnUse(-0.5F);
         entityareaeffectcloud.setWaitTime(10);
         entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() * 2);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 1, false, false));
         this.parent.level.addFreshEntity(entityareaeffectcloud);
      }
   }
}
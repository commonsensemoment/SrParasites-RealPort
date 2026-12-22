package com.example.scapeandrunparasites.entity.monster.infected.head;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAvoidEntityStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAvoidOrAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfVillager;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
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
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityInfVillagerHead extends EntityPInfected {
   public EntityInfVillagerHead(EntityType<? extends EntityInfVillagerHead> type, World worldIn) {
      super(type, worldIn);
      this.killcount = (double)-10.0F;
      this.attackSpeedT = 15;
   }

   public EntityInfVillagerHead(World worldIn) {
      this(SRPEntities.INF_VILLAGER_HEAD.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 32;
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.infvillagerCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 40, 100, 3, true, 14));
      this.setskillLeapValues(0.7F, (double)2.5F, 0);
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
      this.goalSelector.addGoal(4, new EntityAIAvoidOrAttack(this, 0.5F, 10, 2));
      this.goalSelector.addGoal(5, new EntityAIAvoidEntityStatus(this, LivingEntity.class, new Predicate<LivingEntity>() {
         public boolean apply(@Nullable LivingEntity e) {
            return !(e instanceof WaterMobEntity) && !(e instanceof CreeperEntity) && !(e instanceof EntityParasiteBase) && !(e instanceof AnimalEntity);
         }
      }, 8.0F, 1.3));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, EntityInhooM.class, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.INFVILLAGER_HEADHEALTH)
              .add(Attributes.MOVEMENT_SPEED, 0.3D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFVILLAGER_HEADDAMAGE);
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.7F;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (entityIn instanceof EntityInhooM && entityIn.isAlive() && this.isAlive()) {
         ParasiteEventEntity.spawnNext(this, new EntityInfVillager(this.level), true, false);
         ((EntityParasiteBase)entityIn).particleStatus((byte)7);
         entityIn.remove();
         return true;
      } else {
         return super.doHurtTarget(entityIn);
      }
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && SRPConfigSystems.disloGiveBodies && this.isAlive() && this.srpTicks == 10 && SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 20) >= 1) {
         ParasiteEventEntity.spawnNext(this, new EntityInfVillager(this.level), true, false);
      }
   }

   @Override
   public boolean canAttackType(EntityType<?> cls) {
      if (cls != EntityType.PLAYER) {
         ResourceLocation loc = cls.getRegistryName();
         if (loc == null) {
            return true;
         }
         String name = loc.toString();
         if (name.contains("srparasites") && cls != SRPEntities.INHOO_M.get()) {
            return false;
         } else {
            return !SRPConfig.mobAttackingFull || !ParasiteEventEntity.checkName(name, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
         }
      } else {
         return true;
      }
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return super.causeFallDamage(distance, damageMultiplier * 0.3F);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDHEAD_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INFECTEDHEAD_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.INFECTEDHEAD_DEATH.get();
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.SMALL_STEPS.get();
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
      if (this.level.random.nextInt(3) == 0) {
         this.setSkin(1);
      }
      return floo;
   }
}

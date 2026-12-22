package com.example.scapeandrunparasites.entity.monster.focused;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanClimb;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFocused;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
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
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityShycoFocused extends EntityPFocused implements EntityCutomAttack, EntityBodyParts, EntityCanClimb {
   private float attackTimer;
   private boolean up;
   private double extraDamage;
   private double currentDamage;
   private double hpLeft;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityShycoFocused.class, DataSerializers.BYTE);

   public EntityShycoFocused(EntityType<? extends EntityShycoFocused> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.extraDamage = this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue();
   }

   public EntityShycoFocused(World worldIn) {
      this(SRPEntities.SHYCO_FOCUSED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 83;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, (double)8.0F, (double)4.0F));
      this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 3, 32));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 25, 10, (double)4.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.SHYCO_HEALTH + SRPAttributes.SHYCO_A_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.SHYCO_ARMOR + SRPAttributes.SHYCO_A_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.3D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.SHYCO_KD_RESISTANCE + SRPAttributes.SHYCO_A_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.SHYCO_ATTACK_DAMAGE + SRPAttributes.SHYCO_A_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   public void aiStep() {
      super.aiStep();
      if (this.random.nextDouble() < this.hpLeft && this.level.isClientSide) {
         this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 106, 0);
      }

      if (this.up) {
         this.attackTimer = (float)((double)this.attackTimer + 0.2);
         if ((double)this.attackTimer > 1.2) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float)((double)this.attackTimer - 0.1);
      }

      if (!this.level.isClientSide) {
         this.setBesideClimbableBlock(this.horizontalCollision);
      }

   }

   @Override
   public byte climbStatus() {
      return this.entityData.get(CLIMBING);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CLIMBING, (byte) 0);
   }

   public boolean isBesideClimbableBlock() {
      return (this.entityData.get(CLIMBING) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean climbing) {
      byte b0 = this.entityData.get(CLIMBING);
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

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag) {
         this.currentDamage = this.extraDamage * ((double)1.0F - (double)(this.getHealth() / this.getMaxHealth()) * SRPAttributes.SHYCO_A_I_DAMAGE);
      }

      this.hpLeft = (double)(1.0F - this.getHealth() / this.getMaxHealth());
      return flag;
   }

   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.level.isClientSide) {
         return false;
      } else {
         boolean flag = this.hurt(source, amount);
         return !flag ? false : flag;
      }
   }

   @Override
   public void setBodyPartDead(int id) {
         this.leftTendril.remove();
                 remove();
      }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
         entityIn.hurt(DamageSource.mobAttack(this), (float)this.currentDamage);
      }

      this.hpLeft = (double)(1.0F - this.getHealth() / this.getMaxHealth());
      return flag;
   }
   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 3.3F;
   }
   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ASHYCO_GROWL.get();
   }
   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.ASHYCO_HURT.get();
   }
   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ASHYCO_DEATH.get();
   }
   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
      }
      return flag;
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
   }

   public void remove() {
      super.remove();
   }
   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      this.up = true;
      this.attackTimer = 0.0F;
      this.level.broadcastEntityEvent(this, (byte) 12);
      boolean flag = false;
      this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(3.0D);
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
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.level.random.nextInt(3) == 0) {
         this.setSkin(1);
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue((SRPAttributes.SHYCO_HEALTH + SRPAttributes.SHYCO_A_HEALTH) * 0.5D);
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue((SRPAttributes.SHYCO_ATTACK_DAMAGE + SRPAttributes.SHYCO_A_ATTACK_DAMAGE) * 2.0D);
         this.setHealth((float) this.getAttribute(Attributes.MAX_HEALTH).getBaseValue());
      }
      return floo;
   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
   }
   @OnlyIn(Dist.CLIENT)
   public float getAttackTimer() {
      return this.attackTimer;
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 12) {
         this.up = true;
         this.attackTimer = 0.0F;
      } else {
         super.handleEntityEvent(id);
      }

   }

   protected EntityPCosmical getThis() {
      return new EntityShycoFocused(this.level);
   }
}
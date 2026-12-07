package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvadeDash;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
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
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityFlog extends EntityPPure implements EntityCutomAttack {
   private float attackTimer;
   private boolean up;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityFlog.class, DataSerializers.BYTE);

   public EntityFlog(EntityType<? extends EntityFlog> type, World worldIn) {
      super(type, worldIn);
      this.borderOrb = -1;
      this.totalP = 0;
      this.adaptationCap = 0.95F;
      this.foodSteal = (float)((double)this.foodSteal * 0.3D);
   }

   public EntityFlog(World worldIn) {
      this(SRPEntities.FLOG.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 60;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12D));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.5D, false, 0.0D, 3.0D));
      this.setskillLeapValues(1.1F, 3.5D, 0);
      this.goalSelector.addGoal(0, new EntityAISkill(this, 40, 100, 10, true, 14));
      this.goalSelector.addGoal(2, new EntityAIEvadeDash(this, 20, 2, 4, 1.5D, 15));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.FLOG_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.FLOG_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.274172325D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.FLOG_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.FLOG_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float)((double)this.attackTimer + 0.2D);
         if ((double)this.attackTimer > 1.5D) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float)((double)this.attackTimer - 0.1D);
      }

      if (!this.level.isClientSide) {
         this.setBesideClimbableBlock(this.horizontalCollision);
      }
   }

   @Override
   protected void doPush(Entity entityIn) {
      super.doPush(entityIn);
      if (!this.level.isClientSide) {
         if (entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 40, 0);
         }
      }
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      this.up = true;
      this.attackTimer = 0.0F;
      this.level.broadcastEntityEvent(this, (byte)12);
      boolean flag = false;
      this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(2.0D);

      for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
         if (mob instanceof EntityParasiteBase) {
            if (this.getTarget() == mob) {
               this.setTarget((LivingEntity)null);
               return false;
            }
         } else if (mob != this && this.canSee(mob) && this.doHurtTarget(mob)) {
            flag = true;
         }
      }

      return flag;
   }

   @Override
   public boolean doHurtTarget(Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
         switch (this.getSkin()) {
            case 5:
               SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 40, 0);
               break;
            case 6:
               SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 40, 0);
               break;
         }
      }

      return flag;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CLIMBING, (byte)0);
   }

   public boolean isBesideClimbableBlock() {
      return (this.entityData.get(CLIMBING) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean climbing) {
      byte b0 = this.entityData.get(CLIMBING);
      if (climbing) {
         b0 = (byte)(b0 | 1);
      } else {
         b0 = (byte)(b0 & -2);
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

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.73F;
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_STEP;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public float getAttackTimer() {
      return this.attackTimer;
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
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

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 12) {
         this.up = true;
         this.attackTimer = 0.0F;
      } else {
         super.handleEntityEvent(id);
      }
   }
}

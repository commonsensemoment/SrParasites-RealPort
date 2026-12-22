package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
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
import net.minecraft.particles.ParticleTypes;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityEsor extends EntityPPure implements EntityCutomAttack, EntityBodyParts {
   private float attackTimer;
   private boolean up;
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityEsor.class, DataSerializers.BYTE);
   private int border;
   private boolean skillEnraged;

   public EntityEsor(EntityType<? extends EntityEsor> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.leftTendril = new EntityBody(this, 0.6F, 2.0F, 1.0F, 0.9F, 1.5F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 0.6F, 2.0F, 1.0F, 0.9F, 1.5F, -1, 2, true);
      this.leftTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.noCulling = true;
      this.skillEnraged = false;
   }

   public EntityEsor(World worldIn) {
      this(SRPEntities.ESOR.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 50;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 100, 100, 10, true, 14));
      this.setskillLeapValues(1.2F, (double)2.5F, 7);
      this.goalSelector.addGoal(2, new EntityAISkill(this, 100, 7, true, 1));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 7));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, (double)8.0F, (double)5.0F));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 50, 10, (double)4.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.ESOR_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.ESOR_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.255D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ESOR_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.ESOR_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float)((double)this.attackTimer + 0.2D);
         if (this.attackTimer > 1.0F) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float)((double)this.attackTimer - 0.1D);
      }

      if (this.leftTendrilHealth > 0.0F) {
         this.leftTendril.tick();
      }

      if (this.rightTendrilHealth > 0.0F) {
         this.rightTendril.tick();
      }

      if (!this.level.isClientSide) {
         this.setBesideClimbableBlock(this.horizontalCollision);
      }
   }

   @Override
   protected boolean spawnT(LivingEntity in, int range2, int mini2, int check, int type) {
      if (this.canSee(in)) {
         return false;
      } else {
         return this.random.nextInt(4) == 0 ? super.spawnT(in, range2, mini2, check, type) : super.spawnT(in, range2, mini2, check, 2);
      }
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
      if (this.getTarget() != null) {
         if (!this.canSee(this.getTarget())) {
            if (this.distanceToSqr(this.getTarget()) < 100.0D) {
               b0 = (byte)(b0 & -2);
               this.entityData.set(CLIMBING, b0);
               return;
            }
         } else if (this.getTarget().getY() + 1.0D < this.getY()) {
            b0 = (byte)(b0 & -2);
            this.entityData.set(CLIMBING, b0);
            return;
         }
      }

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
   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      if (this.border <= 0) {
         super.setTarget(entitylivingbaseIn);
      }
   }

   @Override
   protected PathNavigator createNavigation(World worldIn) {
      return new PathNavigateClimberStatus(this, worldIn);
   }

   @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         entityIn.setDeltaMovement(entityIn.getDeltaMovement().add(0.0D, 0.5000000059604645D, 0.0D));
      }

      return flag;
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 3.5F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ESOR_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ESOR_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ESOR_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.esorOrbEffects, mobs);
      }

      return flag;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SRPSounds.HEAVY_STEPS.get(), 0.15F, 1.0F);
   }

   @Override
   public void remove() {
      if (this.leftTendril != null) {
         this.leftTendril.remove();
      }

      if (this.rightTendril != null) {
         this.rightTendril.remove();
      }

      super.remove();
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      if (this.borderOrb != 0) {
         return false;
      } else {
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
   }
   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.level.isClientSide) {
         return false;
      } else {
         boolean flag = this.hurt(source, amount);
         if (!flag) {
            return false;
         } else {
            if (this.leftTendril.getId() == id) {
               this.leftTendrilHealth -= amount;
               if (this.leftTendrilHealth <= 0.0F) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(5);
                  tendril.copyPosition(this.leftTendril);
                  this.level.addFreshEntity(tendril);
                  this.leftTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte)11);
                  this.cutResistances(SRPConfig.purePointDamCap / 2);
                  SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            } else if (this.rightTendril.getId() == id) {
               this.rightTendrilHealth -= amount;
               if (this.rightTendrilHealth <= 0.0F) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(5);
                  tendril.copyPosition(this.rightTendril);
                  this.level.addFreshEntity(tendril);
                  this.rightTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte)22);
                  this.cutResistances(SRPConfig.purePointDamCap / 2);
                  SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            }
            return flag;
         }
      }
   }
   @Override
   public void setBodyPartDead(int id) {
      if (this.leftTendril.getId() == id) {
         this.leftTendril.remove();
      } else if (this.rightTendril.getId() == id) {
         this.rightTendril.remove();
      }
   }
   @Override
   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("parasiteleftTendril", this.leftTendrilHealth);
      compound.putFloat("parasiterightTendril", this.rightTendrilHealth);
   }
   @Override
   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("parasiteleftTendril", 99)) {
         this.leftTendrilHealth = compound.getFloat("parasiteleftTendril");
         if (this.leftTendrilHealth <= 0.0F) {
            this.level.broadcastEntityEvent(this, (byte)11);
         }
      }
      if (compound.contains("parasiterightTendril", 99)) {
         this.rightTendrilHealth = compound.getFloat("parasiterightTendril");
         if (this.rightTendrilHealth <= 0.0F) {
            this.level.broadcastEntityEvent(this, (byte)22);
         }
      }
   }
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(7);
               break;
         }
      }
      return floo;
   }
   @OnlyIn(Dist.CLIENT)
   public float getAttackTimer() {
      return this.attackTimer;
   }
   @OnlyIn(Dist.CLIENT)
   public float getLeft() {
      return this.leftTendrilHealth;
   }
   @OnlyIn(Dist.CLIENT)
   public float getRight() {
      return this.rightTendrilHealth;
   }
   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.leftTendrilHealth = 0.0F;
      } else if (id == 12) {
         this.up = true;
         this.attackTimer = 0.0F;
      } else if (id == 22) {
         this.rightTendrilHealth = 0.0F;
      } else if (id == 100) {
         for (int i = 0; i <= 1; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }
   }
   @Override
   public boolean getFinished(byte attID) {
      switch (attID) {
         case 1:
            return this.skillEnraged;
         default:
            return super.getFinished(attID);
      }
   }
   @Override
   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillEnraged = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }
   @Override
   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.smash();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }
   private void smash() {
      this.miniCapA = true;
      if (!this.onGround) {
         this.skillEnraged = true;
         this.setParasiteStatus(0);
         this.miniCapA = false;
         this.border = 0;
      } else {
         if (this.border == 2) {
            float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
            this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
         }
         if (this.border < 20) {
            this.level.broadcastEntityEvent(this, (byte)100);
            this.setParasiteStatus(25);
            this.getNavigation().stop();
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 110, 100, false, false));
         }
         ++this.border;
         if (this.border >= 20) {
            this.setParasiteStatus(3);
            if (this.border == 0) {
               this.playSound(SRPSounds.SWIPE.get(), 5.0F, 1.0F);
            }
            if (this.border % 7 == 0) {
               this.playSound(SRPSounds.SWIPE.get(), 5.0F, 1.0F);
            }
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(6.0D, 3.0D, 6.0D);
            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if (mob != this && !(mob instanceof EntityParasiteBase) && this.canSee(mob)) {
                  this.doHurtTarget(mob);
                  mob.knockback(2.0F, mob.getX() - this.getX(), mob.getZ() - this.getZ());
               }
            }
         }
         if (this.border > 100) {
            this.skillEnraged = true;
            this.setParasiteStatus(0);
            this.miniCapA = false;
            this.border = 0;
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(24.0D, 5.0D, 24.0D);
            for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
               if (mob != this && this.canSee(mob) && SRPConfigSystems.rageEnable) {
                  mob.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1200, 1, false, false));
               }
            }
         }
      }
   }
}

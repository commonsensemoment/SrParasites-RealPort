package com.example.scapeandrunparasites.entity.monster.derived;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPDerived;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHebluLight;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.EnumSet;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityHeblu extends EntityPDerived implements EntityCutomAttack, EntityBodyParts, IRangedAttackMob, EntityCanFly {
   protected static final DataParameter<Boolean> FLYING = EntityDataManager.defineId(EntityHeblu.class, DataSerializers.BOOLEAN);
   private int flying;
   private float aaa;
   private float sss;
   private int hebluLightBarrageSoundTimer = 0;
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private EntityBody head;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
   private float headlHealth;
   public int vomit;
   private BlockPos vomitPos;
   public boolean raining;
   private int rainingOrbs = 0;
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityHeblu.class, DataSerializers.BYTE);
   private static final DataParameter<Boolean> ATTACKING = EntityDataManager.defineId(EntityHeblu.class, DataSerializers.BOOLEAN);
   private int limit;
   private boolean skillFlame;
   private double tttX;
   private double tttY;
   private double tttZ;
   private double tttH;
   private double tttHH;

   public EntityHeblu(EntityType<? extends EntityHeblu> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.canModRender = 0;
      this.type = 14;
      this.killcount = (double)-10.0F;
      this.goalSelector.removeGoal(this.folow);
      this.flying = 0;
      this.skillFlame = false;
      this.leftTendril = new EntityBody(this, 3.3F, 2.5F, 1.0F, 4.1F, 3.3F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 3.3F, 2.5F, 1.0F, 4.1F, 3.3F, -1, 2, true);
      this.head = new EntityBody(this, 2.2F, 2.2F, 1.0F, 4.0F, 2.0F, -1, 3, false, 0.2F);
      this.leftTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.headlHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.noCulling = true;
      this.moveControl = new AIMoveControl(this);
   }

   public EntityHeblu(World worldIn) {
      this(SRPEntities.HEBLU.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 309;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, (double)8.0F, (double)9.0F));
      this.goalSelector.addGoal(5, new AIMoveRandom());
      this.goalSelector.addGoal(6, new AIFireballAttack(this));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.derivedFollow, true, 3));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 12.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, 1.3, 100, 40.0F, false));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.HEBLU_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.HEBLU_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.27D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HEBLU_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HEBLU_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   @Override
   public void aiStep() {
      if (!this.isNoAi()) {
         super.aiStep();
         this.killcount = -10.0D;
         if (!this.level.isClientSide && this.hebluLightBarrageSoundTimer > 0) {
            --this.hebluLightBarrageSoundTimer;
            if (this.hebluLightBarrageSoundTimer == 0) {
               this.level.playSound((PlayerEntity)null, this.getX(), this.getY() + (double)this.height * 0.6, this.getZ(), SRPSounds.HEBLU_LIGHT_IMPACT.get(), SoundCategory.HOSTILE, 1.2F, 1.45F + this.random.nextFloat() * 0.18F);
            }
         }
         if (this.headlHealth > 0.0F) {
            this.head.tick();
         }

         if (this.leftTendrilHealth > 0.0F) {
            this.leftTendril.tick();
         }

         if (this.rightTendrilHealth > 0.0F) {
            this.rightTendril.tick();
         }

         if (!this.level.isClientSide && this.srpTicks == 10) {
            if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getFlyingState() && this.random.nextInt(3) == 0) {
               this.yd = (double)0.5F;
               Vector3d motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x, motion.y + 2.5D, motion.z);
            }

            if (this.rainingOrbs > 0) {
               --this.rainingOrbs;
               if (this.rainingOrbs <= 15) {
                  double radius = (double)10.0F;
                  double x = this.getX() + (this.random.nextDouble() * (double)2.0F - (double)1.0F) * radius;
                  double y = this.getY() + (double)20.0F;
                  double z = this.getZ() + (this.random.nextDouble() * (double)2.0F - (double)1.0F) * radius;
                  if (this.getTarget() != null && this.random.nextBoolean()) {
                     x = this.getTarget().getX() + (this.random.nextDouble() * (double)2.0F - (double)1.0F) * radius;
                     z = this.getTarget().getZ() + (this.random.nextDouble() * (double)2.0F - (double)1.0F) * radius;
                  }

                  new BlockPos(x, y, z);
                  EntityProjectileAlafhaBall entitylargefireball = new EntityProjectileAlafhaBall(this.level, this, (double)0.0F, (double)-10.0F, (double)0.0F);
                  entitylargefireball.getX() = x;
                  entitylargefireball.getY() = y;
                  entitylargefireball.getZ() = z;
                  this.level.addFreshEntity(entitylargefireball);
               }
            }

            if (this.random.nextInt(25) == 0 && !this.getFlyingState() && this.vomit <= 0) {
               this.changeStateTo(true);
               return;
            }
         }

         if (this.vomit > 0) {
            if (!this.level.isClientSide) {
               this.lookAt((double)this.vomitPos.getX(), (double)this.vomitPos.getY(), (double)this.vomitPos.getZ());
            }

            --this.vomit;
            if (this.level.isClientSide) {
               for(int i = 0; i < 19; ++i) {
                  Vector3d vec3d = this.getViewVector(1.0F);
                  double bon = 8.2;
                  double offsetX = this.getX() + vec3d.x * bon;
                  double offsetY = this.getY() + (double)this.getStandingEyeHeight() + 2.2;
                  double offsetZ = this.getZ() + vec3d.z * bon;
                  if (this.raining) {
                     if (this.getFlyingState()) {
                        bon = 4.3;
                        offsetX = this.getX() + vec3d.x * bon;
                        offsetY = this.getY() + (double)this.getStandingEyeHeight() + (double)7.5F;
                        offsetZ = this.getZ() + vec3d.z * bon;
                     } else {
                        bon = 6.1;
                        offsetX = this.getX() + vec3d.x * bon;
                        offsetY = this.getY() + (double)this.getStandingEyeHeight() + 7.2;
                        offsetZ = this.getZ() + vec3d.z * bon;
                     }
                  }

                  double motionX = (double)(-MathHelper.sin(this.yRot * (float)Math.PI / 180.0F)) * 1.4;
                  double motionZ = (double)MathHelper.cos(this.yRot * (float)Math.PI / 180.0F) * 1.4;
                  double motionY = -0.55 + this.random.nextDouble() * (double)0.5F;
                  double spreadFactor = 0.55;
                  motionX += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
                  motionZ += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
                  double rain = (double)1.0F;
                  if (this.raining) {
                     motionY = (double)4.5F + this.random.nextDouble() * 0.3;
                     spreadFactor = 0.2;
                     motionX += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
                     motionZ += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
                     rain = 0.2;
                  }

                  this.spawnParticles(ParticleTypes.FLAME, offsetX, offsetY, offsetZ, motionX * rain, motionY * rain, motionZ * rain);
                  this.spawnParticles(SRPEnumParticle.GCLOUD, -255, 0, 0, offsetX, offsetY, offsetZ, motionX * rain, motionY * rain, motionZ * rain);
               }
            }
         } else {
            this.raining = false;
         }

         if (this.flying >= 1) {
            ++this.flying;
         }

         if (this.getFlyingState()) {
            this.sss += 0.782F;
            if (this.sss >= 24.0F) {
               this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.8F + this.random.nextFloat() * 0.3F);
               this.sss = 0.0F;
            }

            if (this.onGround && !this.level.isClientSide && this.flying > 40) {
               this.changeStateTo(false);
            }
         } else {
            this.aaa = 0.08F;
            this.sss = 0.0F;
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.getFlyingState()) {
         this.setNoGravity(true);
      } else {
         this.setNoGravity(false);
      }
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      this.noActionTime = 0;
      this.vomitPos = target.blockPosition();
      if (!(target.getY() > this.getY() + (double)5.0F) && !(target.getY() < this.getY())) {
         this.vomit = 40;
         if (this.random.nextBoolean()) {
            this.raining = true;
            this.rainingOrbs = 19;
            this.level.broadcastEntityEvent(this, (byte)100);
            this.playSound(SRPSounds.HEBLU_SHOOT.get(), this.getSoundVolume() * 2.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
         } else {
            this.level.broadcastEntityEvent(this, (byte)101);
         }

         if (!this.raining) {
            Vector3d vec3d = this.getViewVector(1.0F);
            double bon = (double)12.5F;
            float rad = 2.0F;

            for(int i = 0; i < 3; ++i) {
               EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX() + vec3d.x * bon, Math.max(this.getY(), target.getY()), this.getZ() + vec3d.z * bon);
               entityareaeffectcloud.setRadius(rad + 1.0F, 0.9F);
               entityareaeffectcloud.setDuration(100);
               entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
               entityareaeffectcloud.setOwner(this);
               this.level.broadcastEntityEvent(entityareaeffectcloud, (byte)77);
               entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 300, 0, false, true));
               this.level.addFreshEntity(entityareaeffectcloud);
               if (i == 1) {
                  bon += (double)4.0F;
               }

               bon += (double)7.5F + (double)i;
               rad += 2.0F;
            }

            this.vomitPos = new BlockPos(this.getX() + vec3d.x * bon, this.getY(), this.getZ() + vec3d.z * bon);
         }

         this.setWait(80);
      } else {
         double d1 = (double)4.0F;
         Vector3d vec3d = this.getViewVector(1.0F);
         double d2 = target.getX() - (this.getX() + vec3d.x * (double)4.0F);
         double d3 = target.getBoundingBox().minY + (double)(target.height / 2.0F) - ((double)0.5F + this.getY() + (double)(this.height / 2.0F));
         double d4 = target.getZ() - (this.getZ() + vec3d.z * (double)4.0F);
         this.level.levelEvent((PlayerEntity)null, 1016, this.blockPosition(), 0);
         EntityProjectileAlafhaBall entitylargefireball = new EntityProjectileAlafhaBall(this.level, this, d2, d3, d4);
         entitylargefireball.getX() = this.getX() + vec3d.x * (double)4.0F;
         entitylargefireball.getY() = this.getY() + (double)(this.height / 2.0F) + (double)0.5F;
         entitylargefireball.getZ() = this.getZ() + vec3d.z * (double)4.0F;
         this.level.addFreshEntity(entitylargefireball);

         for(int i = 0; i <= 2; ++i) {
            this.level.addParticle(ParticleTypes.FLAME, this.getX() + vec3d.x * (double)4.0F, this.getY() + (double)(this.height / 2.0F) + (double)0.5F, this.getZ() + vec3d.z * (double)4.0F, (double)0.0F, (double)-1.0F, (double)0.0F, new int[0]);
         }

      }
   }

   public void spawnLightBarrage(LivingEntity target) {
      this.spawnLightBarrage(target, false);
   }

   public void spawnLightBarrage(LivingEntity target, boolean forceTarget) {
      if (!this.level.isClientSide) {
         if (forceTarget || target != null) {
            if (forceTarget || !isInvalidLightBarrageTarget(target)) {
               Vector3d look = this.getViewVector(1.0F);
               double startX = this.getX() + look.x * (double)2.5F;
               double startY = this.getY() + (double)this.height * 0.7 + 1.2;
               double startZ = this.getZ() + look.z * (double)2.5F;
               this.level.playSound((PlayerEntity)null, this.getX(), this.getY() + (double)this.height * 0.6, this.getZ(), SRPSounds.HEBLU_BELL_CHARGEUP.get(), SoundCategory.HOSTILE, 5.0F, 0.75F + this.random.nextFloat() * 0.08F);
               this.hebluLightBarrageSoundTimer = 10;
               int count = Math.max(1, SRPConfigMobs.hebluLightBarrageCount);

               for(int i = 0; i < count; ++i) {
                  double x = startX + (this.random.nextDouble() - (double)0.5F) * (double)3.5F;
                  double y = startY + (this.random.nextDouble() - (double)0.5F) * (double)2.5F;
                  double z = startZ + (this.random.nextDouble() - (double)0.5F) * (double)3.5F;
                  EntityProjectileHebluLight shard = new EntityProjectileHebluLight(this.level, this, target, x, y, z, forceTarget);
                  this.level.addFreshEntity(shard);
               }

            }
         }
      }
   }

   public void addAdditionalSaveData(boolean swingingArms) {
   }

   public float getaaa() {
      return this.aaa;
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag && this.random.nextInt(12) == 0 && !this.getFlyingState()) {
         this.changeStateTo(true);
      }

      return flag;
   }

   @Override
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
      if (this.leftTendril.getId() == id) {
         this.leftTendril.remove();
      } else if (this.rightTendril.getId() == id) {
         this.rightTendril.remove();
      } else if (this.head.getId() == id) {
         this.head.remove();
      }
   }

   @Override
   public void remove() {
      if (this.head != null) {
         this.head.remove();
      }

      if (this.leftTendril != null) {
         this.leftTendril.remove();
      }

      if (this.rightTendril != null) {
         this.rightTendril.remove();
      }

      super.remove();
   }

   protected void spawnCloneCosmical(EntityPCosmical entityout) {
      entityout.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
      entityout.finalizeSpawn(this.level.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
      if (this.hasCustomName()) {
         entityout.setCustomName("--" + this.getCustomName() + "--");
         entityout.setCustomNameVisible(this.isCustomNameVisible());
      }

      this.level.addFreshEntity(entityout);
      entityout.particleStatus((byte)7);
      this.limitClones = entityout.getId();
      entityout.limitClones = this.getId();
      this.setShadowStatus(false);
      entityout.setCloneC();
      entityout.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(entityout.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * 1.33);
      entityout.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(entityout.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * (double)0.5F);
      if (this.getFlyingState()) {
         ((EntityHeblu)entityout).changeStateTo(true);
      }

   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   public void changeStateTo(boolean fly) {
      if (this.limit < 1) {
         if (fly) {
            if (!this.getFlyingState()) {
               if (this.leftTendrilHealth <= 0.0F || this.rightTendrilHealth <= 0.0F) {
                  return;
               }

               this.moveControl = new AIMoveControl(this);
               this.setParasiteStatus(3);
               this.entityData.set(FLYING, true);
               this.yd = (double)0.5F;
               this.aaa += 0.08F;
               this.flying = 1;
               this.sss = 19.85F;
            }
         } else if (this.getFlyingState()) {
            this.moveControl = new MovementController(this);
            this.setParasiteStatus(0);
            this.entityData.set(FLYING, false);
            this.flying = 0;
            this.aaa = 0.0F;
            this.sss = 0.0F;
         }

      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.75F;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      return super.doHurtTarget(entityIn);
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      return this.doHurtTarget(entityIn);
   }

   @Override
   protected void selfExplode() {
   }

   @Override
   protected void spawnGore() {
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.HEBLU_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.HEBLU_HURT.get();
   }
   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.HEBLU_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.HEAVY_STEPS.get();
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      return floo;
   }
   public boolean getFlyingState() {
      return this.entityData.get(FLYING);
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
         if (0.0F >= this.leftTendrilHealth) {
            this.level.broadcastEntityEvent(this, (byte) 11);
         }
      }
      if (compound.contains("parasiterightTendril", 99)) {
         this.rightTendrilHealth = compound.getFloat("parasiterightTendril");
         if (0.0F >= this.rightTendrilHealth) {
            this.level.broadcastEntityEvent(this, (byte) 22);
         }
      }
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
   public float getHead() {
      return this.headlHealth;
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.leftTendrilHealth = 0.0F;
      } else if (id == 22) {
         this.rightTendrilHealth = 0.0F;
      } else if (id == 33) {
         this.headlHealth = 0.0F;
      } else if (id == 100) {
         this.vomit = 40;
         this.raining = true;
      } else if (id == 101) {
         this.vomit = 40;
      } else {
         super.handleEntityEvent(id);
      }

   }

   protected EntityPCosmical getThis() {
      return new EntityHeblu(this.level);
   }
   @Override
   public void move(MoverType type, Vector3d pos) {
      super.move(type, pos);
      this.checkInsideBlocks();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte)0);
      this.entityData.define(FLYING, true);
      this.entityData.define(ATTACKING, false);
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
   @OnlyIn(Dist.CLIENT)
   public boolean isAttacking() {
      return this.entityData.get(ATTACKING);
   }
   public void setAttacking(boolean attacking) {
      this.entityData.set(ATTACKING, attacking);
   }

   private static boolean isInvalidLightBarrageTarget(LivingEntity target) {
      if (!(target instanceof PlayerEntity)) {
         return false;
      } else {
         PlayerEntity player = (PlayerEntity)target;
         return player.isCreative() || player.isSpectator();
      }
   }
   @Override
   public boolean getFinished(byte attID) {
      switch (attID) {
         case 1:
            return this.skillFlame;
         default:
            return super.getFinished(attID);
      }
   }
   @Override
   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillFlame = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }
   @Override
   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.flame();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }
   private void flame() {
      if (!this.getFlyingState() && !(0.0F >= this.headlHealth)) {
         if (this.limit == 0) {
            LivingEntity entitylivingbase = this.getTarget();
            if (entitylivingbase == null) {
               this.skillFlame = true;
               this.limit = 0;
               return;
            }
            this.tttX = entitylivingbase.getX();
            this.tttY = entitylivingbase.getY();
            this.tttZ = entitylivingbase.getZ();
            this.tttH = entitylivingbase.getBoundingBox().minY;
            this.tttHH = (double) entitylivingbase.getBbHeight();
         }
         ++this.limit;
         this.setParasiteStatus(10);
         this.getNavigation().moveTo(this.tttX, this.tttY, this.tttZ, 0.0D);
         this.resetIdleTime();
         if (this.tickCount % 10 == 0) {
            double d1 = 4.0D;
            Vector3d vec3d = this.getViewVector(1.0F);
            double d2 = this.tttX - (this.getX() + vec3d.x * 4.0D);
            double d3 = this.tttH + this.tttHH / 4.0D - (0.5D + this.getY() + (double) (this.getBbHeight() / 4.0F));
            double d4 = this.tttZ - (this.getZ() + vec3d.z * 4.0D);
            this.level.levelEvent((PlayerEntity) null, 1016, this.blockPosition(), 0);
            EntityProjectileAlafhaBall entitylargefireball = new EntityProjectileAlafhaBall(this.level, this, d2, d3, d4);
            entitylargefireball.setPos(this.getX() + vec3d.x * 4.0D, this.getY() + (double) (this.getBbHeight() / 2.0F) + 0.5D, this.getZ() + vec3d.z * 4.0D);
            this.level.addFreshEntity(entitylargefireball);
            if (this.limit >= 60) {
               this.skillFlame = true;
               this.setParasiteStatus(0);
               this.limit = 0;
            }
         }
      } else {
         this.skillFlame = true;
         this.limit = 0;
      }
   }
   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityHeblu vex) {
         super(vex);
      }
      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityHeblu.this.getX(), this.wantedY - EntityHeblu.this.getY(), this.wantedZ - EntityHeblu.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityHeblu.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityHeblu.this.setDeltaMovement(EntityHeblu.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityHeblu.this.setDeltaMovement(EntityHeblu.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityHeblu.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityHeblu.this.getDeltaMovement();
                  EntityHeblu.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float) Math.PI);
                  EntityHeblu.this.yBodyRot = EntityHeblu.this.yRot;
               } else {
                  double d2 = EntityHeblu.this.getTarget().getX() - EntityHeblu.this.getX();
                  double d1 = EntityHeblu.this.getTarget().getZ() - EntityHeblu.this.getZ();
                  EntityHeblu.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityHeblu.this.yBodyRot = EntityHeblu.this.yRot;
               }
            }
         }
      }
   }

   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(1);
      }

      public boolean canUse() {
         return !EntityHeblu.this.getMoveControl().hasWanted() && EntityHeblu.this.random.nextInt(5) == 0 && EntityHeblu.this.getFlyingState();
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityHeblu.this);
         byte flag = 1;
         double speed = (double)0.5F;
         if (EntityHeblu.this.getTarget() != null) {
            if (EntityHeblu.this.distanceToSqr(EntityHeblu.this.getTarget()) > (double)100.0F) {
               blockpos = new BlockPos(EntityHeblu.this.getTarget());
               flag = 2;
               speed += (double)0.25F;
            } else if (EntityHeblu.this.distanceToSqr(EntityHeblu.this.getTarget()) < (double)36.0F) {
               blockpos = new BlockPos(EntityHeblu.this.getTarget());
               flag = 3;
               speed += (double)0.25F;
            }
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityHeblu.this.random.nextInt(15) - 7, EntityHeblu.this.random.nextInt(11) - 5, EntityHeblu.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityHeblu.this.random.nextInt(6) - 2, EntityHeblu.this.random.nextInt(7) - 2, EntityHeblu.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityHeblu.this.random.nextInt(4) + 3, EntityHeblu.this.random.nextInt(5) + 4, EntityHeblu.this.random.nextInt(4) + 3);
            }

            if (EntityHeblu.this.level.isEmptyBlock(blockpos1)) {
               EntityHeblu.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, speed);
               if (EntityHeblu.this.getTarget() == null) {
                  EntityHeblu.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
               }
               break;
            }
         }

      }
   }

   static class AIFireballAttack extends Goal {
      private final EntityHeblu parentEntity;
      public int attackTimer;

      public AIFireballAttack(EntityHeblu ghast) {
         this.parentEntity = ghast;
      }

      public boolean canUse() {
         return this.parentEntity.getTarget() != null && this.parentEntity.getFlyingState() && this.parentEntity.headlHealth > 0.0F;
      }

      public void start() {
         this.attackTimer = 0;
      }

      public void stop() {
         this.parentEntity.setAttacking(false);
      }

      public void tick() {
         LivingEntity entitylivingbase = this.parentEntity.getTarget();
         double d0 = (double)64.0F;
         if (entitylivingbase != null) {
            if (entitylivingbase.distanceToSqr(this.parentEntity) < (double)4096.0F && this.parentEntity.canSee(entitylivingbase)) {
               World world = this.parentEntity.level;
               ++this.attackTimer;
               if (this.parentEntity.hasEffect(SRPPotions.RAGE_E.get())) {
                  ++this.attackTimer;
               }

               this.parentEntity.resetIdleTime();
               if (this.attackTimer == 10) {
               }

               if (this.attackTimer == 20) {
                  int specialAttack = this.parentEntity.level.random.nextInt(2);
                  if (specialAttack == 0 && entitylivingbase.onGround) {
                     this.parentEntity.vomitPos = entitylivingbase.blockPosition();
                     this.parentEntity.vomit = 40;
                     this.parentEntity.raining = true;
                     this.parentEntity.rainingOrbs = 19;
                     world.broadcastEntityEvent(this.parentEntity, (byte)100);
                     this.parentEntity.playSound(SRPSounds.HEBLU_SHOOT.get(), this.parentEntity.getSoundVolume() * 2.0F, (this.parentEntity.level.random.nextFloat() - this.parentEntity.level.random.nextFloat()) * 0.2F + 1.0F);
                     this.attackTimer = -60;
                     return;
                  }

                  if (specialAttack == 1 && !EntityHeblu.isInvalidLightBarrageTarget(entitylivingbase)) {
                     this.parentEntity.spawnLightBarrage(entitylivingbase);
                     this.attackTimer = -85;
                     return;
                  }

                  double d1 = (double)4.0F;
                  Vector3d vec3d = this.parentEntity.getViewVector(1.0F);
                  double d2 = entitylivingbase.getX() - (this.parentEntity.getX() + vec3d.x * (double)4.0F);
                  double d3 = entitylivingbase.getBoundingBox().minY + (double)(entitylivingbase.height / 2.0F) - ((double)0.5F + this.parentEntity.getY() + (double)(this.parentEntity.height / 2.0F));
                  double d4 = entitylivingbase.getZ() - (this.parentEntity.getZ() + vec3d.z * (double)4.0F);
                  world.levelEvent((PlayerEntity)null, 1016, new BlockPos(this.parentEntity), 0);
                  EntityProjectileAlafhaBall entitylargefireball = new EntityProjectileAlafhaBall(world, this.parentEntity, d2, d3, d4);
                  entitylargefireball.getX() = this.parentEntity.getX() + vec3d.x * (double)4.0F;
                  entitylargefireball.getY() = this.parentEntity.getY() + (double)(this.parentEntity.height / 2.0F) + (double)0.5F;
                  entitylargefireball.getZ() = this.parentEntity.getZ() + vec3d.z * (double)4.0F;
                  world.addFreshEntity(entitylargefireball);
                  this.parentEntity.noActionTime = 0;
                  this.attackTimer = -45;

                  for(int i = 0; i <= 2; ++i) {
                     this.parentEntity.level.addParticle(ParticleTypes.FLAME, this.parentEntity.getX() + vec3d.x * (double)4.0F, this.parentEntity.getY() + (double)(this.parentEntity.height / 2.0F) + (double)0.5F, this.parentEntity.getZ() + vec3d.z * (double)4.0F, (double)0.0F, (double)-1.0F, (double)0.0F, new int[0]);
                  }
               }
            } else if (this.attackTimer > 0) {
               --this.attackTimer;
            }

            this.parentEntity.setAttacking(this.attackTimer > 10);
         }
      }
   }
}
package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvadeDash;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileWebball;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityOrch extends EntityPPure implements EntityCutomAttack, EntityCanShoot {
   private float attackTimer;
   private boolean up;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityOrch.class,
         DataSerializers.BYTE);

   public EntityOrch(EntityType<? extends EntityOrch> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.noCulling = true;
   }

   public EntityOrch(World worldIn) {
      this(SRPEntities.ORCH.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 84;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 40, 100, 10, true, 14));
      this.setskillLeapValues(0.5F, 3.5D, 4);
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12D));
      this.goalSelector.addGoal(6, new EntityAIAttackProjectile(this, 40, 15, 4));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 7));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3D, false, 8.0D, 2.0D));
      this.goalSelector.addGoal(2, new EntityAIEvadeDash(this, 17, 2, 5, 3.5D, 15));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.ORCH_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.ORCH_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.2775D)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ORCH_ATTACK_DAMAGE)
            .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.ORCH_KD_RESISTANCE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
         if (this.attackTimer > 1.0F) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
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
         return this.random.nextInt(4) == 0 ? super.spawnT(in, range2, mini2, check, type)
               : super.spawnT(in, range2, mini2, check, 2);
      }
   }

   @Override
   public void makeStuckInBlock(BlockState state, net.minecraft.util.math.vector.Vector3d motionMultiplierIn) {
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
   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      super.setTarget(entitylivingbaseIn);
   }

   @Override
   protected PathNavigator createNavigation(World worldIn) {
      return new PathNavigateClimberStatus(this, worldIn);
   }

   @Override
   public boolean doHurtTarget(Entity entityIn) {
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
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ORCH_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.ORCH_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ORCH_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.orchOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(SRPSounds.MOBSILENCE.get(), 0.15F, 1.0F);
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      if (this.borderOrb != 0) {
         return false;
      } else {
         this.up = true;
         this.attackTimer = 0.0F;
         this.level.broadcastEntityEvent(this, (byte) 12);
         boolean flag = false;
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(),
               entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(2.0D);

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

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance
            || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
         switch (this.random.nextInt(2)) {
            case 0:
               this.setSkin(1);
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(SRPAttributes.ORCH_HEALTH * 0.5D);
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.ORCH_ATTACK_DAMAGE * 1.5D);
               this.setHealth((float) this.getAttribute(Attributes.MAX_HEALTH).getBaseValue());
               break;
            case 1:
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

   @Override
   protected void skillLeap() {
      if (this.leapMotionY != 0.0F) {
         if (this.getTarget() != null && this.shouldWorkTask() && !this.hasEffect(Effects.MOVEMENT_SLOWDOWN)
               && this.getParasiteStatus() <= 2) {
            LivingEntity entitylivingbase = this.getTarget();
            if (this.attacking == 0) {
               ++this.attacking;
               this.targetX = entitylivingbase.getX();
               this.targetZ = entitylivingbase.getZ();
            }
         }
         if (this.attacking >= 1) {
            ++this.attacking;
            this.skillBreakBlocks();
            if (this.attacking % 5 == 0 && this.attacking < 40 && SRPConfigMobs.lodoEnabled) {
               EntityLodo b = new EntityLodo(this.level);
               b.copyPosition(this);
               this.level.addFreshEntity(b);
            }
            if (this.attacking == 2 && this.onGround) {
               this.setParasiteStatus(10);
               this.getNavigation().stop();
               double d0 = this.targetX - this.getX();
               double d1 = this.targetZ - this.getZ();
               double f = (double) MathHelper.sqrt(d0 * d0 + d1 * d1);
               Vector3d motion = this.getDeltaMovement();
               double mx = motion.x + d0 / f * this.jumpSpeed * 0.9D + motion.x * 0.3D;
               double mz = motion.z + d1 / f * this.jumpSpeed * 0.9D + motion.z * 0.3D;
               this.setDeltaMovement(mx, (double) this.leapMotionY, mz);
            }
            if (this.attacking > 2 && this.onGround) {
               if (this.jumpR != 0) {
                  float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                  AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(),
                        this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D))
                        .inflate((double) this.jumpR, 2.0D, (double) this.jumpR);
                  for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                     if (mob != this && !(mob instanceof EntityParasiteBase)) {
                        mob.knockback(2.5F, this.getX() - mob.getX(), this.getZ() - mob.getZ());
                        this.doHurtTarget(mob);
                     }
                  }
               }
               this.setParasiteStatus(0);
               this.attacking = 0;
               if (this.type >= 31 && this.getBbHeight() > 2.0F) {
                  this.playSound(SRPSounds.HITGROUND.get(), 15.0F, 1.0F);
               }
               this.SkillLeapFlag = true;
            }
         }
      }
   }

   @Override
   public void skillBreakBlocks() {
      if (this.getBlockH() != 0.0F) {
         int blocksbroke = 0;
         int i1 = MathHelper.floor(this.getY() + 0.1D);
         double l1 = this.getX();
         double i2 = this.getZ();
         boolean flag = false;
         int Brangeatm = this.BGrange;
         int offsetT = 0;
         if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            if (target.distanceToSqr(this.getX(), target.getY(), this.getZ()) < 9.0D) {
               if (target.getY() - this.getY() < -1.0D) {
                  offsetT -= 2;
               } else if (target.getY() - this.getY() > 2.0D) {
                  ++offsetT;
                  this.BGrange = 0;
               }
            }
         }
         for (int k2 = -1 * this.BGrange; k2 <= 1 * this.BGrange; ++k2) {
            for (int l2 = -1 * this.BGrange; l2 <= 1 * this.BGrange; ++l2) {
               for (int j = 1 + offsetT; j <= this.BGheight + offsetT; ++j) {
                  double i3 = l1 + (double) k2;
                  double k = (double) (i1 + j);
                  double l = i2 + (double) l2;
                  BlockPos blockpos = new BlockPos(i3, k, l);
                  BlockState iblockstate = this.level.getBlockState(blockpos);
                  Block block = iblockstate.getBlock();
                  float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                  if (bHard <= this.getBlockH() && bHard > 0.0F
                        && (!(block instanceof IMetaName) || block == SRPBlocks.PARASITE_CANISTER.get())
                        && block != SRPBlocks.BIOME_HEART.get() && block != SRPBlocks.COLONY_HEART.get()
                        && block != SRPBlocks.PARASITE_RUBBLE_DENSE.get()
                        && block != SRPBlocks.PARASITE_CANISTER_ACTIVE.get()) {
                     String name = block.getRegistryName().toString();
                     if (!this.blockException(name) && block != Blocks.AIR
                           && block.canEntityDestroy(iblockstate, this.level, blockpos, this)
                           && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                        if (!SRPConfig.cystActive) {
                           this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                        } else {
                           int meta = 0;
                           flag = this.destroyBlockPos(blockpos, false) || flag;
                           if (SRPConfig.doTileDrops) {
                              this.addToBlockInv(name + ";" + meta);
                           }
                        }
                        ++blocksbroke;
                     }
                  }
               }
            }
         }
         this.BGrange = Brangeatm;
         this.SkillBGflag = true;
      }
   }

   @Override
   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      this.playSound(SRPSounds.DORPA_RANGE.get(), 2.0F, 1.0F);
      LivingEntity entitylivingbase = this.getTarget();
      if (entitylivingbase != null) {
         accelY = entitylivingbase.getBoundingBox().minY + (double) (entitylivingbase.getBbHeight() / 3.0F)
               - (1.0D + this.getY() + (double) (this.getBbHeight() / 2.0F));
      }
      return new EntityProjectileWebball(this.level, this, accelX, accelY, accelZ, (byte) 2);
   }

   @Override
   public void playProjSound() {
   }
}
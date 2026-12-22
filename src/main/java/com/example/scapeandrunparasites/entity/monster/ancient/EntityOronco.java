package com.example.scapeandrunparasites.entity.monster.ancient;

import com.example.scapeandrunparasites.entity.EntityBodyModel;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAncientSummon;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAncient;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAncientball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

public class EntityOronco extends EntityPAncient implements EntityCanShoot {
   private static final DataParameter<Boolean> URTEN = EntityDataManager.defineId(EntityOronco.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Boolean> ULTEN = EntityDataManager.defineId(EntityOronco.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Boolean> RATEN = EntityDataManager.defineId(EntityOronco.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Boolean> LATEN = EntityDataManager.defineId(EntityOronco.class, DataSerializers.BOOLEAN);
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityOronco.class, DataSerializers.BYTE);
   private boolean health80;
   private boolean health60;
   private boolean health40;
   private boolean health20;
   private float damageR;
   private int maxY;
   private int minY;
   private EntityAIFlightLimits flightLimit;
   private final ServerBossInfo bossInfo = (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)).setDarkenScreen(false);
   private EntityBodyModel leftTendril;
   private EntityBodyModel rightTendril;

   public EntityOronco(EntityType<? extends EntityOronco> type, World worldIn) {
      super(type, worldIn);
      this.damageR = SRPAttributes.ORONCO_ATTACK_DAMAGE;
      this.maxY = 20;
      this.minY = 7;
      this.flightLimit = new EntityAIFlightLimits(this, this.maxY, true);
      this.type = 62;
      this.borderOrb = -1;
      this.goalSelector.removeGoal(this.folow);
      this.goalSelector.removeGoal(this.aiWander);
      this.noCulling = true;
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.health80 = true;
      this.health60 = true;
      this.health40 = true;
      this.health20 = true;
      this.leftTendril = new EntityBodyModel(this, 0.6F, 2.0F, 1.0F, 2.17F, 1.4F, 1, 1, true);
      this.rightTendril = new EntityBodyModel(this, 0.6F, 2.0F, 1.0F, 2.17F, 1.4F, -1, 2, true);
      this.leftTendril.setSkin(1);
      this.rightTendril.setSkin(1);
   }

   public EntityOronco(World worldIn) {
      this(SRPEntities.ORONCO.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 24;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(2, new AIMoveRandom());
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(5, new EntityAIAttackProjectile(this, 60, 20, 3, true));
      this.goalSelector.addGoal(4, new EntityAIAncientSummon(this, 20 * SRPConfigMobs.oroncoPodCooldown, SRPConfigMobs.oroncoPodNumber, new String[]{"srparasites:ancientpod;1;1"}));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, this.minY, false));
      this.goalSelector.addGoal(5, new EntityAIFlightAttack(this, 64.0D));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.ORONCO_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.ORONCO_ARMOR)
              .add(Attributes.KNOCKBACK_RESISTANCE, 2.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.ancientFollow);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(URTEN, true);
      this.entityData.define(ULTEN, true);
      this.entityData.define(RATEN, true);
      this.entityData.define(LATEN, true);
      this.entityData.define(VEX_FLAGS, (byte) 0);
   }

   public void aiStep() {
      super.aiStep();
      if (this.rightTendril != null) {
         this.rightTendril.tick();
      }

      if (this.leftTendril != null) {
         this.leftTendril.tick();
      }

      if (this.onGround && !this.level.isClientSide) {
         this.moveControl.setWantedPosition(this.getX(), this.getY() + (double)5.0F, this.getZ(), (double)0.5F);
      }

      if (!this.level.isClientSide && this.getTarget() != null && this.tickCount % 30 == 0) {
         for(LivingEntity entitylivingbase : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)3.0F, (double)3.0F, (double)3.0F))) {
            if (entitylivingbase != this && !(entitylivingbase instanceof EntityParasiteBase)) {
               float f = (float)MathHelper.atan2(entitylivingbase.getZ() - this.getZ(), entitylivingbase.getX() - this.getX());
               EntityDamage damage = new EntityDamage(this.level, entitylivingbase.getX(), entitylivingbase.getY(), entitylivingbase.getZ(), f, this, 1.0F, false, 2.5F);
               this.level.addFreshEntity(damage);
            }
         }
      }

   }

   @Override
   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   public void remove() {
      if (this.leftTendril != null) {
         this.level.remove(this.leftTendril);
         this.leftTendril = null;
      }

      if (this.rightTendril != null) {
         this.level.remove(this.rightTendril);
         this.rightTendril = null;
      }

      super.remove();
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
   }

   @Override
   public void setCustomName(@Nullable ITextComponent name) {
      super.setCustomName(name);
      this.bossInfo.setName(this.getDisplayName());
   }

   @Override
   public void startSeenByPlayer(ServerPlayerEntity player) {
   }

   @Override
   public void stopSeenByPlayer(ServerPlayerEntity player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag && source != DamageSource.OUT_OF_WORLD) {
         if (source.getEntity() instanceof ServerPlayerEntity) {
            this.bossInfo.addPlayer((ServerPlayerEntity)source.getEntity());
         }

         if ((double)this.getMaxHealth() * 0.8 >= (double)this.getHealth() && this.health80) {
            this.damageBody(this.random.nextInt(4));
            this.health80 = false;
            this.setParasiteStatus(77);
            this.setWait(30);
         } else if ((double)this.getMaxHealth() * 0.6 >= (double)this.getHealth() && this.health60) {
            this.damageBody(this.random.nextInt(4));
            this.health60 = false;
            this.setParasiteStatus(77);
            this.setWait(30);
         } else if ((double)this.getMaxHealth() * 0.4 >= (double)this.getHealth() && this.health40) {
            this.damageBody(this.random.nextInt(4));
            this.health40 = false;
            this.setParasiteStatus(77);
            this.setWait(30);
         } else if ((double)this.getMaxHealth() * 0.2 >= (double)this.getHealth() && this.health20) {
            this.damageBody(this.random.nextInt(4));
            this.health20 = false;
            this.setParasiteStatus(77);
            this.setWait(30);
         }
      }

      return flag;
   }

   private void damageBody(int in) {
      if (this.livingTENUR() || this.livingTENUL() || this.livingTENRA() || this.livingTENLA()) {
         if (in == 0 && this.livingTENUR()) {
            this.livingTENUR(false);
            EntityOroncoTen ten = new EntityOroncoTen(this.level);
            ten.copyPosition(this);
            this.level.addFreshEntity(ten);
            ten.setSkin(1);
         } else if (in == 1 && this.livingTENUL()) {
            this.livingTENUL(false);
            EntityOroncoTen ten = new EntityOroncoTen(this.level);
            ten.copyPosition(this);
            this.level.addFreshEntity(ten);
            ten.setSkin(1);
         } else if (in == 2 && this.livingTENRA()) {
            this.livingTENRA(false);
            EntityOroncoTen ten = new EntityOroncoTen(this.level);
            ten.copyPosition(this);
            this.level.addFreshEntity(ten);
         } else if (in == 3 && this.livingTENLA()) {
            this.livingTENLA(false);
            EntityOroncoTen ten = new EntityOroncoTen(this.level);
            ten.copyPosition(this);
            this.level.addFreshEntity(ten);
         } else {
            in = (in + 1) % 4;
            this.damageBody(in);
         }

      }
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 3;
   }

   public float getDamageR() {
      return this.damageR;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.1F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.ORONCO_GROWL.get();
   }
   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ORONCO_HURT.get();
   }
   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ORONCO_DEATH.get();
   }
   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
      }
      return flag;
   }
   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }
   public boolean livingTENUR() {
      return this.entityData.get(URTEN);
   }
   public boolean livingTENUL() {
      return this.entityData.get(ULTEN);
   }
   public boolean livingTENRA() {
      return this.entityData.get(RATEN);
   }
   public boolean livingTENLA() {
      return this.entityData.get(LATEN);
   }
   @Override
   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("urten", this.entityData.get(URTEN));
      compound.putBoolean("ulten", this.entityData.get(ULTEN));
      compound.putBoolean("raten", this.entityData.get(RATEN));
      compound.putBoolean("laten", this.entityData.get(LATEN));
      compound.putBoolean("healtheight", this.health80);
      compound.putBoolean("healthsix", this.health60);
      compound.putBoolean("healthfour", this.health40);
      compound.putBoolean("healthtwo", this.health20);
   }
   @Override
   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("urten", 99)) {
         this.livingTENUR(compound.getBoolean("urten"));
      }
      if (compound.contains("ulten", 99)) {
         this.livingTENUL(compound.getBoolean("ulten"));
      }
      if (compound.contains("raten", 99)) {
         this.livingTENRA(compound.getBoolean("raten"));
      }
      if (compound.contains("laten", 99)) {
         this.livingTENLA(compound.getBoolean("laten"));
      }
      if (compound.contains("healtheight", 99)) {
         this.health80 = compound.getBoolean("healtheight");
      }
      if (compound.contains("healthsix", 99)) {
         this.health60 = compound.getBoolean("healthsix");
      }
      if (compound.contains("healthfour", 99)) {
         this.health40 = compound.getBoolean("healthfour");
      }
      if (compound.contains("healthtwo", 99)) {
         this.health20 = compound.getBoolean("healthtwo");
      }
   }
   public void livingTENUR(boolean in) {
      this.entityData.set(URTEN, in);
   }
   public void livingTENUL(boolean in) {
      this.entityData.set(ULTEN, in);
   }
   public void livingTENRA(boolean in) {
      this.entityData.set(RATEN, in);
   }
   public void livingTENLA(boolean in) {
      this.entityData.set(LATEN, in);
   }
   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }
   @Override
   public boolean onClimbable() {
      return false;
   }
   @Override
   public void move(MoverType type, Vector3d pos) {
      super.move(type, pos);
      this.checkInsideBlocks();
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
   @Override
   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      this.playSound(SRPSounds.ORONCO_SHOOTINGREAL.get(), 2.0F, 1.0F);
      return new EntityProjectileAncientball(this.level, this, accelX, accelY, accelZ);
   }
   @Override
   public void playProjSound() {
      this.playSound(SRPSounds.ORONCO_SHOOTING.get(), 4.0F, 1.0F);
   }
   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityOronco vex) {
         super(vex);
      }
      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityOronco.this.getX(), this.wantedY - EntityOronco.this.getY(), this.wantedZ - EntityOronco.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityOronco.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityOronco.this.setDeltaMovement(EntityOronco.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityOronco.this.setDeltaMovement(EntityOronco.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityOronco.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityOronco.this.getDeltaMovement();
                  EntityOronco.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float) Math.PI);
                  EntityOronco.this.yBodyRot = EntityOronco.this.yRot;
               } else {
                  double d2 = EntityOronco.this.getTarget().getX() - EntityOronco.this.getX();
                  double d1 = EntityOronco.this.getTarget().getZ() - EntityOronco.this.getZ();
                  EntityOronco.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityOronco.this.yBodyRot = EntityOronco.this.yRot;
               }
            }
         }
      }
   }
   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
      @Override
      public boolean canUse() {
         MovementController entitymovehelper = EntityOronco.this.getMoveControl();
         if (!entitymovehelper.hasWanted()) {
            return true;
         } else {
            double d0 = entitymovehelper.getWantedX() - EntityOronco.this.getX();
            double d1 = entitymovehelper.getWantedY() - EntityOronco.this.getY();
            double d2 = entitymovehelper.getWantedZ() - EntityOronco.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            return 1.0D > d3 || d3 > 3600.0D;
         }
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         if (EntityOronco.this.getTarget() != null) {
            BlockPos blockpos = EntityOronco.this.blockPosition();
            byte flag = 1;
            double speed = 0.3D;
            if (EntityOronco.this.distanceToSqr(EntityOronco.this.getTarget()) > 400.0D) {
               blockpos = EntityOronco.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.1D;
            } else if (100.0D > EntityOronco.this.distanceToSqr(EntityOronco.this.getTarget())) {
               blockpos = EntityOronco.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.15D;
            }
            for (int i = 0; 3 > i; ++i) {
               BlockPos blockpos1 = blockpos.offset(EntityOronco.this.random.nextInt(15) - 7, EntityOronco.this.random.nextInt(11) - 5, EntityOronco.this.random.nextInt(15) - 7);
               if (flag == 2) {
                  blockpos1 = blockpos.offset(EntityOronco.this.random.nextInt(12) - 2, EntityOronco.this.random.nextInt(10) - 2, EntityOronco.this.random.nextInt(12) - 2);
               } else if (flag == 3) {
                  blockpos1 = blockpos.offset(EntityOronco.this.random.nextInt(8) + 3, EntityOronco.this.random.nextInt(7) + 4, EntityOronco.this.random.nextInt(8) + 3);
               }
               if (EntityOronco.this.level.isEmptyBlock(blockpos1)) {
                  EntityOronco.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
                  if (EntityOronco.this.getTarget() == null) {
                     EntityOronco.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                  }
                  break;
               }
            }
         } else {
            Random random = EntityOronco.this.getRandom();
            double d0 = EntityOronco.this.getX() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d1 = EntityOronco.this.getY() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d2 = EntityOronco.this.getZ() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            EntityOronco.this.getMoveControl().setWantedPosition(d0, d1, d2, 0.3D);
         }
      }
   }
}
package com.example.scapeandrunparasites.entity.monster.awakened;

import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAncient;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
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

public class EntityOroncoAW extends EntityPAncient {
   private static final DataParameter<Boolean> URTEN = EntityDataManager.defineId(EntityOroncoAW.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Boolean> ULTEN = EntityDataManager.defineId(EntityOroncoAW.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Boolean> RATEN = EntityDataManager.defineId(EntityOroncoAW.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Boolean> LATEN = EntityDataManager.defineId(EntityOroncoAW.class, DataSerializers.BOOLEAN);
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityOroncoAW.class, DataSerializers.BYTE);
   private boolean health80;
   private boolean health60;
   private boolean health40;
   private boolean health20;
   private float damageR;
   private int maxY;
   private int minY;
   private EntityAIFlightLimits flightLimit;
   private final ServerBossInfo bossInfo = (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)).setDarkenScreen(false);

   public EntityOroncoAW(EntityType<? extends EntityOroncoAW> type, World worldIn) {
      super(type, worldIn);
      this.damageR = SRPAttributes.ORONCO_ATTACK_DAMAGE;
      this.maxY = 20;
      this.minY = 7;
      this.flightLimit = new EntityAIFlightLimits(this, this.maxY, true);
      this.type = 62;
      this.goalSelector.removeGoal(this.folow);
      this.goalSelector.removeGoal(this.aiWander);
      this.noCulling = true;
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.health80 = true;
      this.health60 = true;
      this.health40 = true;
      this.health20 = true;
   }

   public EntityOroncoAW(World worldIn) {
      this(SRPEntities.ORONCO_AW.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 68;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(2, new AIMoveRandom());
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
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

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.onGround && !this.level.isClientSide) {
         this.moveControl.setWantedPosition(this.getX(), this.getY() + 5.0D, this.getZ(), 0.5D);
      }

      if (!this.level.isClientSide && this.getTarget() != null && this.tickCount % 30 == 0) {
         for (LivingEntity entitylivingbase : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0D, 3.0D, 3.0D))) {
            if (entitylivingbase != this && !(entitylivingbase instanceof EntityParasiteBase)) {
               float f = (float) MathHelper.atan2(entitylivingbase.getZ() - this.getZ(), entitylivingbase.getX() - this.getX());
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
      }

      return flag;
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
      return SRPSounds.ORONCO_HURT.get();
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
   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityOroncoAW vex) {
         super(vex);
      }
      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityOroncoAW.this.getX(), this.wantedY - EntityOroncoAW.this.getY(), this.wantedZ - EntityOroncoAW.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityOroncoAW.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityOroncoAW.this.setDeltaMovement(EntityOroncoAW.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityOroncoAW.this.setDeltaMovement(EntityOroncoAW.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityOroncoAW.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityOroncoAW.this.getDeltaMovement();
                  EntityOroncoAW.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float) Math.PI);
                  EntityOroncoAW.this.yBodyRot = EntityOroncoAW.this.yRot;
               } else {
                  double d2 = EntityOroncoAW.this.getTarget().getX() - EntityOroncoAW.this.getX();
                  double d1 = EntityOroncoAW.this.getTarget().getZ() - EntityOroncoAW.this.getZ();
                  EntityOroncoAW.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityOroncoAW.this.yBodyRot = EntityOroncoAW.this.yRot;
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
         MovementController entitymovehelper = EntityOroncoAW.this.getMoveControl();
         if (!entitymovehelper.hasWanted()) {
            return true;
         } else {
            double d0 = entitymovehelper.getWantedX() - EntityOroncoAW.this.getX();
            double d1 = entitymovehelper.getWantedY() - EntityOroncoAW.this.getY();
            double d2 = entitymovehelper.getWantedZ() - EntityOroncoAW.this.getZ();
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
         if (EntityOroncoAW.this.getTarget() != null) {
            BlockPos blockpos = EntityOroncoAW.this.blockPosition();
            byte flag = 1;
            double speed = 0.3D;
            if (EntityOroncoAW.this.distanceToSqr(EntityOroncoAW.this.getTarget()) > 400.0D) {
               blockpos = EntityOroncoAW.this.getTarget().blockPosition();
               flag = 2;
               speed += 0.1D;
            } else if (100.0D > EntityOroncoAW.this.distanceToSqr(EntityOroncoAW.this.getTarget())) {
               blockpos = EntityOroncoAW.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.15D;
            }
            for (int i = 0; 3 > i; ++i) {
               BlockPos blockpos1 = blockpos.offset(EntityOroncoAW.this.random.nextInt(15) - 7, EntityOroncoAW.this.random.nextInt(11) - 5, EntityOroncoAW.this.random.nextInt(15) - 7);
               if (flag == 2) {
                  blockpos1 = blockpos.offset(EntityOroncoAW.this.random.nextInt(12) - 2, EntityOroncoAW.this.random.nextInt(10) - 2, EntityOroncoAW.this.random.nextInt(12) - 2);
               } else if (flag == 3) {
                  blockpos1 = blockpos.offset(EntityOroncoAW.this.random.nextInt(8) + 3, EntityOroncoAW.this.random.nextInt(7) + 4, EntityOroncoAW.this.random.nextInt(8) + 3);
               }
               if (EntityOroncoAW.this.level.isEmptyBlock(blockpos1)) {
                  EntityOroncoAW.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
                  if (EntityOroncoAW.this.getTarget() == null) {
                     EntityOroncoAW.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                  }
                  break;
               }
            }
         } else {
            Random random = EntityOroncoAW.this.getRandom();
            double d0 = EntityOroncoAW.this.getX() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d1 = EntityOroncoAW.this.getY() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double d2 = EntityOroncoAW.this.getZ() + (double) ((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            EntityOroncoAW.this.getMoveControl().setWantedPosition(d0, d1, d2, 0.3D);
         }
      }
   }
}
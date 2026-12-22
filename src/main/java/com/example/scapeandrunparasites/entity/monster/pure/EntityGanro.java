package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvadeDash;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityWaveShock;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityGanro extends EntityPPure implements EntityCutomAttack, EntityBodyParts {
   private float attackTimer;
   private boolean up;
   public EntityBody tendril1;
   public EntityBody tendril2;
   private byte left1;
   private byte right2;
   private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityGanro.class, DataSerializers.BYTE);
   private int attacking;
   private double targetX;
   private double targetY;
   private double targetZ;
   private boolean skillCharge;
   private int border;
   private boolean skillshockwave;

   public EntityGanro(EntityType<? extends EntityGanro> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.tendril1 = new EntityBody(this, 0.7F, 0.9F, 1.0F, 0.7F, 3.7F, 1, 1, true);
      this.tendril2 = new EntityBody(this, 0.7F, 0.9F, 1.0F, 0.7F, 3.7F, -1, 2, true);
      this.left1 = 1;
      this.right2 = 1;
      this.adaptationCap = 0.95F;
      this.noCulling = true;
      this.skillCharge = false;
   }

   public EntityGanro(World worldIn) {
      this(SRPEntities.GANRO.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 33;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 80, 100, 10, true, 14));
      this.setskillLeapValues(1.2F, 2.5D, 5);
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, (int) (SRPConfig.pureFollow * 0.7D), 2, false, 2));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12D));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3D, false, 8.0D, 4.0D));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 32, 8, true, 1));
      this.goalSelector.addGoal(2, new EntityAIEvadeDash(this, 20, 2, 4, 3.0D, 15));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.GANRO_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.GANRO_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.27D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.GANRO_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.GANRO_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow);
   }

   private void maybeLaunchTarget(Entity target) {
      if (!this.level.isClientSide && target instanceof LivingEntity) {
         if (!(this.getRandom().nextFloat() >= 0.1F)) {
            boolean isPlayer = target instanceof PlayerEntity;
            double BASE_Y = 1.05;
            double VERT = isPlayer ? 0.525 : 1.05;
            double HORIZ = 0.4;
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4) {
               dx = this.getRandom().nextDouble() - (double)0.5F;
               dz = this.getRandom().nextDouble() - (double)0.5F;
               len = Math.sqrt(dx * dx + dz * dz);
            }

            dx /= len;
            dz /= len;
            target.push(dx * 0.4, VERT, dz * 0.4);
            target.hurtMarked = true;
         }
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
         if ((double) this.attackTimer > 1.5D) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
      }

      this.tendril1.tick();
      this.tendril2.tick();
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
      this.entityData.define(CLIMBING, (byte) 0);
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

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         this.maybeLaunchTarget(entityIn);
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
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.GANRO_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.GANRO_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.GANRO_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.ganroOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   public void remove() {
      if (this.tendril1 != null) {
         this.tendril1.remove();
      }

      if (this.tendril2 != null) {
         this.tendril2.remove();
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
         this.level.broadcastEntityEvent(this, (byte) 12);
         boolean flag = false;
         this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(2.0D);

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

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.random.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
      }
      return this.hurt(source, amount * 3.0F);
   }
   @Override
   public void setBodyPartDead(int id) {
      if (this.tendril1.getId() == id) {
         this.tendril1.remove();
      } else if (this.tendril2.getId() == id) {
         this.tendril2.remove();
      }
   }
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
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
   public byte getLeft() {
      return this.left1;
   }
   @OnlyIn(Dist.CLIENT)
   public byte getRight() {
      return this.right2;
   }
   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.left1 = 0;
      } else if (id == 12) {
         this.up = true;
         this.attackTimer = 0.0F;
      } else if (id == 22) {
         this.right2 = 0;
      } else if (id == 100) {
         for (int i = 0; 1 >= i; ++i) {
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
            return this.skillCharge;
         case 2:
            return this.skillshockwave;
         default:
            return super.getFinished(attID);
      }
   }
   @Override
   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillCharge = in;
            return;
         case 2:
            this.skillshockwave = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }
   @Override
   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.charge();
            return;
         case 2:
            this.shockwave();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }
   private void charge() {
      ++this.attacking;
      this.miniCapA = true;
      if (20 > this.attacking) {
         this.level.broadcastEntityEvent(this, (byte) 100);
         if (this.attacking == 2) {
            float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
            this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
         }
         LivingEntity entitylivingbase = this.getTarget();
         if (entitylivingbase == null || !this.onGround || this.isInWater() || entitylivingbase.getY() > this.getY() && entitylivingbase.isOnGround()) {
            this.skillCharge = true;
            this.attacking = 0;
            this.miniCapA = false;
            this.setParasiteStatus(0);
            return;
         }
         if (!entitylivingbase.isAlive()) {
            this.skillCharge = true;
            this.attacking = 0;
            this.miniCapA = false;
            this.setParasiteStatus(0);
            return;
         }
         if (19 >= this.attacking) {
            double dis = (double) this.distanceTo(entitylivingbase);
            this.setParasiteStatus(3);
            this.getNavigation().stop();
            this.targetX = this.getX() + 15.0D * (entitylivingbase.getX() - this.getX()) / dis;
            this.targetY = this.getY() + 15.0D * (entitylivingbase.getY() - this.getY()) / dis;
            this.targetZ = this.getZ() + 15.0D * (entitylivingbase.getZ() - this.getZ()) / dis;
         }
      }
      if (this.attacking == 20) {
         this.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, 3.0D);
      }
      if (this.attacking >= 20) {
         for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0D, 0.0D, 2.0D))) {
            if (mob != this && !(mob instanceof EntityParasiteBase)) {
               float f = (float) MathHelper.atan2(mob.getZ() - this.getZ(), mob.getX() - this.getX());
               EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), f, this, 1.0F, false, 0.5F);
               this.level.addFreshEntity(damage);
            }
         }
      }
      this.skillBreakBlocks();
      if (!this.onGround) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, 1.0D, 0.7D));
      }
      if (this.attacking >= 60 && this.getX() == this.xo && this.getZ() == this.zo) {
         this.attacking = 0;
         this.miniCapA = false;
         this.skillCharge = true;
         this.setParasiteStatus(2);
      }
   }
   private void shockwave() {
      this.setParasiteStatus(100);
      this.getNavigation().stop();
      if (this.border == 0) {
         float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
         this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
         ++this.border;
      } else {
         if (2 >= this.border) {
            this.level.broadcastEntityEvent(this, (byte) 100);
         }
         if (this.tickCount % 20 == 0) {
            ++this.border;
            if (this.getTarget() == null) {
               this.skillshockwave = true;
               this.setParasiteStatus(0);
               this.border = 0;
            } else {
               if (this.border == 2) {
                  this.spawnShock();
                  this.up = true;
                  this.attackTimer = 0.0F;
                  this.level.broadcastEntityEvent(this, (byte) 12);
                  this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
               }
               if (this.border > 3) {
                  this.skillshockwave = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               }
            }
         }
      }
   }
   private void spawnShock() {
      EntityWaveShock wa = new EntityWaveShock(this.level, this);
      wa.setPos(this.getX(), this.getY(), this.getZ());
      if (!wa.level.noCollision(wa, wa.getBoundingBox())) {
         wa.remove();
         this.skillshockwave = true;
         this.setParasiteStatus(0);
         this.border = 0;
      } else {
         wa.setDamages(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.3D, this.MiniDamage, 1, 60);
         this.level.addFreshEntity(wa);
         wa.setTarget(this.getTarget());
      }
   }
}
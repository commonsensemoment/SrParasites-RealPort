package com.example.scapeandrunparasites.entity.monster.derived;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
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
import net.minecraft.util.DamageSource;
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

public class EntityHeblu extends EntityPCosmical implements EntityCutomAttack, EntityBodyParts {
   protected static final DataParameter<Boolean> FLYING = EntityDataManager.defineId(EntityHeblu.class, DataSerializers.BOOLEAN);
   private int flying;
   private float aaa;
   private float sss;
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private EntityBody head;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
   private float headlHealth;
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
      this.killcount = -10.0D;
      this.goalSelector.removeGoal(this.folow);
      this.flying = 0;
      this.skillFlame = false;
      this.leftTendril = new EntityBody(this, 3.3F, 2.5F, 1.0F, 4.1F, 3.3F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 3.3F, 2.5F, 1.0F, 4.1F, 3.3F, -1, 2, true);
      this.head = new EntityBody(this, 2.2F, 2.2F, 1.0F, 4.0F, 2.0F, -1, 3, false, 0.2F);
      this.leftTendrilHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.headlHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.noCulling = true;
   }

   public EntityHeblu(World worldIn) {
      this(SRPEntities.HEBLU.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 309;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3D, false, 8.0D, 6.0D));
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(6, new AIFireballAttack(this));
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
            if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getFlyingState() && this.getTarget() != null) {
               Vector3d motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x, motion.y + 2.5D, motion.z);
            }

            if (this.random.nextInt(9) == 0 && !this.getFlyingState()) {
               this.changeStateTo(true);
               return;
            }
         }

         if (this.flying >= 1) {
            ++this.flying;
         }

         if (this.getFlyingState()) {
            this.aaa += 0.08F;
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

   public float getaaa() {
      return this.aaa;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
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

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   public void changeStateTo(boolean fly) {
      if (1 > this.limit) {
         if (fly) {
            if (!this.getFlyingState()) {
               if (0.0F >= this.leftTendrilHealth || 0.0F >= this.rightTendrilHealth) {
                  return;
               }

               this.moveControl = new AIMoveControl(this);
               this.setParasiteStatus(3);
               this.entityData.set(FLYING, true);
               Vector3d motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x, motion.y + 1.0D, motion.z);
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

   @Override
   public boolean doHurtTarget(Entity entityIn) {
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
   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.MOBSILENCE.get();
   }
   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SoundEvents.ENDER_DRAGON_HURT;
   }
   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }
   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE.get();
   }
   protected SoundEvent getStepSound() {
      return SoundEvents.IRON_GOLEM_STEP;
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
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.leftTendrilHealth = 0.0F;
      } else if (id == 22) {
         this.rightTendrilHealth = 0.0F;
      } else if (id == 33) {
         this.headlHealth = 0.0F;
      } else {
         super.handleEntityEvent(id);
      }
   }
   @Override
   public void move(MoverType type, Vector3d pos) {
      super.move(type, pos);
      this.checkInsideBlocks();
   }
   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte) 0);
      this.entityData.define(FLYING, false);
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
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
      @Override
      public boolean canUse() {
         return EntityHeblu.this.random.nextInt(7) == 0 && EntityHeblu.this.getFlyingState();
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         BlockPos blockpos = EntityHeblu.this.blockPosition();
         byte flag = 1;
         double speed = 0.5D;
         if (EntityHeblu.this.getTarget() != null) {
            if (EntityHeblu.this.distanceToSqr(EntityHeblu.this.getTarget()) > 100.0D) {
               blockpos = EntityHeblu.this.getTarget().blockPosition();
               flag = 2;
            } else if (36.0D > EntityHeblu.this.distanceToSqr(EntityHeblu.this.getTarget())) {
               blockpos = EntityHeblu.this.getTarget().blockPosition();
               flag = 3;
               speed += 0.25D;
            }
         }
         for (int i = 0; 3 > i; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityHeblu.this.random.nextInt(15) - 7, EntityHeblu.this.random.nextInt(11) - 5, EntityHeblu.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityHeblu.this.random.nextInt(6) - 2, EntityHeblu.this.random.nextInt(7) - 2, EntityHeblu.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityHeblu.this.random.nextInt(4) + 3, EntityHeblu.this.random.nextInt(5) + 4, EntityHeblu.this.random.nextInt(4) + 3);
            }
            if (EntityHeblu.this.level.isEmptyBlock(blockpos1)) {
               EntityHeblu.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityHeblu.this.getTarget() == null) {
                  EntityHeblu.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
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
      @Override
      public boolean canUse() {
         return this.parentEntity.getTarget() != null && this.parentEntity.getFlyingState() && this.parentEntity.headlHealth > 0.0F;
      }
      @Override
      public void start() {
         this.attackTimer = 0;
      }
      @Override
      public void stop() {
         this.parentEntity.setAttacking(false);
      }
      @Override
      public void tick() {
         LivingEntity entitylivingbase = this.parentEntity.getTarget();
         double d0 = 64.0D;
         if (entitylivingbase != null) {
            if (4096.0D > entitylivingbase.distanceToSqr(this.parentEntity) && this.parentEntity.canSee(entitylivingbase)) {
               World world = this.parentEntity.level;
               ++this.attackTimer;
               if (this.parentEntity.hasEffect(SRPPotions.RAGE_E.get())) {
                  ++this.attackTimer;
               }
               this.parentEntity.resetIdleTime();
               if (this.attackTimer == 10) {
               }
               if (this.attackTimer == 20) {
                  double d1 = 4.0D;
                  Vector3d vec3d = this.parentEntity.getViewVector(1.0F);
                  double d2 = entitylivingbase.getX() - (this.parentEntity.getX() + vec3d.x * 4.0D);
                  double d3 = entitylivingbase.getBoundingBox().minY + (double) (entitylivingbase.getBbHeight() / 2.0F) - (0.5D + this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F));
                  double d4 = entitylivingbase.getZ() - (this.parentEntity.getZ() + vec3d.z * 4.0D);
                  world.levelEvent((PlayerEntity) null, 1016, this.parentEntity.blockPosition(), 0);
                  EntityProjectileAlafhaBall entitylargefireball = new EntityProjectileAlafhaBall(world, this.parentEntity, d2, d3, d4);
                  entitylargefireball.setPos(this.parentEntity.getX() + vec3d.x * 4.0D, this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F) + 0.5D, this.parentEntity.getZ() + vec3d.z * 4.0D);
                  world.addFreshEntity(entitylargefireball);
                  this.parentEntity.noActionTime = 0;
                  this.attackTimer = -5;
                  for (int i = 0; 2 >= i; ++i) {
                     this.parentEntity.level.addParticle(ParticleTypes.FLAME, this.parentEntity.getX() + vec3d.x * 4.0D, this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F) + 0.5D, this.parentEntity.getZ() + vec3d.z * 4.0D, 0.0D, -1.0D, 0.0D);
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
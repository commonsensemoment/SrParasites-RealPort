package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIFollowBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityWymoAdapted extends EntityPAdapted implements EntityCanHaveBodies, EntityCutomAttack {
   private UUID following;
   private boolean canF;
   private BlockPos digTarget;
   public float diggingModel;
   public final float heightTwo = 2.4F;
   private int bodiesT;
   private int bodiesTOut;
   private float attackTimer;
   private boolean up;
   private static final DataParameter<Byte> PART;
   private static final DataParameter<Boolean> TAIL;
   private static final DataParameter<Boolean> DIG;

   public EntityWymoAdapted(EntityType<? extends EntityWymoAdapted> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.maxUpStep = 1.0F;
      this.canModRender = 1;
      this.borderOrb = -1;
      this.goalSelector.removeGoal(this.folow);
      this.setPathfindingMalus(PathNodeType.WATER, -1.0F);
      this.diggingModel = 0.0F;
      this.canF = true;
      this.bodiesT = 0;
   }
   
   public EntityWymoAdapted(World worldIn) {
      this(SRPEntities.WYMOADAPTED.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 57;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(PART, (byte)0);
      this.entityData.define(TAIL, false);
      this.entityData.define(DIG, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new EntityAIFollowBodies(this, (double)1.9F, 0.32, 5, (double)10000.0F, 140));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, (double)0.0F, (double)4.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      this.handleDigging();
      if (this.up) {
         this.attackTimer = (float)((double)this.attackTimer + 0.3);
         if ((double)this.attackTimer > (double)1.5F) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float)((double)this.attackTimer - 0.2);
      }

   }

   public boolean isPersistenceRequired() {
      return super.isPersistenceRequired() && this.following == null;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (this.getDigging()) {
         return false;
      } else {
         boolean flag = super.doHurtTarget(entityIn);
         if (flag) {
         }

         return flag;
      }
   }

   public boolean attackEntityAsMobAOE(Entity entityIn) {
      this.up = true;
      this.attackTimer = 0.0F;
      this.level.broadcastEntityEvent(this, (byte)12);
      boolean flag = false;
      this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + (double)1.0F, entityIn.getY() + (double)1.0F, entityIn.getZ() + (double)1.0F)).inflate((double)1.5F);

      for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
         if (!(mob instanceof EntityParasiteBase) && this.canSee(mob) && this.doHurtTarget(mob)) {
            flag = true;
         }
      }

      return flag;
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.madeRng = 0;
      if (source == DamageSource.IN_WALL) {
         return false;
      } else if (this.bodiesT - 1 >= this.getBodyNumber()) {
         return false;
      } else {
         boolean flag = super.hurt(source, amount);
         if (flag && this.following != null) {
            Entity follo = this.getFather(this.following);
            if (follo == null) {
               this.following = null;
               return flag;
            }

            if (!follo.isAlive()) {
               this.following = null;
               return flag;
            }

            follo.hurt(source, amount * 0.5F);
         }

         return flag;
      }
   }

   protected void attackEntityFromCap(int go) {
      if (this.getBodyNumber() == 0) {
         super.attackEntityFromCap(go);
      }
   }

   public void push(Entity entityIn) {
      if (!this.getDigging()) {
         super.push(entityIn);
      }
   }

   public float getStandingEyeHeight() {
      return 1.0F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AWYMO_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AWYMO_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.AWYMO_DEATH.get();
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SRPSounds.MOBSILENCE.get(), 0.15F, 1.0F);
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      return floo;
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnEffectsGore() {
      for(int i = 0; i <= 60; ++i) {
         if (i % 4 == 0) {
            this.spawnParticles(SRPEnumParticle.GCLOUD, 150, 0, 0);
         }

         if (i % 5 == 0) {
            this.spawnParticles(SRPEnumParticle.GSPLASH, 2, -1, -1);
         }
      }

   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      if (this.following != null) {
         compound.putUUID("wormhead", this.following);
      }

      compound.putBoolean("wormcanf", this.canF);
      compound.putByte("wormpart", this.getBodyNumber());
      compound.putBoolean("wormtail", this.getBodyTail());
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.hasUUID("wormhead")) {
         this.following = compound.getUUID("wormhead");
      }

      if (compound.contains("wormcanf", 99)) {
         this.canF = compound.getBoolean("wormcanf");
      }

      if (compound.contains("wormpart", 99)) {
         this.setBodyNumber(compound.getByte("wormpart"));
      }

      if (compound.contains("wormtail", 99)) {
         this.setBodyTail(compound.getBoolean("wormtail"));
      }

   }

   public void skillBreakBlocks() {
      if (this.getBodyNumber() == 0) {
         super.skillBreakBlocks();
      }

   }

   public void killed(LivingEntity entityLivingIn) {
      if (this.getBodyNumber() == 0) {
         super.killed(entityLivingIn);
      } else {
         EntityParasiteBase head = this.getHead();
         if (head != null) {
            head.setKillC((double)1.0F);
         }

      }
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

   public void setTarget(LivingEntity entitylivingbaseIn) {
      if (this.getBodyNumber() == 0) {
         super.setTarget(entitylivingbaseIn);
      }

   }

   public void setTargetPos(BlockPos in) {
      this.digTarget = in;
   }

   public BlockPos getTargetPos() {
      return this.digTarget;
   }

   public boolean getDigging() {
      return (Boolean)this.entityData.get(DIG);
   }

   public void setDigging(boolean in) {
      if (in) {
         this.playSound(SRPSounds.AWYMO_DIG.get(), 2.0F, this.getVoicePitch());
      }

      this.entityData.set(DIG, in);
   }

   public float getDigModel() {
      return this.diggingModel;
   }

   public int getBodiesT() {
      return this.bodiesT;
   }

   public void setBodiesT(int in) {
      this.bodiesT = in;
   }

   public byte getBodyNumber() {
      return (Byte)this.entityData.get(PART);
   }

   public void setBodyNumber(int texture) {
      this.entityData.set(PART, (byte)texture);
   }

   public boolean getBodyTail() {
      return (Boolean)this.entityData.get(TAIL);
   }

   public void setBodyTail(boolean in) {
      this.entityData.set(TAIL, in);
   }

   public void setFollowing(EntityCanHaveBodies in) {
      if (in != null) {
         this.following = in.getEntity().getUUID();
      }
   }

   public UUID getFollowing() {
      return this.following;
   }

   public int getBodyLength() {
      return 4;
   }

   public EntityCanHaveBodies getAnotherBody(World in) {
      return new EntityWymoAdapted(in);
   }

   public void copyCopy(EntityCanHaveBodies in) {
      this.copyPosition(in.getEntity());
      this.getY() += (double)0.5F;
   }

   public Entity getEntity() {
      return this;
   }

   public void onSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      this.finalizeSpawn(difficulty, livingdata);
   }

   public void setCanF(boolean in) {
      this.canF = in;
   }

   public boolean getCanF() {
      return this.canF;
   }

   public void bodyPartEffect() {
      if (!this.getDigging()) {
         if (this.getBodyNumber() >= 1 && this.getBodyNumber() <= 3) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.blockPosition())).inflate((double)5.0F);

            for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if (!(mob instanceof EntityParasiteBase)) {
                  if (mob instanceof PlayerEntity) {
                     PlayerEntity player = (PlayerEntity)mob;
                     if (player.isCreative()) {
                        continue;
                     }
                  }

                  if (this.attackEntityAsMobAOE(mob)) {
                     return;
                  }
               }
            }
         }

      }
   }

   private void spawnGroundParticles() {
      BlockState state = this.level.getBlockState(this.blockPosition().below());
      if (state.getBlock() != Blocks.AIR) {
         int id = Block.getId(state);

         for(int i = 0; i < 15; ++i) {
            this.level.addParticle(ParticleTypes.BLOCK_CRACK, this.getX() + (double)(this.random.nextFloat() * this.orbHeight * 3.0F) - (double)this.orbHeight, this.getY(), this.getZ() + (double)(this.random.nextFloat() * this.orbHeight * 3.0F) - (double)this.orbHeight, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, new int[]{id});
         }
      }

   }

   public double getKillPoints() {
      return this.killcount;
   }

   public EntityParasiteBase getEvolution(World in) {
      return null;
   }

   public EntityParasiteBase getHead() {
      if (this.following != null) {
         EntityCanHaveBodies follo = (EntityCanHaveBodies)this.getFather(this.following);
         if (follo == null) {
            return null;
         } else {
            return !follo.getEntity().isAlive() ? null : follo.getHead();
         }
      } else {
         return this;
      }
   }

   public Entity getFather(UUID uuid) {
      List<Entity> serverList = this.level.field_72996_f;

      for(int x = 0; x < serverList.size(); ++x) {
         if (uuid.equals(((Entity)serverList.get(x)).getUUID())) {
            return (Entity)serverList.get(x);
         }
      }

      return null;
   }

   public void handleDigging() {
      if (this.getDigging()) {
         this.bodiesTOut = 0;
         if (this.getBodyNumber() == 0) {
            this.spawnGroundParticles();
            if (this.height > 0.25F) {
               this.refreshDimensions(this.orbHeight, this.height - 0.15F);
            }

            if (this.diggingModel < 2.4F) {
               this.diggingModel += 0.08F;
            }
         } else {
            if (this.srpTicks == 10) {
               ++this.bodiesT;
            }

            if (this.bodiesT >= this.getBodyNumber()) {
               this.spawnGroundParticles();
               if (this.height > 0.25F) {
                  this.refreshDimensions(this.orbHeight, this.height - 0.15F);
               }

               if (this.diggingModel < 2.4F) {
                  this.diggingModel += 0.08F;
               }
            }
         }
      } else {
         this.bodiesT = 0;
         if (this.getBodyNumber() == 0) {
            if (this.height < 1.2F) {
               this.refreshDimensions(this.orbHeight, this.height + 0.13F);
               this.spawnGroundParticles();
            }

            if (this.diggingModel >= 0.0F) {
               this.diggingModel -= 0.08F;
            }
         } else if (this.getX() != this.xo && this.getZ() != this.zo) {
            if (this.height < 1.2F) {
               this.refreshDimensions(this.orbHeight, this.height + 0.13F);
               this.spawnGroundParticles();
            }

            if (this.diggingModel >= 0.0F) {
               this.diggingModel -= 0.08F;
            }
         }
      }

   }

   static {
      PART = EntityDataManager.defineId(EntityWymoAdapted.class, DataSerializers.BYTE);
      TAIL = EntityDataManager.defineId(EntityWymoAdapted.class, DataSerializers.BOOLEAN);
      DIG = EntityDataManager.defineId(EntityWymoAdapted.class, DataSerializers.BOOLEAN);
   }
}

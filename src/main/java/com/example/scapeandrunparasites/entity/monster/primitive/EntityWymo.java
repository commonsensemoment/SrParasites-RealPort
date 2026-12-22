package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIFollowBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityWymoAdapted;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityWymo extends EntityPPrimitive implements EntityCanHaveBodies, EntityCutomAttack {
    private static final DataParameter<Boolean> UP = EntityDataManager.defineId(EntityWymo.class, DataSerializers.BOOLEAN);
    private float attackTimer;
    private boolean up;
   private static final DataParameter<Byte> PART;
   private static final DataParameter<Boolean> TAIL;
   private static final DataParameter<Boolean> DIG;
    private float currentHeight = 0.25F;

   public EntityWymo(EntityType<? extends EntityWymo> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.canModRender = 1;
      this.borderOrb = -1;
      this.goalSelector.removeGoal(this.folow);
      this.setPathfindingMalus(PathNodeType.WATER, -1.0F);
      this.diggingModel = 0.0F;
      this.canF = true;
      this.bodiesT = 0;
   }

    public EntityWymo(World worldIn) {
        this(SRPEntities.WYMO.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 37;
    }

    @Override
    protected void registerGoals() {
      this.goalSelector.addGoal(1, new EntityAIFollowBodies(this, (double)1.7F, 0.26, 10, SRPConfig.adaptedKills, 200));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, (double)0.0F, (double)3.0F));
    }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(PART, (byte)0);
      this.entityData.define(TAIL, false);
      this.entityData.define(DIG, false);
   }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(0.9F, this.currentHeight);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.WYMO_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.WYMO_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.WYMO_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.WYMO_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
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

    private void checkBurrowed() {
        if (this.getBurrowed()) {
            if (3.0F > this.currentHeight) {
                this.currentHeight += 0.13F;
                this.refreshDimensions();
            }

            if (this.buried >= 0.0F) {
                this.buried -= 0.18F;
                this.spawnGroundParticles();
                this.open = false;
            } else {
                this.open = true;
            }
        } else {
            if (this.currentHeight > 0.25F) {
                this.currentHeight -= 0.15F;
                this.refreshDimensions();
            }

            if (4.6F > this.buried) {
                this.buried += 0.18F;
                this.spawnGroundParticles();
                this.open = false;
            }
        }
    }

    private void checkSpeed() {
        if (!this.level.isClientSide) {
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (this.getTarget() != null) {
                if (1.0D >= this.distanceToSqr(this.getTarget())) {
                    this.setParasiteStatus(3);
                    this.setBurrowed(true);
                    if (speed != null) speed.setBaseValue(0.0D);
                    this.buriedC = 40;
                } else if (0 >= this.buriedC) {
                    this.setParasiteStatus(0);
                    this.setBurrowed(false);
                    if (speed != null) speed.setBaseValue(0.26D);
                }
            } else if (this.getBurrowed() && 0 >= this.buriedC) {
                this.setParasiteStatus(0);
                this.setBurrowed(false);
                if (speed != null) speed.setBaseValue(0.26D);
            }
        }
    }

    private void spawnGroundParticles() {
        BlockState state = this.level.getBlockState(this.blockPosition().below());
        if (state.getBlock() != Blocks.AIR) {
            for (int i = 0; 15 > i; ++i) {
                this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, state), this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 3.0F) - (double) this.getBbWidth(), this.getY(), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 3.0F) - (double) this.getBbWidth(), this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
            }
        }
    }

   public double getKillPoints() {
      return this.killcount;
   }

   public EntityParasiteBase getEvolution(World in) {
      return new EntityWymoAdapted(in);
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
      PART = EntityDataManager.defineId(EntityWymo.class, DataSerializers.BYTE);
      TAIL = EntityDataManager.defineId(EntityWymo.class, DataSerializers.BOOLEAN);
      DIG = EntityDataManager.defineId(EntityWymo.class, DataSerializers.BOOLEAN);
   }

    private void teleportByGround() {
        if (this.srpTicks == 10 && !this.getBurrowed() && this.random.nextInt(3) == 0 && 0.25F >= this.currentHeight) {
            LivingEntity target = this.getTarget();
            if (target != null && target.distanceToSqr(this) > 49.0D && ParasiteEventEntity.teleportDigging(this, 10.0F, target.blockPosition(), 4, 1)) {
                this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 10, 30, false, false));
            }
        }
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

    @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (this.getDigging()) {
         return false;
      } else {
            boolean flag = super.doHurtTarget(entityIn);
            if (flag) {
            }
            return flag;
            if (speed != null) speed.setBaseValue(0.0D);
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
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.0F;
    }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SoundEvents.ZOMBIE_VILLAGER_STEP, 0.15F, 1.0F);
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
    public boolean getBurrowed() {
        return this.entityData.get(UP);
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return SRPSounds.MOBSILENCE.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.MOBSILENCE.get();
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
         this.playSound(SRPSounds.WYMO_DIG.get(), 2.0F, this.getVoicePitch());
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
      return 2;
   }

   public EntityCanHaveBodies getAnotherBody(World in) {
      return new EntityWymo(in);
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
         if (this.getBodyNumber() == 1) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.blockPosition())).inflate((double)3.0F);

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
   private UUID following;
   private boolean canF;
   private BlockPos digTarget;
   public float diggingModel;
   public final float heightTwo = 2.4F;
   private int bodiesT;
   private int bodiesTOut;
}

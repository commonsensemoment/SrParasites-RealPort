package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanPullMobs;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.PathNavigateClimberStatus;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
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
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityRanrac extends EntityPPrimitive implements EntityCanPullMobs {
    private static final DataParameter<Integer> TARGET_ENTITY = EntityDataManager.defineId(EntityRanrac.class, DataSerializers.INT);
    private LivingEntity targetedEntity;
    private int pulling;
    private boolean canPull;
   private EntityHitbox head;
   private EntityHitbox abdomen;
    private static final DataParameter<Byte> CLIMBING = EntityDataManager.defineId(EntityRanrac.class, DataSerializers.BYTE);
    private int border;
    private boolean skillpulling;

   public EntityRanrac(EntityType<? extends EntityRanrac> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.canPull = true;
      this.head = new EntityHitbox(this, 1.6F, 0.8F, 1.0F, 0.7F, 0.6F, 1.25F);
      this.abdomen = new EntityHitbox(this, -1.6F, 0.8F, 1.3F, 0.9F, 1.5F, 0.5F);
      this.hitboxes = new EntityHitbox[]{this.head, this.abdomen};
   }

    public EntityRanrac(World worldIn) {
        this(SRPEntities.RANRAC.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 38;
    }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 300, 7, true, 1));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 5.0F, true));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.RANRAC_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.RANRAC_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.RANRAC_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.RANRAC_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TARGET_ENTITY, 0);
        this.entityData.define(CLIMBING, (byte) 0);
    }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityRanracAdapted(this.level), true, true);
      }

      if (!this.level.isClientSide) {
         if (!this.canPull) {
            --this.pulling;
            if (this.pulling == 0) {
               this.canPull = true;
            }
         }

         if (this.getTarget() != null) {
            if (!this.getTarget().isAlive()) {
               this.setTarget((LivingEntity)null);
               this.setTargetedEntity(0);
            } else if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) > (double)0.0F && this.canPull && this.getTargetedEntity() != null) {
               this.getTarget().addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 3, false, false));
               this.getTarget().addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 3, false, false));
               this.getLookControl().setLookAt(this.getTargetedEntity(), 30.0F, 30.0F);
               if (this.srpTicks == 5 || this.srpTicks == 15) {
                  this.lookAt(this.getTargetedEntity());
               }

               this.setParasiteStatus(3);
               if (this.srpTicks == 10 && this.getTarget() instanceof ServerPlayerEntity) {
                  SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(250, 0, true, false, 4.0F), (ServerPlayerEntity)this.getTarget());
               }

               ++this.pulling;
               if (this.pulling > 200) {
                  this.setTargetedEntity(0);
                  this.canPull = false;
               }
            } else {
               this.setTargetedEntity(0);
            }
         } else {
            this.setTargetedEntity(0);
         }
      }

      if (this.getTargetedEntity() != null && this.distanceToSqr(this.getTargetedEntity()) > (double)0.0F) {
         LivingEntity target = this.getTargetedEntity();
         target.stopRiding();
         double str = 0.4;
         double deltaX = this.getX() - target.getX();
         double deltaY = this.getY() - target.getY();
         double deltaZ = this.getZ() - target.getZ();
         str = 0.15;
         double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
         if (distance == (double)0.0F) {
            return;
         }

         deltaX /= distance;
         deltaY /= distance;
         deltaZ /= distance;
         target.xd += deltaX * str;
         target.yd += deltaY * str;
         target.zd += deltaZ * str;
      }

      if (!this.level.isClientSide) {
         this.setBesideClimbableBlock(this.horizontalCollision);
      }

   }

   protected void handleParasiteStatus() {
      int k = this.getParasiteStatus();
      if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2 || k == 3) {
         if (this.getAttackCooldownAni() != 0) {
            int i = this.getAttackCooldownAni() - 1;
            this.setAttackCooldownAni(i);
         }

         if (k == 1 || k == 2 || k == 3) {
            if (this.getTarget() != null) {
               if (!this.getTarget().isAlive()) {
                  this.setTarget((LivingEntity)null);
                  this.setParasiteStatus(0);
               } else if (!this.canPull) {
                  this.setParasiteStatus(Math.min(k, 2));
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }

    @Override
    protected void doPush(Entity entityIn) {
        super.doPush(entityIn);
        if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
        }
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

   public void setTargetedEntity(int entityId) {
      if (this.canPull || entityId == 0) {
         this.pulling = 0;
         this.canPull = true;
         this.entityData.set(TARGET_ENTITY, entityId);
      }
   }
    public boolean hasTargetedEntity() {
        return this.canPull && this.entityData.get(TARGET_ENTITY) != 0;
    }

   public LivingEntity getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.level.isClientSide) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(TARGET_ENTITY));
            if (entity instanceof LivingEntity) {
               this.targetedEntity = (LivingEntity)entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   public void setPStatus(int in) {
      this.setParasiteStatus(in);
   }

   public void setPullingMobEffects(LivingEntity mob) {
      mob.addEffect(new EffectInstance(Effects.WEAKNESS, 60, 3, false, false));
   }

   public int getAcceleration() {
      return 2;
   }

   public boolean checkAttackTarget(LivingEntity check) {
      return this.getTarget() == check;
   }

   public void push(Entity entityIn) {
      if (this.getTargetedEntity() != entityIn) {
         super.push(entityIn);
      }
   }
    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (TARGET_ENTITY.equals(key)) {
            this.targetedEntity = null;
        }
    }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
         switch (this.getSkin()) {
            case 5:
               SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 40, 0);
               break;
            case 6:
               SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 40, 0);
         }
      }

      return flag;
   }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.5F;
    }
    @Override
    public void die(DamageSource cause) {
        if (!this.level.isClientSide) {
            if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
                super.die(cause);
            } else if (1 > ParasiteEventWorld.numberofColonies(this.level) && !this.canChangeVariant) {
                super.die(cause);
            } else {
                ParasiteEventEntity.checkColony(this.level, cause, this);
                ParasiteEventEntity.spawnNext(this, new EntityLesh(this.level), true, false);
            }
        }
    }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityRanracAdapted(this.level), true, true);
        }
    }
    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        boolean flag = super.scaryOrbEffect(in, mobs);
        if (flag) {
            ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.arachnidaOrbEffects, mobs);
        }
        return flag;
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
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
    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillpulling;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillpulling = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.pullingE();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void pullingE() {
        if (this.onGround && this.canPull) {
            if (this.hasTargetedEntity()) {
                this.skillpulling = true;
                this.border = 0;
            } else {
                this.setParasiteStatus(11);
                this.getNavigation().stop();
                if (this.tickCount % 20 == 0) {
                    ++this.border;
                    if (this.getTarget() == null || !this.canSee(this.getTarget())) {
                        this.skillpulling = true;
                        this.setParasiteStatus(0);
                        this.border = 0;
                    } else {
                  this.lookAt(this.getTarget());
                        LivingEntity entitylivingbase = this.getTarget();
                        Vector3d vec3d = this.getViewVector(1.0F);
                        double d2 = entitylivingbase.getX() - (this.getX() + vec3d.x);
                        double d3 = entitylivingbase.getBoundingBox().maxY + (double) (entitylivingbase.getBbHeight() + 0.8F) - (0.5D + this.getY() + (double) this.getBbHeight());
                        double d4 = entitylivingbase.getZ() - (this.getZ() + vec3d.z);
                  EntityProjectilePullball entitylargefireball = new EntityProjectilePullball(this.level, this, d2, d3, d4);
                        ball.setPos(this.getX() + vec3d.x, this.getY() + (double) this.getEyeHeight() - 0.2D, this.getZ() + vec3d.z);
                        this.level.addFreshEntity(ball);
                        if (this.border > 5) {
                            this.skillpulling = true;
                            this.setParasiteStatus(0);
                            this.border = 0;
                            this.pulling = 60;
                        }
                    }
                }
            }
        } else {
            this.skillpulling = true;
            this.setParasiteStatus(0);
            this.border = 0;
        }
    }
    public void resetPullSkill() {
        this.skillpulling = true;
        this.border = 0;
    }
}

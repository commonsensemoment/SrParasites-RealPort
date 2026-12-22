package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAIGiveEffectsArea;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityBanoAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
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
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityBano extends EntityPPrimitive {
   private float body = 0.0F;

   public EntityBano(EntityType<? extends EntityBano> type, World worldIn) {
      super(type, worldIn);
   }

   public EntityBano(World worldIn) {
      this(SRPEntities.BANO.get(), worldIn);
   }

   protected boolean canRandomBlock() {
      return false;
   }

   @Override
   public int getParasiteIDRegister() {
      return 17;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
      this.goalSelector.addGoal(3, new EntityAIGiveEffectsArea(this, SRPAttributes.ZETMO_CD, SRPAttributes.ZETMO_RANGE, SRPConfigMobs.zetmoEffects));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.ZETMO_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.ZETMO_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.19D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.ZETMO_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ZETMO_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.getParasiteStatus() == 15) {
         this.setBODY(0.07F);
      } else {
         this.setBODY(-0.07F);
      }

      if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityBanoAdapted(this.level), true, true);
      }
   }

   @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity && this.getSkin() == 5) {
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
      }
      return flag;
   }

   @Override
   protected void doPush(Entity entityIn) {
      super.doPush(entityIn);
      if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.7F;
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

   public float getBODY() {
      return this.body;
   }

   public void setBODY(float in) {
      in += this.getBODY();
      if (in > 1.9F) {
         in = 1.9F;
      }
      if (0.0F > in) {
         in = 0.0F;
      }
      this.body = in;
   }

   @Override
   public void killed(ServerWorld world, LivingEntity entityLivingIn) {
      super.killed(world, entityLivingIn);
      this.particleStatus((byte) 5);
      if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityBanoAdapted(this.level), true, true);
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ZETMO_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ZETMO_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ZETMO_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.zetmoOrbEffects, mobs);
      }
      return flag;
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(2)) {
            case 0:
               this.setSkin(5);
               break;
            case 1:
               this.setSkin(7);
               break;
         }
      }
      return floo;
   }

   static class AITentaclePull extends Goal {
      private final EntityBano parentEntity;

      public AITentaclePull(EntityBano ghast) {
         this.parentEntity = ghast;
      }

      @Override
      public boolean canUse() {
         return this.parentEntity.getTarget() != null || this.parentEntity.getBODY() != 0.0F;
      }

      @Override
      public void stop() {
         this.parentEntity.setParasiteStatus(0);
      }

      @Override
      public void tick() {
         LivingEntity entitylivingbase = this.parentEntity.getTarget();
         if (entitylivingbase == null || !entitylivingbase.isAlive()) {
            this.parentEntity.setParasiteStatus(0);
         } else {
            if (169.0D > entitylivingbase.distanceToSqr(this.parentEntity) && this.parentEntity.canSee(entitylivingbase)) {
               this.parentEntity.setParasiteStatus(15);
               if (64.0D > entitylivingbase.distanceToSqr(this.parentEntity) && entitylivingbase.distanceToSqr(this.parentEntity) > 4.0D && this.parentEntity.tickCount % 20 == 0) {
                  float f = (float) MathHelper.atan2(entitylivingbase.getZ() - this.parentEntity.getZ(), entitylivingbase.getX() - this.parentEntity.getX());
                  EntityDamage entityevokerfangs = new EntityDamage(this.parentEntity.level, entitylivingbase.getX(), entitylivingbase.getY(), entitylivingbase.getZ(), f, this.parentEntity, 1.0F, true, 1.0F);
                  this.parentEntity.level.addFreshEntity(entityevokerfangs);
               }
            } else {
               this.parentEntity.setParasiteStatus(0);
            }
         }
      }
   }
}
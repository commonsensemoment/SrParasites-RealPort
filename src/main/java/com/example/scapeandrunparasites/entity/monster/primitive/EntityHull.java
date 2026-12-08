package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
public class EntityHull extends EntityPPrimitive {
   private int timer = 0;
   private static final DataParameter CAM = EntityDataManager.defineId(EntityHull.class, DataSerializers.BOOLEAN);
   public EntityHull(EntityType<? extends EntityHull> type, World worldIn) {
      super(type, worldIn);
   }
   public EntityHull(World worldIn) {
      this(SRPEntities.HULL.get(), worldIn);
   }
   @Override
   public int getParasiteIDRegister() {
      return 7;
   }
   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CAM, false);
   }
   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095D));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 40, 5, 8));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 8.0D, 6));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }
   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.HULL_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.HULL_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.35D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HULL_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HULL_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
   }
   @Override
   public void aiStep() {
      super.aiStep();
      if (this.srpTicks == 10 && !this.level.isClientSide) {
         float currentH = this.getHealth() / this.getMaxHealth();
         if (this.getSSS()) {
            this.addEffect(new EffectInstance(Effects.INVISIBILITY, 25, 0, false, false));
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 25, 2, false, false));
            if (this.tickCount % 2 == 0) {
               this.playSound(SRPSounds.HULL_C.get(), 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }
            if (SRPConfigMobs.hullNeededHealth > (double) currentH) {
               this.setSSS(false);
            }
         } else if ((double) currentH >= SRPConfigMobs.hullNeededHealth) {
            ++this.timer;
            if ((float) this.timer > SRPConfigMobs.hullNeededTime) {
               this.setSSS(true);
               this.particleStatus((byte) 6);
               this.timer = 0;
            }
         }
      }
      if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityHullAdapted(this.level), true, true);
      }
   }
   @Override
   public boolean hurt(DamageSource source, float amount) {
      this.setSSS(false);
      this.timer = 0;
      return super.hurt(source, amount);
   }
   @Override
   public boolean doHurtTarget(Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && this.getSSS()) {
         ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
         float f = (dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F) * SRPConfigMobs.hullStealthDamageMultiplier;
         if (entityIn instanceof LivingEntity) {
            f += EnchantmentHelper.getDamageBonus(this.getMainHandItem(), ((LivingEntity) entityIn).getMobType());
         }
         entityIn.hurt(DamageSource.mobAttack(this), f);
         this.setSSS(false);
         this.timer = 0;
      }
      return flag;
   }
   @Override
   public boolean attackEntityAsMobMinimum(LivingEntity entityIn) {
      boolean flag = super.attackEntityAsMobMinimum(entityIn);
      if (flag && this.getSSS()) {
         this.setSSS(false);
         this.timer = 0;
      }
      return flag;
   }
   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.0F;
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
   public boolean getSSS() {
      return (Boolean) this.entityData.get(CAM);
   }
   public void setSSS(boolean in) {
      this.entityData.set(CAM, in);
   }
   @Override
   public void killed(ServerWorld world, LivingEntity entityLivingIn) {
      super.killed(world, entityLivingIn);
      this.particleStatus((byte) 5);
      if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityHullAdapted(this.level), true, true);
      }
   }
   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() == 0 && !this.hasEffect(Effects.INVISIBILITY) ? SRPSounds.HULL_GROWL.get() : SRPSounds.MOBSILENCE.get();
   }
   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.HULL_HURT.get();
   }
   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.HULL_DEATH.get();
   }
   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.hullOrbEffects, mobs);
      }
      return flag;
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
   }
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         this.setSkin(7);
      }
      return floo;
   }
}
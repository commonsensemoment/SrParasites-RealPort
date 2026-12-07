package com.example.scapeandrunparasites.entity.monster.deterrent;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.pure.EntityEsor;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

public class EntityUnvo extends EntityPStationary implements EntityCanShoot {
   public EntityUnvo(EntityType<? extends EntityUnvo> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = SRPAttributes.XP_ADAPTED * 2;
      this.type = 40;
      this.buriedT = 5.1D;
      this.damageCap = SRPConfig.turretCap;
      this.pointCap = SRPConfig.turretPointCap;
      this.pointReduction = SRPConfig.turretPointRed;
      this.chanceLearn = SRPConfig.turretChanceLe;
      this.chanceLearnFire = SRPConfig.turretChanceLeFire;
      this.DamageTypeCap = SRPConfig.turretPointDamCap;
      this.MiniDamage = SRPConfig.turretMinDamage;
      this.regen = SRPConfig.turretRegen;
   }

   public EntityUnvo(World worldIn) {
      this(SRPEntities.UNVO.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 30;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(2, new EntityAIAttackProjectile(this, 20, 1, 3));
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, false));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.UNVO_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.UNVO_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.UNVO_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.turretFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
   }

   @Override
   public double getMyRidingOffset() {
      return this.getVehicle() != null && this.getVehicle() instanceof EntityEsor ? 1.0D : super.getMyRidingOffset();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 3.6F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.UNVO_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.UNVO_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.UNVO_DEATH.get();
   }

   @Override
   public DamagingProjectileEntity getProj(double accelX, double accelY, double accelZ) {
      this.playSound(SRPSounds.EMANA_SHOOTING.get(), 2.0F, 1.0F);
      LivingEntity entitylivingbase = this.getTarget();
      if (entitylivingbase != null) {
         accelY = entitylivingbase.getBoundingBox().minY + (double) (entitylivingbase.getBbHeight() / 4.0F) - (1.0D + this.getY() + (double) (this.getBbHeight() / 2.0F));
      }
      EntityProjectileSpineball ball = new EntityProjectileSpineball(this.level, this, accelX, accelY, accelZ, SRPAttributes.UNVO_RANGE_ATTACK_DAMAGE);
      ball.setDurationAmplifier(SRPConfigMobs.unvoPoisonDuration, SRPConfigMobs.unvoPoisonAmplifier);
      ball.setGearDamage(SRPConfigMobs.unvoGearD);
      return ball;
   }

   @Override
   public void playProjSound() {
      this.playSound(SRPSounds.UNVO_SHOOTING.get(), 2.0F, 1.0F);
   }
}

package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPRooter;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Arrays;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityLeem extends EntityPRooter {
   public EntityLeem(EntityType<? extends EntityLeem> type, World worldIn) {
      super(type, worldIn);
      this.buriedT = 2.6;
      this.xpReward = SRPAttributes.XP_INFECTED * 2;
      this.buried = 0.1;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussiCap;
      this.pointCap = SRPConfig.nexussiPointCap;
      this.pointReduction = SRPConfig.nexussiPointRed;
      this.chanceLearn = SRPConfig.nexussiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiPointDamCap;
      this.stage = 1;
      this.totalP = SRPConfigMobs.leemlimit;
      this.mobID = new int[SRPConfigMobs.leemlimit];
      this.mobPT = new int[SRPConfigMobs.leemlimit];
      this.leemRange = SRPConfigMobs.leemRange;
      this.leemRangeEffect = SRPConfigMobs.leemRangeEffect;
      this.leemBalls = SRPConfigMobs.leemlimit;
      this.leemCooldownReset = SRPConfigMobs.leemCooldown;
      Arrays.fill(this.mobID, -777);
      this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
      this.valueEvDeath = SRPConfig.nexussiLoosingEPValue;
   }

   public EntityLeem(World worldIn) {
      this(SRPEntities.LEEM.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 310;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 1, (byte) 3));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROL_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.VENKROL_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROL_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.4F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.VENKROL_ATTACK_DAMAGE;
   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARANEXUSID, SRPConfigSystems.chanceEventParaNexusID, 0, (BlockPos)null);
      return super.onDeathDislo(cause);
   }
}

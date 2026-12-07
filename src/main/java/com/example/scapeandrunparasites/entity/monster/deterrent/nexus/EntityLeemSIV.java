package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPRooster;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

public class EntityLeemSIV extends EntityPRooster implements EntityBodyParts {
   private EntityBody head;

   public EntityLeemSIV(EntityType<? extends EntityLeemSIV> type, World worldIn) {
      super(type, worldIn);
      this.buriedT = 2.6D;
      this.noCulling = true;
      this.xpReward = SRPAttributes.XP_ADAPTED * 4;
      this.buried = 0.1D;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussiCap;
      this.pointCap = SRPConfig.nexussiPointCap;
      this.pointReduction = SRPConfig.nexussiPointRed;
      this.chanceLearn = SRPConfig.nexussiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiPointDamCap;
      this.stage = 4;
      this.xpReward = SRPAttributes.XP_INFECTED * 2;
      this.totalP = SRPConfigMobs.leemsivlimit;
      this.mobID = new int[SRPConfigMobs.leemsivlimit];
      this.mobPT = new int[SRPConfigMobs.leemsivlimit];
      this.leemRange = SRPConfigMobs.leemsivRange;
      this.leemRangeEffect = SRPConfigMobs.leemsivRangeEffect;
      this.leemBalls = SRPConfigMobs.leemsivlimit;
      this.leemCooldownReset = SRPConfigMobs.leemsivCooldown;

      for (int i = 0; i < this.mobID.length; ++i) {
         this.mobID[i] = -777;
      }

      this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
      this.head = new EntityBody(this, 5.2F, 5.3F, 1.0F, 0.0F, 5.45F, -1, 1, false, 0.2F);
      this.valueEvDeath = SRPConfig.nexussivLoosingEPValue;
   }

   public EntityLeemSIV(World worldIn) {
      this(SRPEntities.LEEMSIV.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 313;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 1));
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
      this.head.tick();
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.random.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
      }

      return this.hurt(source, amount * 3.0F);
   }

   @Override
   public void remove() {
      if (this.head != null) {
         this.head.remove();
      }

      super.remove();
   }

   @Override
   public void setBodyPartDead(int id) {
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
}

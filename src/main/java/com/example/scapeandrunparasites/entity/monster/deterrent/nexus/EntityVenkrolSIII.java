package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockInfest;
import com.example.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.example.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPBeckon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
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

public class EntityVenkrolSIII extends EntityPBeckon {
   public EntityAIVenkrolSummon summonV;

   public EntityVenkrolSIII(EntityType<? extends EntityVenkrolSIII> type, World worldIn) {
      super(type, worldIn);
      this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrolsiiilimit, 20 * SRPConfigMobs.venkrolsiiiCooldown, 3, SRPConfigMobs.venkrolsiiiCAMinimumV, (double)SRPConfigMobs.venkrolsiiiCAExtraM);
      this.buriedT = 5.8;
      this.totalP = SRPConfigMobs.venkrolsiiiTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.venkrolsiiilimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.venkrolsiiilimit];
      this.stage = 3;
      this.xpReward = SRPAttributes.XP_ADAPTED * 2;
      if (SRPAttributes.rsBlockI) {
         this.goalSelector.addGoal(3, new EntityAIBlockInfest(this, 3));
      }

      Arrays.fill(this.mobID, -777);
      this.setBODY(1.0F);
      this.goalSelector.addGoal(2, this.summonV);
      this.damageCap = SRPConfig.nexussiiiCap;
      this.pointCap = SRPConfig.nexussiiiPointCap;
      this.pointReduction = SRPConfig.nexussiiiPointRed;
      this.chanceLearn = SRPConfig.nexussiiiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiiiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiiiPointDamCap;
      this.neededTime = this.setGT(SRPConfig.nexussiiiMinGrowTime, SRPConfig.nexussiiiMaxGrowTime);
      this.valueEvDeath = SRPConfig.nexussiiiLoosingEPValue;
   }

   public EntityVenkrolSIII(World worldIn) {
      this(SRPEntities.VENKROLSIII.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 19;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 3));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSIII_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.VENKROLSIII_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSIII_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiiiFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level.isClientSide && this.topParticles > 0 && this.tickCount % 3 == 0) {
         for (int i = 0; i <= 1; ++i) {
            this.spawnParticlesTop(SRPEnumParticle.BIOMASS, 0, 0, 0);
         }
      }

      if (this.getParasiteStatus() == 0) {
         this.setBODY(0.04F);
      } else {
         this.setBODY(-0.04F);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 4.9F;
   }

   public void setBODY(float in) {
      in += this.getBODY();
      if (in > 0.6F) {
         in = 0.6F;
      }

      if (in < 0.0F) {
         in = 0.0F;
      }

      this.body = in;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.VENKROLSIII_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.VENKROLSIII_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.VENKROLSIII_DEATH.get();
   }

   @Override
   protected float getSoundVolume() {
      return 1.0F;
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.VENKROLSIII_ATTACK_DAMAGE;
   }

   @Override
   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.level) < 1 && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityVenkrolSII(this.level), true, false);
         }
      }
   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARANEXUSIIID, SRPConfigSystems.chanceEventParaNexusIIID, 0, (BlockPos)null);
      return super.onDeathDislo(cause);
   }
}

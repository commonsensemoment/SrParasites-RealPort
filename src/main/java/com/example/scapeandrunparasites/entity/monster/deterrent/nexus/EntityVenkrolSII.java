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

public class EntityVenkrolSII extends EntityPBeckon {
   public EntityAIVenkrolSummon summonV;

   public EntityVenkrolSII(EntityType<? extends EntityVenkrolSII> type, World worldIn) {
      super(type, worldIn);
      this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrolsiilimit, 20 * SRPConfigMobs.venkrolsiiCooldown, 2, SRPConfigMobs.venkrolsiiCAMinimumV, (double)SRPConfigMobs.venkrolsiiCAExtraM);
      this.buriedT = 4.4;
      this.totalP = SRPConfigMobs.venkrolsiiTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.venkrolsiilimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.venkrolsiilimit];
      this.stage = 2;
      this.xpReward = SRPAttributes.XP_PRIMITIVE * 2;
      if (SRPAttributes.rsBlockI) {
         this.goalSelector.addGoal(3, new EntityAIBlockInfest(this, 2));
      }

      Arrays.fill(this.mobID, -777);
      this.setBODY(1.0F);
      this.goalSelector.addGoal(2, this.summonV);
      this.damageCap = SRPConfig.nexussiiCap;
      this.pointCap = SRPConfig.nexussiiPointCap;
      this.pointReduction = SRPConfig.nexussiiPointRed;
      this.chanceLearn = SRPConfig.nexussiiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiiPointDamCap;
      this.neededTime = this.setGT(SRPConfig.nexussiiMinGrowTime, SRPConfig.nexussiiMaxGrowTime);
      this.valueEvDeath = SRPConfig.nexussiiLoosingEPValue;
   }

   public EntityVenkrolSII(World worldIn) {
      this(SRPEntities.VENKROLSII.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 18;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 2));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSII_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.VENKROLSII_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSII_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiiFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level.isClientSide && this.topParticles > 0 && this.tickCount % 5 == 0) {
         for (int i = 0; i <= 2; ++i) {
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
      return 2.7F;
   }

   public void setBODY(float in) {
      in += this.getBODY();
      if (in > 0.5F) {
         in = 0.5F;
      }

      if (in < 0.0F) {
         in = 0.0F;
      }

      this.body = in;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.VENKROLSII_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.VENKROLSII_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.VENKROLSII_DEATH.get();
   }

   @Override
   protected float getSoundVolume() {
      return 1.0F;
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.VENKROLSII_ATTACK_DAMAGE;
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
            ParasiteEventEntity.spawnNext(this, new EntityVenkrol(this.level), true, false);
         }
      }
   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARANEXUSIID, SRPConfigSystems.chanceEventParaNexusIID, 0, (BlockPos)null);
      return super.onDeathDislo(cause);
   }
}

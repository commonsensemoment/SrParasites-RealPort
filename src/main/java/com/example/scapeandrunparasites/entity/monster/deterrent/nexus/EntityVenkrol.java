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
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Arrays;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

public class EntityVenkrol extends EntityPBeckon {
   public EntityAIVenkrolSummon summonV;

   public EntityVenkrol(EntityType<? extends EntityVenkrol> type, World worldIn) {
      super(type, worldIn);
      this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrollimit, 20 * SRPConfigMobs.venkrolCooldown, 1, SRPConfigMobs.venkrolCAMinimumV, (double)SRPConfigMobs.venkrolCAExtraM);
      this.buriedT = 2.6;
      this.totalP = SRPConfigMobs.venkrolTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.venkrollimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.venkrollimit];
      this.stage = 1;
      this.xpReward = SRPAttributes.XP_INFECTED * 2;
      if (SRPAttributes.rsBlockI) {
         this.goalSelector.addGoal(3, new EntityAIBlockInfest(this, 1));
      }

      Arrays.fill(this.mobID, -777);
      this.setBODY(1.0F);
      this.goalSelector.addGoal(2, this.summonV);
      this.damageCap = SRPConfig.nexussiCap;
      this.pointCap = SRPConfig.nexussiPointCap;
      this.pointReduction = SRPConfig.nexussiPointRed;
      this.chanceLearn = SRPConfig.nexussiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiPointDamCap;
      this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
      this.valueEvDeath = SRPConfig.nexussiLoosingEPValue;
   }

   public EntityVenkrol(World worldIn) {
      this(SRPEntities.VENKROL.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 16;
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
      if (this.level.isClientSide && this.topParticles > 0 && this.tickCount % 10 == 0) {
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
      return 1.4F;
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
   public boolean checkSpawnRules(IWorld worldIn, SpawnReason spawnReasonIn) {
      BlockPos below = this.blockPosition().below();
      BlockState iblockstate = this.level.getBlockState(below);
      return this.getWalkTargetValue(new BlockPos(this.getX(), this.getBoundingBox().minY, this.getZ()), worldIn) >= 0.0F
            && iblockstate.isValidSpawn(worldIn, below, this.getType())
            && this.level.getDifficulty() != Difficulty.PEACEFUL;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.VENKROLSI_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.VENKROLSI_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.VENKROLSI_DEATH.get();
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

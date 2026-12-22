package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.ai.EntityAIDodAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityDod extends EntityPDispatcher {
   public EntityDod(EntityType<? extends EntityDod> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = SRPAttributes.XP_INFECTED * 2;
      this.buried = 0.1;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussiCap;
      this.pointCap = SRPConfig.nexussiPointCap;
      this.pointReduction = SRPConfig.nexussiPointRed;
      this.chanceLearn = SRPConfig.nexussiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiPointDamCap;
      this.totalP = SRPConfigMobs.dodsiTotalActiveMobs;
      this.mobID = new int[3];
      this.mobPT = new int[3];
      this.stage = 1;
      Arrays.fill(this.mobID, -777);
      this.neededTime = this.setGT(SRPConfig.nexusMinGrowTime, SRPConfig.nexusMaxGrowTime);
      this.valueEvDeath = SRPConfig.nexussiLoosingEPValue;
   }

   public EntityDod(World worldIn) {
      this(SRPEntities.DOD.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 73;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 1, (byte) 2));
      this.goalSelector.addGoal(2, new EntityAIDodAttack(this, 1, (byte) 16, 10.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.DOD_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.DOD_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.DOD_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiFollow * (double) SRPConfigMobs.dodsiFollowRangeMult);
   }

   @Override
   public void aiStep() {
      super.aiStep();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.3F;
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.DOD_ATTACK_DAMAGE;
   }

   @Override
   public boolean storeParasite(EntityParasiteBase in) {
      if (super.storeParasite(in)) {
         return true;
      } else if (this.storeLodo(in, true)) {
         return true;
      } else if (this.storeInf(in, false)) {
         return true;
      } else if (this.storeCrude(in, false)) {
         return true;
      } else if (this.storeMudo(in, false)) {
         return true;
      } else if (this.storeMangler(in, false)) {
         return true;
      } else {
         this.storeAll(in);
         return false;
      }
   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARANEXUSID, SRPConfigSystems.chanceEventParaNexusID, 0, (BlockPos)null);
      return super.onDeathDislo(cause);
   }
}

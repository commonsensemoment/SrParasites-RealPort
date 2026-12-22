package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.ai.EntityAIDodAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAINexusGrow;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityDodSIII extends EntityPDispatcher {
   public EntityDodSIII(EntityType<? extends EntityDodSIII> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.xpReward = SRPAttributes.XP_ADAPTED * 2;
      this.buried = 0.1;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussiiiCap;
      this.pointCap = SRPConfig.nexussiiiPointCap;
      this.pointReduction = SRPConfig.nexussiiiPointRed;
      this.chanceLearn = SRPConfig.nexussiiiChanceLe;
      this.chanceLearnFire = SRPConfig.nexussiiiChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussiiiPointDamCap;
      this.totalP = SRPConfigMobs.dodsiiiTotalActiveMobs;
      this.mobID = new int[5];
      this.mobPT = new int[5];
      this.stage = 3;
      Arrays.fill(this.mobID, -777);
      this.neededTime = this.setGT(SRPConfig.nexussiiiMinGrowTime, SRPConfig.nexussiiiMaxGrowTime);
      this.valueEvDeath = SRPConfig.nexussiiiLoosingEPValue;
   }

   public EntityDodSIII(World worldIn) {
      this(SRPEntities.DODSIII.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 78;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(4, new EntityAINexusGrow(this, 3, (byte) 2));
      this.goalSelector.addGoal(2, new EntityAIDodAttack(this, 3, (byte) 42, 20.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.DODSIII_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.DODSIII_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.DODSIII_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussiiiFollow * (double) SRPConfigMobs.dodsiiiFollowRangeMult);
   }

   @Override
   public void aiStep() {
      super.aiStep();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 4.6F;
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.DODSIII_ATTACK_DAMAGE;
   }

   @Override
   public boolean storeParasite(EntityParasiteBase in) {
      if (super.storeParasite(in)) {
         return true;
      } else if (this.storeLodo(in, true)) {
         return true;
      } else if (this.storeInf(in, true)) {
         return true;
      } else if (this.storeCrude(in, true)) {
         return true;
      } else if (this.storeMudo(in, true)) {
         return true;
      } else if (this.storeMangler(in, true)) {
         return true;
      } else {
         this.storeAll(in);
         return false;
      }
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
            ParasiteEventEntity.spawnNext(this, new EntityDodSII(this.level), true, false);
         }
      }
   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARANEXUSIIID, SRPConfigSystems.chanceEventParaNexusIIID, 0, (BlockPos)null);
      return super.onDeathDislo(cause);
   }
}

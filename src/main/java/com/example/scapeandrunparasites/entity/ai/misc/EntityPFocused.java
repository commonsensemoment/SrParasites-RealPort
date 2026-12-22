package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class EntityPFocused extends EntityPCosmical {
   public EntityPFocused(EntityType<? extends EntityPFocused> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.derivedWalls, false, (Predicate)null, SRPConfig.derivedSneakPen, SRPConfig.derivedInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.derivedWalls, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.derivedSneakPen, SRPConfig.derivedInviPen));
      }

      this.xpReward = SRPAttributes.XP_DERIVED;
      this.canD = SRPConfig.deriveddespawn;
      this.damageCap = SRPConfig.derivedCap;
      this.canModRender = 1;
      this.type = 71;
      this.fuseOrb = 13;
      this.orbStartTimer = 15;
      this.foodSteal = SRPConfig.derivedFoodSteal;
      this.orbItemCool = SRPConfig.derivedItemOrbCooldown * 20;
      this.pointCap = SRPConfig.derivedPointCap;
      this.pointReduction = SRPConfig.derivedPointRed;
      this.chanceLearn = SRPConfig.derivedChanceLe;
      this.chanceLearnFire = SRPConfig.derivedChanceLeFire;
      this.DamageTypeCap = SRPConfig.derivedPointDamCap;
      this.MiniDamage = SRPConfig.derivedMinDamage;
      this.regen = SRPConfig.derivedRegen * SRPConfig.globalHealthMultiplier;
      this.oneMindDeathValue = SRPConfig.derivedOneMindDeathV;
      this.regenEff = 10;
      this.foodRott = SRPConfig.derivedFoodChance;
      this.foodRootNumber = SRPConfig.derivedFoodAmount;
      this.hackHeal = SRPConfig.derivedHackHealing;
      this.hackEffects = SRPConfig.derivedHackingEffects;
      this.valueEvDeath = SRPConfig.derivedLoosingEPValue;
      this.setScentHPMultiplier(1.5F);
   }

   public void aiStep() {
      super.aiStep();
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
      super.causeFallDamage(distance, 0.0F);
   }
}

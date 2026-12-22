package com.example.scapeandrunparasites.entity.monster.abomination;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPRooter;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityAboBodies extends EntityParasiteBase {
   protected int leemRange;
   protected int leemRangeEffect;
   protected int leemBalls;
   protected int leemCooldown;
   protected int leemCooldownReset;

   public EntityAboBodies(EntityType<? extends EntityAboBodies> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      }

      this.type = 51;
      this.foodSteal = SRPConfig.pureFoodSteal;
      this.MiniDamage = SRPConfigMobs.nuuhMinDamage;
      this.oneMindDeathValue = SRPConfig.pureOneMindDeathV;
      this.attackSpeedT = 6;
      this.xpReward = SRPAttributes.XP_INFECTED * 3;
      this.damageCap = SRPConfig.nexussiCap;
      this.leemRange = SRPConfigMobs.leemRange;
      this.leemRangeEffect = SRPConfigMobs.leemRangeEffect;
      this.leemBalls = SRPConfigMobs.leemlimit;
      this.leemCooldownReset = SRPConfigMobs.leemCooldown;
      this.valueEvDeath = SRPConfig.nexussiLoosingEPValue;
   }
   
   public EntityAboBodies(World worldIn) {
      this(SRPEntities.ABOBODIES.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 325;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 5) {
            --this.leemCooldown;
         }

         if (this.srpTicks == 10 && this.leemCooldown <= 0) {
            this.leemCooldown = this.leemCooldownReset;
            this.addEffect(new EffectInstance(Effects.HUNGER, 100, 3, false, false));
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)this.leemRangeEffect, (double)this.leemRangeEffect, (double)this.leemRangeEffect);

            for(EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
               if (mob != this && mob.isAlive() && !(mob instanceof EntityPRooter) && mob.getParasiteIDRegister() != 314) {
                  mob.addEffect(new EffectInstance(SRPPotions.PIVOT_E.get(), 300, 0, false, false));
                  mob.addEffect(new EffectInstance(SRPPotions.PARATE_E, 300, 0, false, false));
                  mob.SetRooter(this);
               }
            }
         }
      }

   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
      }

      return flag;
   }

   public float getStandingEyeHeight() {
      return 0.9F;
   }

   public void addEffect(EffectInstance potioneffectIn) {
      if (potioneffectIn.getEffect() != SRPPotions.PIVOT_E.get()) {
         super.addEffect(potioneffectIn);
      }
   }

   public void die(DamageSource cause) {
      super.die(cause);
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      return floo;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.BODIES_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.BODIES_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.BODIES_GROWL.get();
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.SMALL_STEPS.get();
   }
}

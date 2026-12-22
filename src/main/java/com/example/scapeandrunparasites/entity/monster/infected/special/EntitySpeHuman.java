package com.example.scapeandrunparasites.entity.monster.infected.special;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAssimara;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntitySpeHuman extends EntityPAssimara {
   private int host;
   double randomX;
   double randomZ;

   public EntitySpeHuman(EntityType<? extends EntitySpeHuman> type, World worldIn) {
      super(type, worldIn);
      this.canModRender = 1;
      this.type = 11;
   }
   
   public EntitySpeHuman(World worldIn) {
      this(SRPEntities.SPEHUMAN.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 324;
   }

   public int canSpawnByIDData() {
      return SRPConfigMobs.infhumanCanSpawnAssimilatedNat;
   }

   public int getIDSpawn() {
      return 6;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, (double)1.5F, false, (double)0.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 20, 0, (double)1.0F, true, 3, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
      if (distance >= 60.0F) {
         super.causeFallDamage(distance, damageMultiplier);
      }

   }

   public void aiStep() {
      super.aiStep();
      if (!(this.getHealth() <= 0.0F) && this.deathTime <= 0 && !this.removed) {
         if (!this.level.isClientSide && this.srpTicks == 10 && this.getTarget() != null && this.getTarget().distanceToSqr(this) < (double)6.25F && !this.getTarget().func_184207_aI()) {
            this.setParasiteStatus(3);
            this.func_184205_a(this.getTarget(), true);
            this.getTarget().addEffect(new EffectInstance(Effects.WEAKNESS, 60, 0, false, false));
            if (this.getTarget() instanceof PlayerEntity) {
               this.getServer().getPlayerList().func_148540_a(new SPacketSetPassengers(this.getTarget()));
            }
         }

         if (this.getVehicle() instanceof LivingEntity) {
            LivingEntity riding = (LivingEntity)this.getVehicle();
            this.randomPush(riding, 0.13);
            riding.addEffect(new EffectInstance(SRPPotions.NOVISION_E, 20, 0, false, false));
            riding.addEffect(new EffectInstance(Effects.WEAKNESS, 20, 0, false, false));
            riding.addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 0, false, false));
            riding.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 20, -200, false, false));
            if (!this.level.isClientSide && this.srpTicks == 10) {
               this.doHurtTarget(riding);
            }
         }

      } else {
         if (this.isPassenger()) {
            this.stopRiding();
         }

         this.setTarget((LivingEntity)null);
         this.setParasiteStatus(6);
      }
   }

   public void randomPush(LivingEntity player, double strength) {
      if (this.srpTicks == 10 || this.randomX == (double)0.0F) {
         this.randomX = (Math.random() - (double)0.5F) * (double)2.0F;
         this.randomZ = (Math.random() - (double)0.5F) * (double)2.0F;
         double magnitude = Math.sqrt(this.randomX * this.randomX + this.randomZ * this.randomZ);
         if (magnitude == (double)0.0F) {
            return;
         }

         this.randomX /= magnitude;
         this.randomZ /= magnitude;
      }

      player.xd += this.randomX * strength;
      player.zd += this.randomZ * strength;
      if (this.srpTicks == 10 && player instanceof ServerPlayerEntity && !this.level.isClientSide) {
         SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(250, 0, true, false, 4.0F), (ServerPlayerEntity)player);
      }

   }

   protected void handleParasiteStatus() {
      int k = this.getParasiteStatus();
      if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2 || k == 3) {
         if (this.getAttackCooldownAni() != 0) {
            int i = this.getAttackCooldownAni() - 1;
            this.setAttackCooldownAni(i);
         }

         if (k == 1 || k == 2 || k == 3) {
            if (this.getTarget() != null) {
               if (!this.getTarget().isAlive()) {
                  this.setTarget((LivingEntity)null);
                  this.setParasiteStatus(0);
               } else if (this.getVehicle() == null) {
                  this.setParasiteStatus(Math.min(k, 1));
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (!(this.getHealth() <= 0.0F) && this.deathTime <= 0 && !this.removed) {
         boolean flag = super.doHurtTarget(entityIn);
         if (flag && this.random.nextDouble() < (double)SRPConfig.infectedBleedingChance && entityIn instanceof LivingEntity) {
            SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
         }

         return flag;
      } else {
         return false;
      }
   }

   public float getStandingEyeHeight() {
      return 1.73F;
   }

   public void func_110145_l(Entity entityIn) {
      super.func_110145_l(entityIn);
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDHUMAN_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INFECTEDHUMAN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.INFECTEDHUMAN_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
         this.setSkin(this.level.random.nextInt(3) + 1);
      }

      return floo;
   }
}

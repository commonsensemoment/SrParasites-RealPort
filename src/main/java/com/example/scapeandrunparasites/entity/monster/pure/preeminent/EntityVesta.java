package com.example.scapeandrunparasites.entity.monster.pure.preeminent;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAIGiveEffectsArea;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nullable;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

public class EntityVesta extends EntityPPreeminent implements EntityBodyParts {
   private EntityBody head;

   public EntityVesta(EntityType<? extends EntityVesta> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.borderOrb = -1;
      this.canTeleportToo = true;
      this.noCulling = true;
      this.type = 31;
      this.head = new EntityBody(this, 3.8F, 3.8F, 1.0F, 3.1F, 1.6F, 1, 1, false, 0.2F);
   }

   public EntityVesta(World worldIn) {
      this(SRPEntities.VESTA.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 88;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.15D));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 8.0D, 10));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
      this.goalSelector.addGoal(3, new EntityAIGiveEffectsArea(this, SRPAttributes.VESTA_CD, SRPAttributes.VESTA_RANGE, SRPConfigMobs.vestaeffects));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.VESTA_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.VESTA_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.242D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 2.0D)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VESTA_ATTACK_DAMAGE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.preeminentFollow);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.head.tick();
      if (this.srpTicks == 25) {
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.blockPosition())).inflate(32.0D);

         for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
            SRPPotions.applyStackPotion(SRPPotions.LINK_E.get(), mob, 6666, 0);
            SRPPotions.applyStackPotion(SRPPotions.FOSTER_E.get(), mob, 6666, 0);
         }
      }
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.random.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
      }

      return this.hurt(source, amount * 3.0F);
   }

   @Override
   public void setBodyPartDead(int id) {
   }

   @Override
   public void remove() {
      if (this.head != null) {
         this.head.remove();
      }

      super.remove();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.vestaOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.5F;
   }

   @Override
   public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
      super.killed(world, entityLivingIn);
      this.particleStatus((byte) 5);
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
         switch (2) {
            case 2:
               this.setSkin(1);
               this.getAttribute(Attributes.ARMOR).setBaseValue(SRPAttributes.VESTA_ARMOR * 1.5D);
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.1694D);
               break;
         }
      }

      return floo;
   }
}
package com.example.scapeandrunparasites.entity.monster.feral;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import javax.annotation.Nonnull;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityFerSheep extends EntityPFeral {
    public EntityFerSheep(EntityType<? extends EntityFerSheep> type, World worldIn) {
        super(type, worldIn);
        this.canModRender = 1;
        this.type = 11;
    }

    public EntityFerSheep(World worldIn) {
        this(SRPEntities.FER_SHEEP.get(), worldIn);
    }

    @Override
    public int getIDSpawn() {
        return 14;
    }

    @Override
    public int getParasiteIDRegister() {
        return 98;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infsheepCanSpawnAssimilatedNat;
    }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, (double)1.5F, false, (double)0.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.FERSHEEP_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.FERSHEEP_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.2600000041723251D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.FERSHEEP_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.FERSHEEP_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.feralFollow);
    }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
      }

      return flag;
   }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.1F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDSHEEP_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDSHEEP_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDSHEEP_DEATH.get();
    }

    @Override
    protected float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.5F;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }
}


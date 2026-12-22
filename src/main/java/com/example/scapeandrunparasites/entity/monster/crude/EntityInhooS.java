package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCrude;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityInhooS extends EntityPCrude {
    public EntityInhooS(EntityType<? extends EntityInhooS> type, World worldIn) {
        super(type, worldIn);
        this.canModRender = 0;
        this.type = 11;
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.infectedSneakPen, SRPConfig.infectedInviPen));
        }
    }

    public EntityInhooS(World worldIn) {
        this(SRPEntities.INHOO_S.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 39;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3D, false, 0.0D));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INHOOS_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INHOOS_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.12D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INHOOS_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INHOOS_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

   public void aiStep() {
      super.aiStep();
      if (SRPConfigSystems.disloGiveBodies && this.isAlive() && this.srpTicks == 10 && this.disloNumberTwenty) {
         ParasiteEventEntity.spawnNext(this, ParasiteEventEntity.getRandomFeral(this.level), true, false);
      }
   }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return sizeIn.height;
    }

    protected void placeNidus() {
    }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INHOOS_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INHOOS_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.INHOOS_DEATH.get();
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SRPSounds.LITE_FLESH_SLIDE.get(), 0.3F, 1.0F);
   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("dsltwenty", this.disloNumberTwenty);
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("dsltwenty", 99)) {
         this.disloNumberTwenty = compound.getBoolean("dsltwenty");
      }

   }
   public boolean disloNumberTwenty = false;
}


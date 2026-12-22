package com.example.scapeandrunparasites.entity.monster.infected.head;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfDragonE;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileDragonE;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityInfDragonEHead extends EntityPInfected {
   public EntityInfDragonEHead(EntityType<? extends EntityInfDragonEHead> type, World worldIn) {
      super(type, worldIn);
      this.killcount = (double)-10.0F;
      this.attackSpeedT = 15;
   }

   public EntityInfDragonEHead(World worldIn) {
      this(SRPEntities.INF_DRAGONE_HEAD.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 70;
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.infdragoneCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(6, new AIFireballAttack(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, PlayerEntity.class, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.INFDRAGONE_HEADHEALTH)
              .add(Attributes.MOVEMENT_SPEED, 0.3D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFDRAGONE_HEADDAMAGE)
              .add(Attributes.FOLLOW_RANGE, 32.0D);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && SRPConfigSystems.disloGiveBodies && this.isAlive() && this.srpTicks == 10 && SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 20) >= 1) {
         ParasiteEventEntity.spawnNext(this, new EntityInfDragonE(this.level), true, false);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.8F;
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return super.causeFallDamage(distance, damageMultiplier * 0.3F);
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.SMALL_STEPS.get();
   }

   static class AIFireballAttack extends Goal {
      private final EntityInfDragonEHead parentEntity;
      public int attackTimer;

      public AIFireballAttack(EntityInfDragonEHead ghast) {
         this.parentEntity = ghast;
      }

      @Override
      public boolean canUse() {
         return this.parentEntity.getTarget() != null;
      }

      @Override
      public void start() {
         this.attackTimer = 0;
      }

      @Override
      public void tick() {
         LivingEntity entitylivingbase = this.parentEntity.getTarget();
         if (entitylivingbase != null) {
            if (4096.0D > entitylivingbase.distanceToSqr(this.parentEntity) && this.parentEntity.canSee(entitylivingbase)) {
               World world = this.parentEntity.level;
               ++this.attackTimer;
               if (this.parentEntity.hasEffect(SRPPotions.RAGE_E.get())) {
                  ++this.attackTimer;
               }

               if (this.attackTimer == 15) {
                  Vector3d vec3d = this.parentEntity.getViewVector(1.0F);
                  double d2 = entitylivingbase.getX() - (this.parentEntity.getX() + vec3d.x * 4.0D);
                  double d3 = entitylivingbase.getBoundingBox().minY + (double) (entitylivingbase.getBbHeight() / 2.0F) - (0.5D + this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F));
                  double d4 = entitylivingbase.getZ() - (this.parentEntity.getZ() + vec3d.z * 4.0D);
                  world.levelEvent((PlayerEntity) null, 1016, this.parentEntity.blockPosition(), 0);
                  EntityProjectileDragonE entitylargefireball = new EntityProjectileDragonE(world, this.parentEntity, d2, d3, d4);
                  entitylargefireball.setPos(this.parentEntity.getX() + vec3d.x, this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F) + 0.5D, this.parentEntity.getZ() + vec3d.z);
                  world.addFreshEntity(entitylargefireball);
                  this.attackTimer = 0;

                  for (int i = 0; 2 >= i; ++i) {
                     this.parentEntity.level.addParticle(ParticleTypes.FLAME, this.parentEntity.getX() + vec3d.x * 4.0D, this.parentEntity.getY() + (double) (this.parentEntity.getBbHeight() / 2.0F) + 0.5D, this.parentEntity.getZ() + vec3d.z * 4.0D, 0.0D, -1.0D, 0.0D);
                  }
               }
            } else if (this.attackTimer > 0) {
               --this.attackTimer;
            }
         }
      }
   }
}


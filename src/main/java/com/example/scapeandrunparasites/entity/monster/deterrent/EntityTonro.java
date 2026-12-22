package com.example.scapeandrunparasites.entity.monster.deterrent;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityWave;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import javax.annotation.Nonnull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityTonro extends EntityPStationary implements EntityCutomAttack {
   private float attackTimer;
   private boolean up;
   private int border;
   private boolean skillshockwave;

   public EntityTonro(EntityType<? extends EntityTonro> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = SRPAttributes.XP_ADAPTED * 2;
      this.type = 40;
      this.buriedT = 7.5D;
      this.damageCap = SRPConfig.turretCap;
      this.pointCap = SRPConfig.turretPointCap;
      this.pointReduction = SRPConfig.turretPointRed;
      this.chanceLearn = SRPConfig.turretChanceLe;
      this.chanceLearnFire = SRPConfig.turretChanceLeFire;
      this.DamageTypeCap = SRPConfig.turretPointDamCap;
      this.MiniDamage = SRPConfig.turretMinDamage;
      this.regen = SRPConfig.turretRegen;
   }

   public EntityTonro(World worldIn) {
      this(SRPEntities.TONRO.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 29;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 0.0D, false, 8.0D, 7.0D));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 20, 16, 1, true, 1));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.TONRO_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.TONRO_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.TONRO_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 20.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float) ((double) this.attackTimer + 0.15D);
         if (this.attackTimer > 1.0F) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float) ((double) this.attackTimer - 0.2D);
      }
   }

   @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         entityIn.setDeltaMovement(entityIn.getDeltaMovement().add(0.0D, 0.5000000059604645D, 0.0D));
      }

      return flag;
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      this.up = true;
      this.attackTimer = 0.0F;
      this.level.broadcastEntityEvent(this, (byte) 12);
      boolean flag = false;
      this.playSound(SRPSounds.SWIPE.get(), 3.0F, 1.0F);
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(2.0D);

      for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
         if (mob != this && !(mob instanceof EntityParasiteBase) && this.canSee(mob) && this.doHurtTarget(mob)) {
            flag = true;
         }
      }

      return flag;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 3.8F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.TONRO_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.TONRO_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.TONRO_DEATH.get();
   }

   @OnlyIn(Dist.CLIENT)
   public float getAttackTimer() {
      return this.attackTimer;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 12) {
         this.up = true;
         this.attackTimer = 0.0F;
      } else if (id == 100) {
         for (int i = 0; i <= 1; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }
   }

   @Override
   public boolean getFinished(byte attID) {
      if (attID == 1) {
         return this.skillshockwave;
      }
      return super.getFinished(attID);
   }

   @Override
   public void setFinished(byte attID, boolean in) {
      if (attID == 1) {
         this.skillshockwave = in;
         return;
      }
      super.setFinished(attID, in);
   }

   @Override
   public void doSpecialSkill(byte id) {
      if (id == 1) {
         this.shockwave();
         return;
      }
      super.doSpecialSkill(id);
   }

   private void shockwave() {
      this.setParasiteStatus(10);
      this.getNavigation().stop();
      if (this.border == 0) {
         float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
         this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
         ++this.border;
      } else {
         if (this.border <= 2) {
            this.level.broadcastEntityEvent(this, (byte) 100);
         }

         if (this.tickCount % 20 == 0) {
            ++this.border;
            if (this.getTarget() == null) {
               this.skillshockwave = true;
               this.setParasiteStatus(0);
               this.border = 0;
            } else if (this.getTarget().getY() != this.getY()) {
               this.skillshockwave = true;
               this.setParasiteStatus(0);
               this.border = 0;
            } else {
               if (this.border == 3) {
                  this.spawnShock();
               }

               if (this.border == 5) {
                  this.spawnShock();
               }

               if (this.border > 6) {
                  this.skillshockwave = true;
                  this.setParasiteStatus(0);
                  this.border = 0;
               }
            }
         }
      }
   }

   private void spawnShock() {
      EntityWave wa = new EntityWave(this.level);
      float f19 = MathHelper.sin(this.yRot * ((float) Math.PI / 180F) - this.yBodyRot * 0.01F);
      float f14 = 0.17453292F;
      float f16 = MathHelper.cos(f14);
      float f4 = MathHelper.cos(this.yRot * ((float) Math.PI / 180F) - this.yBodyRot * 0.01F);
      wa.setPos(this.getX() + -1.0D * (double) (f19 * 2.0F * f16), this.getY(), this.getZ() - -1.0D * (double) (f4 * 2.0F * f16));
      if (!wa.level.noCollision(wa, wa.getBoundingBox())) {
         wa.remove();
         this.skillshockwave = true;
         this.setParasiteStatus(0);
         this.border = 0;
      } else {
         wa.setDamages(this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.3D, this.MiniDamage, 1, 12);
         this.level.addFreshEntity(wa);
         wa.setTarget(this.getTarget());
      }
   }
}

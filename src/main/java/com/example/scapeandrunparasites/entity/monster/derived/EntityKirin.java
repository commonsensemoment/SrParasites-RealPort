package com.example.scapeandrunparasites.entity.monster.derived;

import com.example.scapeandrunparasites.client.SRPClientParticles;
import com.example.scapeandrunparasites.entity.EntityOrbVoid;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIKirinBlink;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPDerived;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileKirinSlash;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import javax.annotation.Nonnull;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityKirin extends EntityPDerived {

   public EntityKirin(EntityType<? extends EntityKirin> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.goalSelector.removeGoal(this.folow);
      this.voidCoolTotal = 5;
      this.voidCool = this.voidCoolTotal;
   }

   public EntityKirin(World worldIn) {
      this(SRPEntities.KIRIN.get(), worldIn);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(BLINK_POS, BlockPos.field_177992_a);
      this.entityData.define(BLINK_TICKS, 0);
      this.entityData.define(JUDGEMENT_CUT_CHARGE_TICKS, 0);
      this.entityData.define(JUDGEMENT_CUT_AURA_END_TICKS, 0);
   }

   public void setBlinkCharge(BlockPos pos, int ticks) {
      if (pos == null) {
         pos = BlockPos.field_177992_a;
      }

      this.entityData.set(BLINK_POS, pos);
      this.entityData.set(BLINK_TICKS, Math.max(0, ticks));
   }

   public void clearBlinkCharge() {
      this.entityData.set(BLINK_POS, BlockPos.field_177992_a);
      this.entityData.set(BLINK_TICKS, 0);
   }

   public void setJudgementCutChargeTicks(int ticks) {
      this.entityData.set(JUDGEMENT_CUT_CHARGE_TICKS, Math.max(0, ticks));
   }

   public int getJudgementCutChargeTicks() {
      return (Integer)this.entityData.get(JUDGEMENT_CUT_CHARGE_TICKS);
   }

   public void setJudgementCutAuraEndTicks(int ticks) {
      this.entityData.set(JUDGEMENT_CUT_AURA_END_TICKS, Math.max(0, ticks));
   }

   public int getJudgementCutAuraEndTicks() {
      return (Integer)this.entityData.get(JUDGEMENT_CUT_AURA_END_TICKS);
   }

   public boolean isChargingJudgementCut() {
      return this.getJudgementCutChargeTicks() > 0 || this.getJudgementCutAuraEndTicks() > 0;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.KIRIN_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.KIRIN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.KIRIN_DEATH.get();
   }

   public void tick() {
      super.tick();
      if (this.level.isClientSide) {
         int ticks = (Integer)this.entityData.get(BLINK_TICKS);
         if (ticks > 0) {
            BlockPos p = (BlockPos)this.entityData.get(BLINK_POS);
            if (p != null && !Objects.equals(p, BlockPos.field_177992_a)) {
               float t = 1.0F - (float)ticks / 60.0F;
               double y = (double)p.getY() + (double)1.5F + (double)t;
               double cx = (double)p.getX() + (double)0.5F;
               double cz = (double)p.getZ() + (double)0.5F;
               float sizeBig = 6.0F;
               float sizeSmall = 5.5F;
               double base = 0.35;
               double accel = (double)1.25F;
               double spd = base + (double)t * accel;
               float angSmall = (float)((double)this.tickCount * spd % (Math.PI * 2D));
               float angBig = (float)((double)this.tickCount * -spd % (Math.PI * 2D));
               SRPClientParticles.spawnKirinWarning(this.level, cx, y, cz, sizeSmall, angSmall, 1);
               SRPClientParticles.spawnKirinWarning(this.level, cx, y, cz, sizeBig, angBig, 1);
            }
         }
      }

   }

   @Override
   public int getParasiteIDRegister() {
      return 67;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(2, new EntityAIKirinBlink(this));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, (double)1.0F, true, (double)0.0F));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 80, 35, true, 1));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 80, 35, true, 2));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.CRUXA_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.CRUXA_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.14D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.CRUXA_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.CRUXA_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         this.updateFloating();
         this.updatePendingJudgementCuts();
         int chargeTicks = this.getJudgementCutChargeTicks();
         if (chargeTicks > 0) {
            this.setJudgementCutChargeTicks(chargeTicks - 1);
            if (chargeTicks - 1 <= 0) {
               this.setJudgementCutAuraEndTicks(24);
            }
         }

         int auraEndTicks = this.getJudgementCutAuraEndTicks();
         if (auraEndTicks > 0) {
            this.setJudgementCutAuraEndTicks(auraEndTicks - 1);
         }
      }
      if (this.level.isClientSide) {
         for (int i = 0; 4 > i; ++i) {
            this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 3.0D, this.getY() + this.random.nextDouble() * (double) this.getBbHeight() - 0.25D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 3.0D, (this.random.nextDouble() - 0.5D) * 2.0D, -this.random.nextDouble(), (this.random.nextDouble() - 0.5D) * 2.0D);
         }
         if (this.isChargingJudgementCut()) {
            this.spawnJudgementCutChargeParticles();
      }
   }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag) {
      }

      return flag;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
      }

      return flag;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 5.7F;
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
      }

      return flag;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
   }

   @Override
   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
   }

   protected float getSoundVolume() {
      return 5.0F;
   }

   @Override
   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
   }

   protected EntityPCosmical getThis() {
      return new EntityKirin(this.level);
   }

   public boolean getFinished(byte attID) {
      switch (attID) {
         case 1:
            return this.skillSummon;
         case 2:
            return this.skillJudgementCut;
         default:
            return super.getFinished(attID);
      }
   }

   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillSummon = in;
            return;
         case 2:
            this.skillJudgementCut = in;
            if (!in) {
               this.judgementCutSkillTicks = 0;
               this.judgementCutQueued = false;
            }

            return;
         default:
            super.setFinished(attID, in);
      }
   }

   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.summon();
            return;
         case 2:
            this.summonJudgementCutsOnly();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }

   private void summonJudgementCutsOnly() {
      this.yd = (double)0.0F;
      this.getY() = this.yo;
      this.setParasiteStatus(30);
      this.getNavigation().stop();
      LivingEntity target = this.getTarget();
      if (!this.getCloneC() && target != null && target.isAlive()) {
         if (!this.judgementCutQueued) {
            this.spawnJudgementCuts(target);
            this.judgementCutQueued = true;
         }

         ++this.judgementCutSkillTicks;
         if (this.judgementCutSkillTicks > 80) {
            this.skillJudgementCut = true;
            this.setParasiteStatus(0);
            this.judgementCutSkillTicks = 0;
            this.judgementCutQueued = false;
         }

      } else {
         this.skillJudgementCut = true;
         this.setParasiteStatus(0);
         this.judgementCutSkillTicks = 0;
         this.judgementCutQueued = false;
      }
   }

   public void spawnJudgementCuts(LivingEntity target) {
      if (!this.level.isClientSide && target != null && !target.removed) {
         this.level.playSound((PlayerEntity)null, this.getX(), this.getY() + (double)this.height * 0.55, this.getZ(), SRPSounds.KIRIN_PROJECTILE_CHARGE.get(), SoundCategory.HOSTILE, 4.0F, 0.95F + this.random.nextFloat() * 0.08F);
         int chargeDelayTicks = 60;
         this.setJudgementCutChargeTicks(chargeDelayTicks);
         this.setJudgementCutAuraEndTicks(0);
         boolean targetIsPlayer = target instanceof PlayerEntity;
         int count = 42;
         float damage = targetIsPlayer ? 8.0F : 10.0F;

         for(int i = 0; i < count; ++i) {
            double passAngle = this.random.nextDouble() * Math.PI * (double)2.0F;
            double dirX = Math.cos(passAngle);
            double dirZ = Math.sin(passAngle);
            double beforeTarget = (double)22.0F + this.random.nextDouble() * (double)16.0F;
            double sideOffset;
            double verticalOffset;
            if (targetIsPlayer) {
               float closeRoll = this.random.nextFloat();
               if (closeRoll < 0.55F) {
                  sideOffset = this.getRandomSignedRange(2.4, 5.2);
               } else if (closeRoll < 0.88F) {
                  sideOffset = this.getRandomSignedRange((double)5.5F, (double)10.0F);
               } else {
                  sideOffset = this.getRandomSignedRange((double)10.0F, (double)22.0F);
               }

               float heightRoll = this.random.nextFloat();
               if (heightRoll < 0.62F) {
                  verticalOffset = (this.random.nextDouble() - (double)0.5F) * 2.2;
               } else if (heightRoll < 0.9F) {
                  verticalOffset = (this.random.nextDouble() - (double)0.5F) * (double)5.0F;
               } else {
                  verticalOffset = (this.random.nextDouble() - (double)0.5F) * (double)9.0F;
               }
            } else {
               float closeRoll = this.random.nextFloat();
               if (closeRoll < 0.7F) {
                  sideOffset = (this.random.nextDouble() - (double)0.5F) * 1.2;
               } else if (closeRoll < 0.92F) {
                  sideOffset = (this.random.nextDouble() - (double)0.5F) * (double)3.0F;
               } else {
                  sideOffset = this.getRandomSignedRange((double)4.0F, (double)8.0F);
               }

               float heightRoll = this.random.nextFloat();
               if (heightRoll < 0.75F) {
                  verticalOffset = (this.random.nextDouble() - (double)0.5F) * Math.max((double)1.0F, (double)target.height * 0.45);
               } else if (heightRoll < 0.94F) {
                  verticalOffset = (this.random.nextDouble() - (double)0.5F) * Math.max((double)2.0F, (double)target.height * 0.8);
               } else {
                  verticalOffset = (this.random.nextDouble() - (double)0.5F) * Math.max((double)3.0F, (double)target.height * 1.2);
               }
            }

            float yaw = (float)(Math.atan2(dirX, dirZ) * (double)180.0F / Math.PI);
            float pitch;
            if (targetIsPlayer) {
               if (this.random.nextFloat() < 0.1F) {
                  pitch = -60.0F + this.random.nextFloat() * 120.0F;
               } else {
                  pitch = -14.0F + this.random.nextFloat() * 28.0F;
               }
            } else if (this.random.nextFloat() < 0.08F) {
               pitch = -35.0F + this.random.nextFloat() * 70.0F;
            } else {
               pitch = -8.0F + this.random.nextFloat() * 16.0F;
            }

            float roll = (float)(this.random.nextDouble() * (double)360.0F);
            float length = 110.0F + this.random.nextFloat() * 75.0F;
            int delayTicks = chargeDelayTicks + i + this.random.nextInt(5);
            int growTicks = 4 + this.random.nextInt(8);
            int lifeTicks = 55 + this.random.nextInt(18);
            this.pendingJudgementCuts.add(new KirinPendingSlash(target.getId(), delayTicks, dirX, dirZ, beforeTarget, sideOffset, verticalOffset, yaw, pitch, roll, length, damage, growTicks, lifeTicks));
         }

      }
   }

   private void updatePendingJudgementCuts() {
      if (!this.level.isClientSide && !this.pendingJudgementCuts.isEmpty()) {
         Iterator<KirinPendingSlash> iterator = this.pendingJudgementCuts.iterator();

         while(iterator.hasNext()) {
            KirinPendingSlash slash = (KirinPendingSlash)iterator.next();
            --slash.delay;
            if (slash.delay <= 0) {
               Entity entity = this.level.getEntity(slash.targetId);
               if (entity instanceof LivingEntity && !entity.removed) {
                  LivingEntity target = (LivingEntity)entity;
                  double cx = target.getX();
                  double var10001 = (double)target.height;
                  double cy = target.getBoundingBox().minY + var10001 * 0.55;
                  double cz = target.getZ();
                  double sideX = -slash.dirZ;
                  double sideZ = slash.dirX;
                  double x = cx - slash.dirX * slash.beforeTarget + sideX * slash.sideOffset;
                  double y = cy + slash.verticalOffset;
                  double z = cz - slash.dirZ * slash.beforeTarget + sideZ * slash.sideOffset;
                  EntityProjectileKirinSlash entitySlash = new EntityProjectileKirinSlash(this.level, this, x, y, z, slash.yaw, slash.pitch, slash.roll, slash.length, slash.damage, 0, slash.growTicks, slash.lifeTicks);
                  this.level.addFreshEntity(entitySlash);
                  this.level.playSound((PlayerEntity)null, x, y, z, SRPSounds.KIRIN_PROJECTILE_SUMMON.get(), SoundCategory.HOSTILE, 0.85F, 0.9F + this.random.nextFloat() * 0.25F);
                  iterator.remove();
               } else {
                  iterator.remove();
               }
            }
         }

      }
   }

   private void spawnJudgementCutChargeParticles() {
      int chargeTicks = this.getJudgementCutChargeTicks();
      float progress = 1.0F - Math.max(0.0F, Math.min((float)chargeTicks / 60.0F, 1.0F));
      int count = 4 + (int)(progress * 6.0F);
      double targetX = this.getX();
      double targetY = this.getY() + (double)this.height * 0.58;
      double targetZ = this.getZ();

      for(int i = 0; i < count; ++i) {
         double angle = this.random.nextDouble() * Math.PI * (double)2.0F;
         double outerRadius = (double)12.0F + this.random.nextDouble() * (double)8.0F;
         double innerRadius = (double)2.0F + this.random.nextDouble() * (double)2.0F;
         double radius = outerRadius + (innerRadius - outerRadius) * (double)progress;
         double spawnX = this.getX() + Math.cos(angle) * radius;
         double spawnY = this.getY() + (double)0.5F + this.random.nextDouble() * ((double)this.height + (double)3.0F);
         double spawnZ = this.getZ() + Math.sin(angle) * radius;
         this.level.addParticle(ParticleTypes.REDSTONE, spawnX, spawnY, spawnZ, (double)1.0F, (double)1.0F, (double)1.0F, new int[0]);
      }

      if (this.random.nextInt(2) == 0) {
         this.level.addParticle(ParticleTypes.REDSTONE, targetX + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * 1.6, targetY + (this.random.nextDouble() - (double)0.5F) * 1.4, targetZ + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * 1.6, (double)1.0F, (double)1.0F, (double)1.0F, new int[0]);
      }

   }

   private void summon() {
      this.yd = (double)0.0F;
      this.getY() = this.yo;
      this.setParasiteStatus(30);
      this.getNavigation().stop();
      if (this.tickCount % 20 == 0) {
         ++this.border;
         this.level.broadcastEntityEvent(this, (byte)100);
         if (!this.getCloneC() && this.getTarget() != null) {
            if (!this.getTarget().isAlive()) {
               ++this.border;
            }
         } else {
            this.skillSummon = true;
            this.setParasiteStatus(0);
            this.border = 0;
            this.limit = 0;
         }

         if (this.border == 3) {
            EntityOrbVoid orb = new EntityOrbVoid(this.level, this, 8, 80, true);
            orb.copyPosition(this);
            double off = (double)10.0F;
            orb.getY() += (double)this.height + off;
            orb.offsetOrb = off;
            this.level.addFreshEntity(orb);
            this.playSound(SRPSounds.KIRIN_SHOOT.get(), this.getSoundVolume() * 2.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.spawnJudgementCuts(this.getTarget());
         }

         if (this.border > 12) {
            this.skillSummon = true;
            this.setParasiteStatus(0);
            this.border = 0;
            this.limit = 0;
         }

      }
   }

   private double getRandomSignedRange(double min, double max) {
      double value = min + this.random.nextDouble() * (max - min);
      return this.random.nextBoolean() ? value : -value;
   }

   private void updateFloating() {
      this.fallDistance = 0.0F;
      ++this.floatBob;
      double bob = Math.sin((double)(this.tickCount + this.floatBob) * 0.12) * 0.06;
      BlockPos base = new BlockPos(this.getX(), this.getY() + 0.1, this.getZ());
      BlockPos ground = null;

      for(int i = 0; i <= 24; ++i) {
         BlockPos p = base.below(i);
         if (this.level.getBlockState(p).isSolidRender()) {
            ground = p;
            break;
         }
      }

      if (ground == null) {
         this.yd = (double)0.0F;
         ++this.noGroundTicks;
         if (!this.level.isClientSide && this.noGroundTicks >= 40 && EntityAIKirinBlink.tryBlinkToNearbyLand(this, 48, 20)) {
            this.noGroundTicks = 0;
         }

      } else {
         this.noGroundTicks = 0;
         double targetY = (double)ground.getY() + (double)1.0F + 0.35 + bob;
         double dy = targetY - this.getY();
         double accel = dy > (double)0.0F ? dy * 0.12 : dy * 0.06;
         this.yd += accel;
         if (this.yd > 0.16) {
            this.yd = 0.16;
         }

         if (this.yd < -0.16) {
            this.yd = -0.16;
         }

      }
   }

   static {
      BLINK_POS = EntityDataManager.defineId(EntityKirin.class, DataSerializers.BLOCK_POS);
      BLINK_TICKS = EntityDataManager.defineId(EntityKirin.class, DataSerializers.INT);
      JUDGEMENT_CUT_CHARGE_TICKS = EntityDataManager.defineId(EntityKirin.class, DataSerializers.INT);
      JUDGEMENT_CUT_AURA_END_TICKS = EntityDataManager.defineId(EntityKirin.class, DataSerializers.INT);
   }

   private static class KirinPendingSlash {
      int targetId;
      int delay;
      double dirX;
      double dirZ;
      double beforeTarget;
      double sideOffset;
      double verticalOffset;
      float yaw;
      float pitch;
      float roll;
      float length;
      float damage;
      int growTicks;
      int lifeTicks;

      KirinPendingSlash(int targetId, int delay, double dirX, double dirZ, double beforeTarget, double sideOffset, double verticalOffset, float yaw, float pitch, float roll, float length, float damage, int growTicks, int lifeTicks) {
         this.targetId = targetId;
         this.delay = delay;
         this.dirX = dirX;
         this.dirZ = dirZ;
         this.beforeTarget = beforeTarget;
         this.sideOffset = sideOffset;
         this.verticalOffset = verticalOffset;
         this.yaw = yaw;
         this.pitch = pitch;
         this.roll = roll;
         this.length = length;
         this.damage = damage;
         this.growTicks = growTicks;
         this.lifeTicks = lifeTicks;
      }
   }
   private int voidCool;
   private int voidCoolTotal;
   private int floatBob;
   private final ArrayList<KirinPendingSlash> pendingJudgementCuts = new ArrayList();
   private static final int FLOAT_GROUND_SCAN = 24;
   private static final double FLOAT_HOVER_HEIGHT = 0.35;
   private static final double FLOAT_BOB_AMPLITUDE = 0.06;
   private int noGroundTicks = 0;
   private static final double FLOAT_UP_MAX = 0.16;
   private static final double FLOAT_DOWN_MAX = -0.16;
   private static final DataParameter<BlockPos> BLINK_POS;
   private static final DataParameter<Integer> BLINK_TICKS;
   private static final DataParameter<Integer> JUDGEMENT_CUT_CHARGE_TICKS;
   private static final DataParameter<Integer> JUDGEMENT_CUT_AURA_END_TICKS;
   private int limit;
   private int border;
   private boolean skillSummon;
   private boolean skillJudgementCut;
   private int judgementCutSkillTicks;
   private boolean judgementCutQueued;
}
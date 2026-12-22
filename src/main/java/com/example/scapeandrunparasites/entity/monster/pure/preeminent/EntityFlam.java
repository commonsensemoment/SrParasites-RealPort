package com.example.scapeandrunparasites.entity.monster.pure.preeminent;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.EntityOrbScary;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityFlam extends EntityPPreeminent {
   private EntityPPreeminent father;
   private BlockPos targetP;
   private int activationF;
   private boolean moveM;
   private byte typeDead;
   private byte steadyD;
   protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityFlam.class, DataSerializers.BYTE);

   public EntityFlam(EntityType<? extends EntityFlam> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      this.canModRender = 1;
      this.xpReward = SRPAttributes.XP_LiTTLE;
      if (SRPConfigMobs.emanaMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.emanaMaxY, true));
      }
   }

   public EntityFlam(World worldIn) {
      this(SRPEntities.FLAM.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 89;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(4, new AIChargeAttack());
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.FLAM_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.FLAM_ARMOR)
              .add(Attributes.ATTACK_DAMAGE, 1.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.FLAM_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.preeminentFollow);
   }

   public void setDamageATT(EntityParasiteBase in) {
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(in.getAttributeValue(Attributes.ATTACK_DAMAGE) * 2.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.isNoAi()) {
         if (!this.level.isClientSide) {
            if (this.moveM) {
               ++this.activationF;
            }

            if (this.getX() == this.xo && this.getZ() == this.zo) {
               ++this.steadyD;
            }

            if (this.steadyD > 20) {
               this.DeadDead();
               return;
            }

            if (this.targetP == null || this.father == null) {
               this.activationF += 5000;
               this.DeadDead();
               return;
            }

            if (this.tickCount % 20 == 0 && this.getBlockH() != 0.0F) {
               this.skillBreakBlocks();
            }

            if (4.0D > this.blockPosition().distSqr(this.targetP) || this.moveM) {
               this.DeadDead();
               return;
            }

            if (this.tickCount > 400) {
               this.activationF += 5000;
               this.DeadDead();
               return;
            }
         }
      }
   }

   protected void selfExplode() {
      if (this.level.isClientSide) {
         this.spawnEffectsGore();
      }

      if (!this.level.isClientSide) {
         this.spawnGore();
         this.playSound(SRPSounds.MOBEXPLOTION.get(), 1.0F, 1.0F);
         this.dead = true;
         this.remove();
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY() - (double)2.0F, this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)4.0F);

         for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (!(mob instanceof EntityParasiteBase)) {
               this.doHurtTarget(mob);
            }
         }

         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY() - (double)2.0F, this.getZ());
         entityareaeffectcloud.setRadius(this.orbHeight * 3.5F, 0.5F);
         entityareaeffectcloud.setWaitTime(10);
         entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() / 2);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 2));
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.WITHER, 300, 2));
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
         this.level.addFreshEntity(entityareaeffectcloud);
      }

   }

   public void DeadDead() {
      ++this.activationF;
      this.moveControl.setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0D);
      this.moveM = true;
      if (this.activationF >= 20) {
         switch (this.typeDead) {
            case 1:
               this.selfExplode();
               break;
            case 2:
               Entity ttt = new EntityOrbScary(this.level, this.father, this.fuseOrb, this.orbStartTimer, false);
               ttt.copyPosition(this);
               ttt.setPos(ttt.getX(), ttt.getY() - 3.0D, ttt.getZ());
               this.level.addFreshEntity(ttt);
               this.playSound(SRPSounds.ORB_S.get(), 1.0F, 1.0F);
               break;
            case 3:
               if (this.targetP != null) {
                  if (16.0D > this.blockPosition().distSqr(this.targetP)) {
                     this.father.copyPosition(this);
                     this.father.setTeleFlam(false);
                  } else {
                     switch (this.random.nextInt(2)) {
                        case 0:
                           this.selfExplode();
                           break;
                        case 1:
                           Entity ttt1 = new EntityOrbScary(this.level, this.father, this.fuseOrb, this.orbStartTimer, false);
                           ttt1.copyPosition(this);
                           ttt1.setPos(ttt1.getX(), ttt1.getY() - 3.0D, ttt1.getZ());
                           this.level.addFreshEntity(ttt1);
                           this.playSound(SRPSounds.ORB_S.get(), 1.0F, 1.0F);
                           break;
                     }
                  }
               } else {
                  switch (this.random.nextInt(2)) {
                     case 0:
                        this.selfExplode();
                        break;
                     case 1:
                        Entity ttt1 = new EntityOrbScary(this.level, this.father, this.fuseOrb, this.orbStartTimer, false);
                        ttt1.copyPosition(this);
                        ttt1.setPos(ttt1.getX(), ttt1.getY() - 2.0D, ttt1.getZ());
                        this.level.addFreshEntity(ttt1);
                        this.playSound(SRPSounds.ORB_S.get(), 1.0F, 1.0F);
                        break;
                  }
               }
               break;
         }

         this.spawnCyst();
         this.remove();
      }
   }

   public void setFatherTo(EntityPPreeminent in, int typeIn) {
      this.father = in;
      this.typeDead = (byte) typeIn;
   }

   @Override
   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   @Override
   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      super.setTarget(entitylivingbaseIn);
      if (entitylivingbaseIn != null) {
         this.targetP = entitylivingbaseIn.blockPosition();
      }
   }

   @Override
   protected boolean summonFlam(LivingEntity in) {
      return false;
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.5F;
   }

   @Override
   public void move(MoverType type, Vector3d pos) {
      if (!this.moveM) {
         super.move(type, pos);
      }
      this.checkInsideBlocks();
   }
   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte) 0);
   }
   protected void spawnGore() {
      double i1 = (double) MathHelper.floor(this.getY() + 0.1D);
      double l1 = this.getX();
      double i2 = this.getZ();
      for (int i = 0; 10 > i && SRPConfig.paraGore; ++i) {
         double d0 = (double) ((float) this.getX() + this.level.random.nextFloat());
         double d1 = (double) ((float) this.getY() + this.level.random.nextFloat());
         double d2 = (double) ((float) this.getZ() + this.level.random.nextFloat());
         double d3 = d0 - this.getX();
         double d4 = d1 - this.getY();
         double d5 = d2 - this.getZ();
         double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
         d3 /= d6;
         d4 /= d6;
         d5 /= d6;
         double d7 = 0.5D / (d6 / 4.0D + 0.1D);
         d7 *= (double) (this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
         d3 *= d7;
         d4 = d4 * d7 * 2.0D;
         d5 *= d7;
         EntityGore bomb = new EntityGore(this.level);
         bomb.setType((byte) 12);
         bomb.copyPosition(this);
         bomb.setMotion(d3, d4, d5, 0.25D, 0.65D);
         this.level.addFreshEntity(bomb);
      }
   }
   private boolean getVexFlag(int mask) {
      int i = this.entityData.get(VEX_FLAGS);
      return (i & mask) != 0;
   }
   private void setVexFlag(int mask, boolean value) {
      int i = this.entityData.get(VEX_FLAGS);
      if (value) {
         i |= mask;
      } else {
         i &= ~mask;
      }
      this.entityData.set(VEX_FLAGS, (byte) (i & 255));
   }
   public boolean isCharging() {
      return this.getVexFlag(1);
   }
   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }
   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 100) {
         for (int i = 0; 1 >= i; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }
   }
   @Override
   public void skillBreakBlocks() {
      if (this.isAlive()) {
         if (this.getBlockH() != 0.0F) {
            int blocksbroke = 0;
            int i1 = MathHelper.floor(this.getY() + 0.1D);
            double l1 = this.getX();
            double i2 = this.getZ();
            boolean flag = false;
            int Brangeatm = this.BGrange;
            int offsetT = 0;
            for (int k2 = -1 * this.BGrange; k2 <= 1 * this.BGrange; ++k2) {
               for (int l2 = -1 * this.BGrange; l2 <= 1 * this.BGrange; ++l2) {
                  for (int j = -1; j <= this.BGheight + 1; ++j) {
                     double i3 = l1 + (double) k2;
                     double k = (double) (i1 + j);
                     double l = i2 + (double) l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = this.level.getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                     if (bHard <= this.getBlockH() && bHard >= 0.0F && (!(block instanceof IMetaName) || block == SRPBlocks.ParasiteCanister.get()) && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get()) {
                        String name = block.getRegistryName().toString();
                        if (!this.blockException(name) && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                           if (!SRPConfig.cystActive) {
                              this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                           } else {
                              int meta = 0;
                              flag = this.destroyBlockPos(blockpos, false) || flag;
                              if (SRPConfig.doTileDrops) {
                                 this.addToBlockInv(name + ";" + meta);
                              }
                           }
                           ++blocksbroke;
                        }
                     }
                  }
               }
            }
            this.BGrange = Brangeatm;
            this.SkillBGflag = true;
         }
      }
   }
   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityFlam vex) {
         super(vex);
      }
      @Override
      public void tick() {
         if (this.operation == MovementController.Action.MOVE_TO && !EntityFlam.this.moveM) {
            Vector3d vector3d = new Vector3d(this.wantedX - EntityFlam.this.getX(), this.wantedY - EntityFlam.this.getY(), this.wantedZ - EntityFlam.this.getZ());
            double d0 = vector3d.length();
            if (d0 < EntityFlam.this.getBoundingBox().getSize()) {
               this.operation = MovementController.Action.WAIT;
               EntityFlam.this.setDeltaMovement(EntityFlam.this.getDeltaMovement().scale(0.5D));
            } else {
               EntityFlam.this.setDeltaMovement(EntityFlam.this.getDeltaMovement().add(vector3d.scale(this.speedModifier * 0.05D / d0)));
               if (EntityFlam.this.getTarget() == null) {
                  Vector3d vector3d1 = EntityFlam.this.getDeltaMovement();
                  EntityFlam.this.yRot = -((float) MathHelper.atan2(vector3d1.x, vector3d1.z)) * (180F / (float) Math.PI);
                  EntityFlam.this.yBodyRot = EntityFlam.this.yRot;
               } else {
                  double d2 = EntityFlam.this.getTarget().getX() - EntityFlam.this.getX();
                  double d1 = EntityFlam.this.getTarget().getZ() - EntityFlam.this.getZ();
                  EntityFlam.this.yRot = -((float) MathHelper.atan2(d2, d1)) * (180F / (float) Math.PI);
                  EntityFlam.this.yBodyRot = EntityFlam.this.yRot;
               }
            }
         }
      }
   }
   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
      @Override
      public boolean canUse() {
         return !EntityFlam.this.getMoveControl().hasWanted() && EntityFlam.this.random.nextInt(7) == 0 && !EntityFlam.this.moveM;
      }
      @Override
      public boolean canContinueToUse() {
         return false;
      }
      @Override
      public void tick() {
         BlockPos blockpos = EntityFlam.this.blockPosition();
         byte flag = 1;
         double speed = 1.0D;
         if (EntityFlam.this.getTarget() != null && EntityFlam.this.getTarget().isAlive()) {
            EntityFlam.this.targetP = EntityFlam.this.getTarget().blockPosition();
         }
         if (EntityFlam.this.targetP != null) {
            blockpos = EntityFlam.this.targetP;
            flag = 2;
         }
         for (int i = 0; 3 > i; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityFlam.this.random.nextInt(15) - 7, EntityFlam.this.random.nextInt(11) - 5, EntityFlam.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityFlam.this.random.nextInt(6) - 2, EntityFlam.this.random.nextInt(7) - 2, EntityFlam.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityFlam.this.random.nextInt(4) + 3, EntityFlam.this.random.nextInt(5) + 4, EntityFlam.this.random.nextInt(4) + 3);
            }
            if (EntityFlam.this.level.isEmptyBlock(blockpos1)) {
               EntityFlam.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
               if (EntityFlam.this.getTarget() == null) {
                  EntityFlam.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
               }
               break;
            }
         }
      }
   }
   class AIChargeAttack extends Goal {
      public AIChargeAttack() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
      @Override
      public boolean canUse() {
         if (EntityFlam.this.targetP != null && !EntityFlam.this.getMoveControl().hasWanted() && EntityFlam.this.random.nextInt(7) == 0 && !EntityFlam.this.moveM) {
            return EntityFlam.this.blockPosition().distSqr(EntityFlam.this.targetP) > 4.0D;
         } else {
            return false;
         }
      }
      @Override
      public boolean canContinueToUse() {
         return EntityFlam.this.isCharging() && EntityFlam.this.targetP != null && !EntityFlam.this.moveM;
      }
      @Override
      public void start() {
         if (EntityFlam.this.getTarget() != null && EntityFlam.this.getTarget().isAlive()) {
            EntityFlam.this.targetP = EntityFlam.this.getTarget().blockPosition();
         }
         EntityFlam.this.moveControl.setWantedPosition((double) EntityFlam.this.targetP.getX() + 0.5D, (double) (EntityFlam.this.targetP.getY() + 2), (double) EntityFlam.this.targetP.getZ() + 0.5D, 0.8D);
         EntityFlam.this.setCharging(true);
      }
      @Override
      public void stop() {
         EntityFlam.this.setCharging(false);
      }
      @Override
      public void tick() {
         if (EntityFlam.this.getTarget() != null && EntityFlam.this.getTarget().isAlive()) {
            EntityFlam.this.targetP = EntityFlam.this.getTarget().blockPosition();
         }
         if (EntityFlam.this.targetP != null) {
            double d0 = EntityFlam.this.blockPosition().distSqr(EntityFlam.this.targetP);
            if (9.0D > d0) {
               EntityFlam.this.moveControl.setWantedPosition((double) EntityFlam.this.targetP.getX() + 0.5D, (double) (EntityFlam.this.targetP.getY() + 2), (double) EntityFlam.this.targetP.getZ() + 0.5D, 0.8D);
            }
         }
      }
   }
}
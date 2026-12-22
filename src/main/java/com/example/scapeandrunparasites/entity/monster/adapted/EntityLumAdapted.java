package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeNotGround;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSwim;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityLumAdapted extends EntityPAdapted implements EntityCutomAttack, EntityCanSwim {
   protected static final DataParameter<Byte> VEX_FLAGS;

   public EntityLumAdapted(EntityType<? extends EntityLumAdapted> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.borderOrb = -1;
      this.goalSelector.removeGoal(this.folow);
      this.goalSelector.removeGoal(this.aiWander);
      this.noCulling = true;
   }
   
   public EntityLumAdapted(World worldIn) {
      this(SRPEntities.LUMADAPTED.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 81;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeNotGround(this, (double)7.0F, SRPConfig.adaptedFollow, 0.08, false, 0, 4));
      this.goalSelector.addGoal(6, new AIMoveRandom());
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   protected PathNavigator createNavigation(World worldIn) {
      return new SwimmerPathNavigator(this, worldIn);
   }

   public void aiStep() {
      if (!this.isNoAi()) {
         this.liquidLeap = 0;
         super.aiStep();
         if (this.field_70171_ac) {
            this.setNoGravity(true);
         } else {
            this.setNoGravity(false);
         }

         this.liquidLeap = 0;
         if (!this.level.isClientSide) {
            if (this.getTarget() != null) {
               this.setParasiteStatus(1);
            }

            if (this.tickCount % 20 == 0) {
            }
         }

      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      return super.hurt(source, amount);
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         entityIn.yd += -0.9645;
      }

      return flag;
   }

   public boolean attackEntityAsMobAOE(Entity entityIn) {
      return this.doHurtTarget(entityIn);
   }

   public float getStandingEyeHeight() {
      return 1.0F;
   }

   public void killed(LivingEntity entityLivingIn) {
      super.killed(entityLivingIn);
   }

   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
      }

      return flag;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.LUM_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.LUM_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.LUM_DEATH.get();
   }

   public boolean canBreatheUnderwater() {
      return true;
   }

   public boolean checkSpawnRules() {
      return this.level.getDifficulty() != Difficulty.PEACEFUL && SRPConfig.spawnDays <= (int)this.level.getGameTime();
   }

   public boolean checkSpawnObstruction() {
      return this.level.func_72917_a(this.getBoundingBox(), this);
   }

   public int getAmbientSoundInterval() {
      return 0;
   }

   public boolean isPersistenceRequired() {
      return true;
   }

   protected int getExperienceReward(PlayerEntity player) {
      return 1 + this.level.random.nextInt(3);
   }

   public void baseTick() {
      int i = this.getAirSupply();
      super.baseTick();
      if (!this.isNoAi()) {
         if (this.isAlive() && !this.isInWater()) {
            --i;
            this.setAirSupply(i);
            if (this.getAirSupply() == -20) {
               this.setAirSupply(0);
               this.hurt(DamageSource.DROWN, 2.0F);
            }
         } else {
            this.setAirSupply(300);
         }

      }
   }

   public boolean isPushedByFluid() {
      return false;
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(7);
         }
      }

      return floo;
   }

   public void skillBreakBlocks() {
      if (!this.removed) {
         if (this.getBlockH() != 0.0F) {
            int blocksbroke = 0;
            if (ForgeEventFactory.getMobGriefingEvent(this.level, this)) {
               int i1 = MathHelper.floor(this.getY() + 0.1);
               double l1 = this.getX();
               double i2 = this.getZ();
               boolean flag = false;
               int Brangeatm = this.BGrange;
               int offsetT = -2;
               if (this.getTarget() != null) {
                  LivingEntity target = this.getTarget();
                  if (target.distanceToSqr(this.getX(), target.getY(), this.getZ()) < (double)9.0F) {
                     if (target.getY() - this.getY() < (double)-1.0F) {
                        offsetT -= 2;
                        if (!this.onGround) {
                           --offsetT;
                        }
                     } else if (target.getY() - this.getY() > (double)2.0F) {
                        ++offsetT;
                        this.BGrange = 0;
                     }
                  }
               }

               for(int k2 = -1 * this.BGrange; k2 <= 1 * this.BGrange; ++k2) {
                  for(int l2 = -1 * this.BGrange; l2 <= 1 * this.BGrange; ++l2) {
                     for(int j = 1 + offsetT; j <= this.BGheight; ++j) {
                        double i3 = l1 + (double)k2;
                        double k = (double)(i1 + j);
                        double l = i2 + (double)l2;
                        BlockPos blockpos = new BlockPos(i3, k, l);
                        BlockState iblockstate = this.level.getBlockState(blockpos);
                        Block block = iblockstate.getBlock();
                        float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                        if (bHard <= this.getBlockH() && bHard >= 0.0F && (!(block instanceof IMetaName) || block == SRPBlocks.ParasiteCanister.get()) && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get() && block != SRPBlocks.dodN.get() && !(block instanceof FlowingFluidBlock) && !(block instanceof BlockPortal) && !(block instanceof BlockEndGateway) && !(block instanceof BlockEndPortalFrame) && iblockstate.getMaterial() != Material.field_151567_E) {
                           String name = block.getRegistryName().toString();
                           if (!this.blockException(name) && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                              if (!SRPConfig.cystActive) {
                                 this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                              } else {
                                 int meta = block.getValue(iblockstate);
                                 flag = this.destroyBlockPos(blockpos, false) || flag;
                                 if (SRPConfig.doTileDrops) {
                                    this.addToBlockInv(name + ";" + meta);
                                 }
                              }

                              if (SRPConfigMobs.lumWaterPlacement) {
                                 this.level.setBlock(blockpos, Blocks.WATER.defaultBlockState(), 3);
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
   }

   public void move(MoverType type, double x, double y, double z) {
      super.move(type, x, y, z);
      this.checkInsideBlocks();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte)0);
   }

   private boolean getVexFlag(int mask) {
      int i = (Byte)this.entityData.get(VEX_FLAGS);
      return (i & mask) != 0;
   }

   private void setVexFlag(int mask, boolean value) {
      int i = (Byte)this.entityData.get(VEX_FLAGS);
      if (value) {
         i |= mask;
      } else {
         i &= ~mask;
      }

      this.entityData.set(VEX_FLAGS, (byte)(i & 255));
   }

   static {
      VEX_FLAGS = EntityDataManager.defineId(EntityLumAdapted.class, DataSerializers.BYTE);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityLumAdapted vex) {
         super(vex);
      }

      public void tick() {
         if (this.operation == Action.MOVE_TO) {
            double d0 = this.wantedX - EntityLumAdapted.this.getX();
            double d1 = this.wantedY - EntityLumAdapted.this.getY();
            double d2 = this.wantedZ - EntityLumAdapted.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityLumAdapted.this.getBoundingBox().getSize()) {
               this.operation = Action.WAIT;
               EntityLumAdapted var10000 = EntityLumAdapted.this;
               var10000.xd *= (double)0.5F;
               var10000 = EntityLumAdapted.this;
               var10000.yd *= (double)0.5F;
               var10000 = EntityLumAdapted.this;
               var10000.zd *= (double)0.5F;
            } else {
               EntityLumAdapted var16 = EntityLumAdapted.this;
               var16.xd += d0 / d3 * 0.05 * this.speedModifier;
               var16 = EntityLumAdapted.this;
               var16.yd += d1 / d3 * 0.05 * this.speedModifier;
               var16 = EntityLumAdapted.this;
               var16.zd += d2 / d3 * 0.05 * this.speedModifier;
               if (EntityLumAdapted.this.getTarget() == null) {
                  EntityLumAdapted.this.yRot = -((float)MathHelper.atan2(EntityLumAdapted.this.xd, EntityLumAdapted.this.zd)) * (180F / (float)Math.PI);
                  EntityLumAdapted.this.yBodyRot = EntityLumAdapted.this.yRot;
               } else {
                  double d4 = EntityLumAdapted.this.getTarget().getX() - EntityLumAdapted.this.getX();
                  double d5 = EntityLumAdapted.this.getTarget().getZ() - EntityLumAdapted.this.getZ();
                  EntityLumAdapted.this.yRot = -((float)MathHelper.atan2(d4, d5)) * (180F / (float)Math.PI);
                  EntityLumAdapted.this.yBodyRot = EntityLumAdapted.this.yRot;
               }
            }
         }

      }
   }

   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(1);
      }

      public boolean canUse() {
         return EntityLumAdapted.this.random.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityLumAdapted.this);
         byte flag = 1;
         double speed = 0.24;
         if (EntityLumAdapted.this.getTarget() != null) {
            if (EntityLumAdapted.this.distanceToSqr(EntityLumAdapted.this.getTarget()) > (double)100.0F) {
               blockpos = new BlockPos(EntityLumAdapted.this.getTarget());
               flag = 2;
            } else if (EntityLumAdapted.this.distanceToSqr(EntityLumAdapted.this.getTarget()) < (double)36.0F) {
               blockpos = new BlockPos(EntityLumAdapted.this.getTarget());
               flag = 3;
            }
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityLumAdapted.this.random.nextInt(15) - 7, EntityLumAdapted.this.random.nextInt(11) - 5, EntityLumAdapted.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityLumAdapted.this.random.nextInt(6) - 2, EntityLumAdapted.this.random.nextInt(7) - 2, EntityLumAdapted.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityLumAdapted.this.random.nextInt(4) + 3, EntityLumAdapted.this.random.nextInt(5) + 4, EntityLumAdapted.this.random.nextInt(4) + 3);
            }

            if (EntityLumAdapted.this.level.getBlockState(blockpos1).getMaterial() == Material.WATER) {
               EntityLumAdapted.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, speed);
               if (EntityLumAdapted.this.getTarget() == null) {
                  EntityLumAdapted.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
               }
               break;
            }
         }

      }
   }
}

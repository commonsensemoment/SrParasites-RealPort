package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeNotGround;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSwim;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.EnumSet;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityLum extends EntityPPrimitive implements EntityCanSwim, EntityCutomAttack {
    protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityLum.class, DataSerializers.BYTE);

    public EntityLum(EntityType<? extends EntityLum> type, World worldIn) {
        super(type, worldIn);
        this.moveControl = new AIMoveControl(this);
        this.borderOrb = -1;
        this.goalSelector.removeGoal(this.folow);
        this.goalSelector.removeGoal(this.aiWander);
        this.noCulling = true;
    }

    public EntityLum(World worldIn) {
        this(SRPEntities.LUM.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 66;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeNotGround(this, (double)4.0F, SRPConfig.primitiveFollow, 0.08, false, 0, 3));
        this.goalSelector.addGoal(6, new AIMoveRandom());
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.LUM_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.LUM_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.LUM_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.LUM_KD_RESISTANCE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    protected PathNavigator createNavigation(World worldIn) {
        return new SwimmerPathNavigator(this, worldIn);
    }

    @Override
    public void aiStep() {
        if (!this.isNoAi()) {
            this.liquidLeap = 0;
            super.aiStep();
            this.setNoGravity(this.isInWater());
            this.liquidLeap = 0;
            if (!this.level.isClientSide && this.getTarget() != null) {
                this.setParasiteStatus(1);
            }
        }
    }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      return super.hurt(source, amount);
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         entityIn.yd += -0.5645;
      }

      return flag;
   }

    @Override
    public boolean attackEntityAsMobAOE(Entity entityIn) {
        return this.doHurtTarget(entityIn);
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.LUM_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.LUM_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.LUM_DEATH.get();
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.WATER;
    }

    @Override
    public boolean checkSpawnRules(IWorld worldIn, SpawnReason spawnReasonIn) {
      return this.level.getDifficulty() != Difficulty.PEACEFUL && SRPConfig.spawnDays <= (int)this.level.getGameTime();
    }

    @Override
    public boolean checkSpawnObstruction(IWorldReader worldIn) {
        return worldIn.isUnobstructed(this);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 0;
    }

    @Override
    protected int getExperienceReward(PlayerEntity player) {
        return 1 + this.level.random.nextInt(3);
    }

    @Override
    public void baseTick() {
        int i = this.getAirSupply();
        super.baseTick();
        if (!this.isNoAi()) {
            if (this.isAlive() && !this.isInWaterOrBubble()) {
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

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
            this.setSkin(7);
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

    @Override
    public void move(MoverType type, Vector3d pos) {
        super.move(type, pos);
        this.checkInsideBlocks();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VEX_FLAGS, (byte) 0);
    }

    class AIMoveControl extends MovementController {
        public AIMoveControl(EntityLum vex) {
            super(vex);
        }

        @Override
        public void tick() {
            if (this.operation == MovementController.Action.MOVE_TO) {
                double d0 = this.wantedX - EntityLum.this.getX();
                double d1 = this.wantedY - EntityLum.this.getY();
                double d2 = this.wantedZ - EntityLum.this.getZ();
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                d3 = (double) MathHelper.sqrt(d3);
                if (EntityLum.this.getBoundingBox().getSize() > d3) {
                    this.operation = MovementController.Action.WAIT;
                    EntityLum.this.setDeltaMovement(EntityLum.this.getDeltaMovement().scale(0.5D));
                } else {
                    EntityLum.this.setDeltaMovement(EntityLum.this.getDeltaMovement().add(d0 / d3 * 0.05D * this.speedModifier, d1 / d3 * 0.05D * this.speedModifier, d2 / d3 * 0.05D * this.speedModifier));
                    if (EntityLum.this.getTarget() == null) {
                        EntityLum.this.yRot = -((float) MathHelper.atan2(EntityLum.this.getDeltaMovement().x, EntityLum.this.getDeltaMovement().z)) * (180.0F / (float) Math.PI);
                        EntityLum.this.yBodyRot = EntityLum.this.yRot;
                    } else {
                        double d4 = EntityLum.this.getTarget().getX() - EntityLum.this.getX();
                        double d5 = EntityLum.this.getTarget().getZ() - EntityLum.this.getZ();
                        EntityLum.this.yRot = -((float) MathHelper.atan2(d4, d5)) * (180.0F / (float) Math.PI);
                        EntityLum.this.yBodyRot = EntityLum.this.yRot;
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
            return EntityLum.this.random.nextInt(7) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void tick() {
            BlockPos blockpos = EntityLum.this.blockPosition();
            byte flag = 1;
            double speed = 0.19D;
            if (EntityLum.this.getTarget() != null) {
                if (EntityLum.this.distanceToSqr(EntityLum.this.getTarget()) > 100.0D) {
                    blockpos = EntityLum.this.getTarget().blockPosition();
                    flag = 2;
                } else if (36.0D > EntityLum.this.distanceToSqr(EntityLum.this.getTarget())) {
                    blockpos = EntityLum.this.getTarget().blockPosition();
                    flag = 3;
                }
            }
            for (int i = 0; 3 > i; ++i) {
                BlockPos blockpos1 = blockpos.offset(EntityLum.this.random.nextInt(15) - 7, EntityLum.this.random.nextInt(11) - 5, EntityLum.this.random.nextInt(15) - 7);
                if (flag == 2) {
                    blockpos1 = blockpos.offset(EntityLum.this.random.nextInt(6) - 2, EntityLum.this.random.nextInt(7) - 2, EntityLum.this.random.nextInt(6) - 2);
                } else if (flag == 3) {
                    blockpos1 = blockpos.offset(EntityLum.this.random.nextInt(4) + 3, EntityLum.this.random.nextInt(5) + 4, EntityLum.this.random.nextInt(4) + 3);
                }
                if (EntityLum.this.level.getBlockState(blockpos1).getMaterial() == Material.WATER) {
                    EntityLum.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
                    if (EntityLum.this.getTarget() == null) {
                        EntityLum.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }
}
package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeNotGround;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanFly;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSwim;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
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
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;

public class EntityInfSquid extends EntityPInfected implements EntityCanSwim, EntityCutomAttack {
    protected static final DataParameter<Byte> VEX_FLAGS = EntityDataManager.defineId(EntityInfSquid.class, DataSerializers.BYTE);

    public EntityInfSquid(EntityType<? extends EntityInfSquid> type, World worldIn) {
        super(type, worldIn);
        this.moveControl = new AIMoveControl(this);
        this.canModRender = 0;
        this.type = 15;
        this.goalSelector.removeGoal(this.folow);
        this.goalSelector.removeGoal(this.aiWander);
    }

    public EntityInfSquid(World worldIn) {
        this(SRPEntities.INF_SQUID.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 307;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infsquidCanSpawnAssimilatedNat;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeNotGround(this, (double)3.0F, SRPConfig.primitiveFollow, 0.05, false, 0, 1));
        this.goalSelector.addGoal(6, new AIMoveRandom());
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityPInfected.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFSQUID_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFSQUID_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFSQUID_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFSQUID_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

    @Override
    protected PathNavigator createNavigation(World worldIn) {
        return new SwimmerPathNavigator(this, worldIn);
    }

   public void aiStep() {
      if (!this.isNoAi()) {
         this.liquidLeap = 0;
         super.aiStep();
         this.setNoGravity(this.field_70171_ac);
         this.liquidLeap = 0;
      }
   }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
        return this.getBbHeight() * 0.8F;
    }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDSQUID_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INFECTEDSQUID_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.INFECTEDSQUID_DEATH.get();
   }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.PIG_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean attackEntityAsMobAOE(Entity entityIn) {
        return this.doHurtTarget(entityIn);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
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
    public boolean isPersistenceRequired() {
        return false;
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
        public AIMoveControl(EntityInfSquid vex) {
            super(vex);
        }

        @Override
        public void tick() {
            if (this.operation == MovementController.Action.MOVE_TO) {
                double d0 = this.wantedX - EntityInfSquid.this.getX();
                double d1 = this.wantedY - EntityInfSquid.this.getY();
                double d2 = this.wantedZ - EntityInfSquid.this.getZ();
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                d3 = (double) MathHelper.sqrt(d3);
                if (EntityInfSquid.this.getBoundingBox().getSize() > d3) {
                    this.operation = MovementController.Action.WAIT;
                    EntityInfSquid.this.setDeltaMovement(EntityInfSquid.this.getDeltaMovement().scale(0.5D));
                } else {
                    EntityInfSquid.this.setDeltaMovement(EntityInfSquid.this.getDeltaMovement().add(d0 / d3 * 0.05D * this.speedModifier, d1 / d3 * 0.05D * this.speedModifier, d2 / d3 * 0.05D * this.speedModifier));
                    if (EntityInfSquid.this.getTarget() == null) {
                        EntityInfSquid.this.yRot = -((float) MathHelper.atan2(EntityInfSquid.this.getDeltaMovement().x, EntityInfSquid.this.getDeltaMovement().z)) * (180.0F / (float) Math.PI);
                        EntityInfSquid.this.yBodyRot = EntityInfSquid.this.yRot;
                    } else {
                        double d4 = EntityInfSquid.this.getTarget().getX() - EntityInfSquid.this.getX();
                        double d5 = EntityInfSquid.this.getTarget().getZ() - EntityInfSquid.this.getZ();
                        EntityInfSquid.this.yRot = -((float) MathHelper.atan2(d4, d5)) * (180.0F / (float) Math.PI);
                        EntityInfSquid.this.yBodyRot = EntityInfSquid.this.yRot;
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
            return EntityInfSquid.this.random.nextInt(7) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void tick() {
            BlockPos blockpos = EntityInfSquid.this.blockPosition();
            byte flag = 1;
            double speed = 0.13D;
            if (EntityInfSquid.this.getTarget() != null) {
                if (EntityInfSquid.this.distanceToSqr(EntityInfSquid.this.getTarget()) > 100.0D) {
                    blockpos = EntityInfSquid.this.getTarget().blockPosition();
                    flag = 2;
                } else if (36.0D > EntityInfSquid.this.distanceToSqr(EntityInfSquid.this.getTarget())) {
                    blockpos = EntityInfSquid.this.getTarget().blockPosition();
                    flag = 3;
                }
            }

            for (int i = 0; 3 > i; ++i) {
                BlockPos blockpos1 = blockpos.offset(EntityInfSquid.this.random.nextInt(15) - 7, EntityInfSquid.this.random.nextInt(11) - 5, EntityInfSquid.this.random.nextInt(15) - 7);
                if (flag == 2) {
                    blockpos1 = blockpos.offset(EntityInfSquid.this.random.nextInt(6) - 2, EntityInfSquid.this.random.nextInt(7) - 2, EntityInfSquid.this.random.nextInt(6) - 2);
                } else if (flag == 3) {
                    blockpos1 = blockpos.offset(EntityInfSquid.this.random.nextInt(4) + 3, EntityInfSquid.this.random.nextInt(5) + 4, EntityInfSquid.this.random.nextInt(4) + 3);
                }
                if (EntityInfSquid.this.level.getBlockState(blockpos1).getMaterial() == Material.WATER) {
                    EntityInfSquid.this.moveControl.setWantedPosition((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, speed);
                    if (EntityInfSquid.this.getTarget() == null) {
                        EntityInfSquid.this.getLookControl().setLookAt((double) blockpos1.getX() + 0.5D, (double) blockpos1.getY() + 0.5D, (double) blockpos1.getZ() + 0.5D, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }
}
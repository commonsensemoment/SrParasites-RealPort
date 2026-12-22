package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityLodo extends EntityParasiteBase {
    private int totalGrowtime = 10;
    private int actualGrowtime = 0;
    protected double buried;

    public EntityLodo(EntityType<? extends MonsterEntity> type, World worldIn) {
        super(type, worldIn);
        this.xpReward = SRPAttributes.XP_LiTTLE;
        this.totalGrowtime = this.random.nextInt(60) + 60;
        this.killcount = -10.0D;
        this.type = 1;
        this.buried = -1.0D;
    }

    public EntityLodo(World worldIn) {
        this(SRPEntities.BUGLIN.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 5;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<LivingEntity>(this, LivingEntity.class,
                entity -> !(entity instanceof WaterMobEntity)
                        && !(entity instanceof CreeperEntity)
                        && !(entity instanceof EntityParasiteBase)
                        && !(entity instanceof AnimalEntity),
                8.0F, 1.0D, 1.0D, net.minecraft.util.EntityPredicates.NO_CREATIVE_OR_SPECTATOR::test));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.LODO_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.LODO_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.LODO_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.LODO_KD_RESISTANCE);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.growTimer();
        this.growStage();
        this.buried();
    }

    public boolean buried() {
      if (this.buried == (double)1.0F) {
         this.level.playLocalSound(this.x() + (double)0.5F, this.y() + (double)0.5F, this.z() + (double)0.5F, SRPSounds.LODO_EMERGE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F, false);
      }
        if (0.0D > this.buried) {
            if (this.getParasiteStatus() == 3) {
                this.setParasiteStatus(0);
            }
            return false;
        }

        this.getNavigation().stop();
        this.setPos(this.xo, this.getY(), this.zo);
        BlockState belowState = this.level.getBlockState(this.blockPosition().below());
        this.buried -= 0.02D;

        for (int i = 0; 2 > i; ++i) {
            this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, belowState),
                    this.getRandomX(1.0D),
                    this.getY(),
                    this.getRandomZ(1.0D),
                    this.random.nextGaussian() * 0.02D,
                    this.random.nextGaussian() * 0.02D,
                    this.random.nextGaussian() * 0.02D);
        }
        return true;
    }

   private double x() {
      return this.getX();
   }

   private double y() {
      return this.getY();
   }

   private double z() {
      return this.getZ();
   }

   protected void doPush(Entity entityIn) {
      super.doPush(entityIn);
      if (entityIn instanceof LivingEntity && this.tickCount % 20 == 0) {
         SRPPotions.applyStackPotion(SRPPotions.COTH_E.get(), (LivingEntity)entityIn, 100, 0);
      }

   }

    protected void growStage() {
        if (!this.level.isClientSide && ((this.actualGrowtime > this.totalGrowtime && ParasiteEventEntity.canSpawnNext) || this.killcount > 1000.0D)) {
            this.playSound(SRPSounds.LODO_MUDO.get(), 1.0F, 1.0F);
            ParasiteEventEntity.spawnNext(this, new EntityMudo(this.level), true, false);
        }
    }

    protected void growTimer() {
        if (!this.level.isClientSide && this.tickCount % 20 == 0) {
            ++this.actualGrowtime;
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 0.3F;
    }

   protected boolean onDeathDislo(DamageSource cause) {
      return false;
   }

    @Override
    protected SoundEvent getAmbientSound() {
        return SRPSounds.LODO_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.LODO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.LODO_DEATH.get();
    }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
   }

   protected SoundEvent getStepSound() {
      return SRPSounds.MOBSILENCE.get();
   }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ruptergrow", this.actualGrowtime);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("ruptergrow")) {
            this.actualGrowtime = compound.getInt("ruptergrow");
        }
    }

    public void setFloorTimer() {
        this.buried = 1.0D;
    }

    @OnlyIn(Dist.CLIENT)
    public double getFloorTimer() {
        return this.buried;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 50) {
            this.buried = 1.0D;
        } else {
            super.handleEntityEvent(id);
        }
    }
}

package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityInfWolf extends EntityPInfected implements EntityCanMelt {
    private static final DataParameter<Float> HEIGH = EntityDataManager.defineId(EntityInfWolf.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> MELTING = EntityDataManager.defineId(EntityInfWolf.class, DataSerializers.BOOLEAN);
    private float aSize;
    private int sound;

   public EntityInfWolf(EntityType<? extends EntityInfWolf> type, World worldIn) {
      super(type, worldIn);
      this.aSize = 1.0F;
      this.canModRender = 1;
      this.type = 13;
      this.fuseTime = 40;
      this.thisMelting = true;
      this.attackSpeedT = 10;
   }

    public EntityInfWolf(World worldIn) {
        this(SRPEntities.INF_WOLF.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 15;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infwolfCanSpawnAssimilatedNat;
    }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)0.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(4, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFWOLF_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFWOLF_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFWOLF_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFWOLF_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(HEIGH, 0.0F);
      this.entityData.define(MELTING, false);
      this.entityData.define(TAMED_WOLF_TEXTURE, false);
   }

   public boolean hasTamedWolfTexture() {
      return (Boolean)this.entityData.get(TAMED_WOLF_TEXTURE);
   }

   public void setTamedWolfTexture(boolean value) {
      this.entityData.set(TAMED_WOLF_TEXTURE, value);
   }

   public boolean func_184652_a(PlayerEntity player) {
      return !this.func_110167_bD();
   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("TamedWolfTexture", this.hasTamedWolfTexture());
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      this.setTamedWolfTexture(compound.getBoolean("TamedWolfTexture"));
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      livingdata = super.finalizeSpawn(difficulty, livingdata);
      if (!this.level.isClientSide) {
         this.setTamedWolfTexture(this.random.nextInt(100) == 0);
      }

      return livingdata;
   }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        float h = this.isMelting() && this.getTHeigh() > 0.0F ? this.getTHeigh() : 0.85F;
        return EntitySize.scalable(0.6F, h);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.melting();
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (1.57F > this.getTHeigh() && !this.level.isClientSide) {
            this.setTHeigh(0.17F);
        }

        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFWOLF_HEADCHANCE >= this.random.nextDouble()) {
         ParasiteSummon.spawnM(this, new String[]{"srparasites:sim_wolfhead;1;1"}, 0, false, this.getCustomName());
        }
    }

    @Override
    public void melt() {
        this.setWait(1000);
        this.entityData.set(HEIGH, 0.85F);
        this.entityData.set(MELTING, true);
    }

    @Override
    public void melting() {
        if (this.isMelting()) {
            if (this.sound % 20 == 0) {
                this.playSound(SRPSounds.INFECTED_MELT.get(), 1.0F, 1.0F);
            }

            ++this.sound;
            if ((double) this.getTHeigh() > 0.7D) {
                this.setaSize(-0.005F);
                this.setTHeigh(-0.01F);
                this.refreshDimensions();
            }

            if (!this.level.isClientSide) {
                if (0.7D >= (double) this.getTHeigh() || this.sound >= 19) {
                    EntityLesh out = new EntityLesh(this.level);
                    out.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
                    if (this.hasCustomName()) {
                        out.setCustomName(this.getCustomName());
                    }

                    this.remove();
                    this.level.addFreshEntity(out);
                    out.setLegs(SRPAttributes.INFWOLF_V, false);
                }
            } else {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 106, 0);
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
        }
    }

    @Override
    public boolean isMelting() {
        return this.entityData.get(MELTING);
    }

    @Override
    public float getTHeigh() {
        return this.entityData.get(HEIGH);
    }

    @Override
    public void setTHeigh(float in) {
        in += this.getTHeigh();
        this.entityData.set(HEIGH, in);
    }

    @Override
    public float getaSize() {
        return this.aSize;
    }

    @Override
    public void setaSize(float in) {
        this.aSize += in;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public float getSelfeFlashIntensity2() {
        return this.aSize;
    }

    @Override
    protected void selfExplode() {
        super.selfExplode();
      ParasiteSummon.spawnM(this, new String[]{SRPConfigMobs.infwolfmob}, 0, false, this.getCustomName());
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return sizeIn.height * 0.8F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDWOLF_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDWOLF_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDWOLF_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.WOLF_STEP, 0.15F, 1.0F);
    }

   static {
      TAMED_WOLF_TEXTURE = EntityDataManager.defineId(EntityInfWolf.class, DataSerializers.BOOLEAN);
      HEIGH = EntityDataManager.defineId(EntityInfWolf.class, DataSerializers.FLOAT);
      MELTING = EntityDataManager.defineId(EntityInfWolf.class, DataSerializers.BOOLEAN);
   }
   private static final DataParameter<Boolean> TAMED_WOLF_TEXTURE;
}
package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.crude.EntityMes;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.SRPReference;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityInfPlayer extends EntityPInfected implements EntityCanMelt {
    private static final DataParameter<Float> HEIGH = EntityDataManager.defineId(EntityInfPlayer.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> MELTING = EntityDataManager.defineId(EntityInfPlayer.class, DataSerializers.BOOLEAN);
    private float aSize;
    private int sound;
    private static final DataParameter<Boolean> HELM = EntityDataManager.defineId(EntityInfPlayer.class, DataSerializers.BOOLEAN);

    public EntityInfPlayer(EntityType<? extends EntityInfPlayer> type, World worldIn) {
        super(type, worldIn);
        this.aSize = 1.0F;
        this.sound = 0;
        this.canModRender = 1;
        this.type = 11;
        this.thisMelting = true;
    }

    public EntityInfPlayer(World worldIn) {
        this(SRPEntities.INF_PLAYER.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 40;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infhumanCanSpawnAssimilatedNat;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.0D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFADVENTURER_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFADVENTURER_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.230000004172325D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFADVENTURER_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFADVENTURER_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HEIGH, 0.0F);
        this.entityData.define(MELTING, false);
        this.entityData.define(HELM, false);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        float h = this.isMelting() && this.getTHeigh() > 0.0F ? this.getTHeigh() : 1.95F;
        return EntitySize.scalable(0.6F, h);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.melting();
        if (!this.level.isClientSide && this.srpTicks == 10 && this.killcount > (double) SRPConfigMobs.infadventurerThrall && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityMes(this.level), true, true);
        }
    }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ASSIM_ADVENTURER_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.ASSIM_ADVENTURER_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.ASSIM_ADVENTURER_DEATH.get();
   }

    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        if (!this.level.isClientSide && this.killcount > (double) SRPConfigMobs.infadventurerThrall && this.isAlive() && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityMes(this.level), true, true);
        }
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (1.57F > this.getTHeigh() && !this.level.isClientSide) {
            this.setTHeigh(0.17F);
        }

        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFADVENTURER_HEADCHANCE >= this.random.nextDouble()) {
         ParasiteSummon.spawnM(this, new String[]{"srparasites:sim_adventurerhead;1;1"}, 0, false, this.getCustomName());
        }
    }

    @Override
    public void melt() {
        this.setWait(1000);
        this.entityData.set(HEIGH, 1.95F);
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
                if (0.7D >= (double) this.getTHeigh() || this.sound >= 127) {
                    EntityLesh out = new EntityLesh(this.level);
                    out.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
                    if (this.hasCustomName()) {
                        out.setCustomName(this.getCustomName());
                    }

                    this.remove();
                    this.level.addFreshEntity(out);
                    out.setLegs(SRPAttributes.INFADVENTURER_V, false);
                }
            } else {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 106, 0);
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
        }
    }

    public boolean helmetSlot() {
        return this.entityData.get(HELM);
    }

    public void setHelmetSlot(boolean in) {
        this.entityData.set(HELM, in);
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
      ParasiteSummon.spawnM(this, new String[]{SRPConfigMobs.infadventurermob}, 0, false, this.getCustomName());
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.73F;
    }

    @Override
    protected void dropFromLootTable(DamageSource damageSourceIn, boolean attackedRecently) {
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        SRPReference.setSimPlayerName(this);
        return floo;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("helmslot", this.helmetSlot());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("helmslot", 99)) {
            this.setHelmetSlot(compound.getBoolean("helmslot"));
        }
    }
}

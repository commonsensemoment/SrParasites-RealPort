package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackSwell;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHorse;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityInfHorse extends EntityPInfected implements EntityCanMelt {
    private static final DataParameter<Float> HEIGH = EntityDataManager.defineId(EntityInfHorse.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> MELTING = EntityDataManager.defineId(EntityInfHorse.class, DataSerializers.BOOLEAN);
    private float aSize;
    private int sound;

    public EntityInfHorse(EntityType<? extends EntityInfHorse> type, World worldIn) {
        super(type, worldIn);
        this.aSize = 1.0F;
        this.canModRender = 1;
        this.type = 11;
        this.fuseTime = 70;
        this.thisMelting = true;
    }

    public EntityInfHorse(World worldIn) {
        this(SRPEntities.INF_HORSE.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 44;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infhorseCanSpawnAssimilatedNat;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.5D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
        this.goalSelector.addGoal(2, new EntityAIAttackSwell(this, 5.0D));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFHORSE_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFHORSE_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.26999999701976773D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFHORSE_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFHORSE_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HEIGH, 0.0F);
        this.entityData.define(MELTING, false);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        float h = this.isMelting() && this.getTHeigh() > 0.0F ? this.getTHeigh() : 1.6F;
        return EntitySize.scalable(1.3964844F, h);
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

        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFHORSE_HEADCHANCE >= this.random.nextDouble()) {
            ParasiteEventEntity.spawnM(this, new String[]{"srparasites:sim_horsehead;1;1"}, 0, false, this.getName().getString());
        }
    }

    @Override
    public void melt() {
        this.setWait(1000);
        this.entityData.set(HEIGH, 1.6F);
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
                if (0.7D >= (double) this.getTHeigh() || this.sound >= 73) {
                    EntityLesh out = new EntityLesh(this.level);
                    out.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
                    if (this.hasCustomName()) {
                        out.setCustomName(this.getCustomName());
                    }

                    this.remove();
                    this.level.addFreshEntity(out);
                    out.setLegs(SRPAttributes.INFHORSE_V, false);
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
    public void setSelfeState(int state) {
        if ((double) this.getMaxHealth() * 0.5D >= (double) this.getHealth()) {
            super.setSelfeState(state);
        }
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.dyingBurst(false, 1);
        }
        super.tick();
    }

    @Override
    protected void selfExplode() {
        if (!this.level.isClientSide) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(3.5D);
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            float dmg = (dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F) * SRPConfigMobs.infhorseExplotionMult;

            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                if (!(mob instanceof EntityParasiteBase)) {
                    mob.hurt(DamageSource.GENERIC, dmg);
                }
            }

            this.playSound(SRPSounds.INFECTEDHORSE_SA2.get(), 2.0F, 1.0F);
            this.dead = true;
            this.remove();
            this.spawnLingeringCloud();
            this.spawnGore();
        } else {
            this.spawnParticles(ParticleTypes.EXPLOSION);
            this.spawnEffectsGore();
        }
    }

    private void spawnLingeringCloud() {
        EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
        entityareaeffectcloud.setRadius(this.getBbWidth() * 1.0F, this.getBbHeight());
        entityareaeffectcloud.setWaitTime(10);
        entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() * 2);
        entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
        entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
        entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
        this.level.addFreshEntity(entityareaeffectcloud);
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.3F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDHORSE_GROWL.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDHORSE_HURT.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDHORSE_DEATH.get();
    }
    @Override
    public EntityPFeral getFeral() {
        return new EntityFerHorse(this.level);
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.HORSE_STEP, 0.15F, 1.0F);
    }
}
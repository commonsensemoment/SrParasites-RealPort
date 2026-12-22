package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerCow;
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
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityInfCow extends EntityPInfected implements EntityCanMelt {
    private static final DataParameter<Float> HEIGH = EntityDataManager.defineId(EntityInfCow.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> MELTING = EntityDataManager.defineId(EntityInfCow.class, DataSerializers.BOOLEAN);
    private float aSize;
    private int sound;
    private int attacking;
    private double targetX;
    private double targetY;
    private double targetZ;
    private boolean skillCharge;

    public EntityInfCow(EntityType<? extends EntityInfCow> type, World worldIn) {
        super(type, worldIn);
        this.aSize = 1.0F;
        this.canModRender = 1;
        this.type = 11;
        this.fuseTime = 40;
        this.skillCharge = false;
        this.thisMelting = true;
    }

    public EntityInfCow(World worldIn) {
        this(SRPEntities.INF_COW.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 13;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infcowCanSpawnAssimilatedNat;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.5D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
        this.goalSelector.addGoal(2, new EntityAISkill(this, 60, 32, 8, true, 1));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityPInfected.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFCOW_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFCOW_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFCOW_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFCOW_ATTACK_DAMAGE)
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
        float h = this.isMelting() ? this.getTHeigh() : 1.4F;
        return EntitySize.scalable(0.9F, Math.max(0.7F, h));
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

        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFCOW_HEADCHANCE >= this.random.nextDouble()) {
         ParasiteSummon.spawnM(this, new String[]{"srparasites:sim_cowhead;1;1"}, 0, false, this.getCustomName());
        }
    }

    @Override
    public void melt() {
        this.setWait(1000);
        this.entityData.set(HEIGH, 1.4F);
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
                    out.setLegs(SRPAttributes.INFCOW_V, false);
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
      ParasiteSummon.spawnM(this, new String[]{SRPConfigMobs.infcowmob}, 0, false, this.getCustomName());
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.3F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDCOW_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDCOW_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDCOW_DEATH.get();
    }

   public EntityPFeral getFeral(World in) {
      return new EntityFerCow(in);
   }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.COW_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillCharge;
        }
        return super.getFinished(attID);
    }

    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillCharge = in;
            return;
        }
        super.setFinished(attID, in);
    }

    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.charge();
            return;
        }
        super.doSpecialSkill(id);
    }

    private void charge() {
        ++this.attacking;
        this.MiniDamage = 0.0F;
        if (40 > this.attacking) {
            LivingEntity entitylivingbase = this.getTarget();
            if (entitylivingbase == null || !this.onGround || this.isInWater() || entitylivingbase.getY() > this.getY()) {
                this.skillCharge = true;
                this.attacking = 0;
                this.setParasiteStatus(0);
                this.MiniDamage = SRPConfig.infectedMinDamage;
                return;
            }

            if (!entitylivingbase.isAlive()) {
                this.skillCharge = true;
                this.attacking = 0;
                this.setParasiteStatus(0);
                this.MiniDamage = SRPConfig.infectedMinDamage;
                return;
            }

            if (39 >= this.attacking) {
                double dis = (double) this.distanceTo(entitylivingbase);
                this.setParasiteStatus(3);
                this.getNavigation().stop();
                this.targetX = this.getX() + 15.0D * (entitylivingbase.getX() - this.getX()) / dis;
                this.targetY = this.getY() + 15.0D * (entitylivingbase.getY() - this.getY()) / dis;
                this.targetZ = this.getZ() + 15.0D * (entitylivingbase.getZ() - this.getZ()) / dis;
            }
        }
        if (this.attacking == 40) {
            this.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, 2.0D);
        }
        if (this.attacking >= 40) {
            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.0D, 0.0D, 1.0D))) {
                if (mob != this && !(mob instanceof EntityParasiteBase)) {
                    float f = (float) MathHelper.atan2(mob.getZ() - this.getZ(), mob.getX() - this.getX());
                    EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), f, this, 1.0F, false, 0.5F);
                    this.level.addFreshEntity(damage);
                }
            }
        }
        this.skillBreakBlocks();
        if (!this.onGround) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, 1.0D, 0.7D));
        }
        if (this.attacking >= 80 && this.getX() == this.xo && this.getZ() == this.zo) {
            this.attacking = 0;
            this.skillCharge = true;
            this.setParasiteStatus(2);
            this.MiniDamage = SRPConfig.infectedMinDamage;
        }
    }
}
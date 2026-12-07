package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EntityTeleportEvent;

public class EntityInfEnderman extends EntityPInfected {
    private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.15D, AttributeModifier.Operation.ADDITION);
    private static final DataParameter<Boolean> SCREAMING = EntityDataManager.defineId(EntityInfEnderman.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> CRAWLING = EntityDataManager.defineId(EntityInfEnderman.class, DataSerializers.BOOLEAN);
    private int lastCreepySound;
    private int targetChangeTime;
    private double targetX;
    private double targetY;
    private double targetZ;
    private int ally;
    private EntityParasiteBase toTele;
    private int toTeleCool;
    private int spotCool;
    private String tpPlayerName;

    public EntityInfEnderman(EntityType<? extends EntityInfEnderman> type, World worldIn) {
        super(type, worldIn);
        this.canModRender = 0;
        this.type = 14;
        this.goalSelector.removeGoal(this.folow);
        this.killcount = -10.0D;
        this.maxUpStep = 1.0F;
        this.ally = 0;
        this.tpPlayerName = null;
    }

    public EntityInfEnderman(World worldIn) {
        this(SRPEntities.INF_ENDERMAN.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 59;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infendermanCanSpawnAssimilatedNat;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.2D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFENDERMAN_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFENDERMAN_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFENDERMAN_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFENDERMAN_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return this.isCrawling() ? EntitySize.scalable(0.95F, 1.25F) : EntitySize.scalable(0.6F, 2.9F);
    }

    @Override
    public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
        boolean flag = this.getTarget() == null;
        super.setTarget(entitylivingbaseIn);
        ModifiableAttributeInstance iattributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (entitylivingbaseIn == null) {
            this.targetChangeTime = 0;
            this.entityData.set(SCREAMING, false);
            if (iattributeinstance != null) {
                iattributeinstance.removeModifier(ATTACKING_SPEED_BOOST);
            }
        } else {
            this.targetChangeTime = this.tickCount;
            this.entityData.set(SCREAMING, true);
            if (flag) {
                this.spotCool = SRPConfigMobs.infendermansaw;
                if (entitylivingbaseIn instanceof PlayerEntity) {
                    String pname = entitylivingbaseIn.getName().getString();
                    if (this.tpPlayerName == null || !this.tpPlayerName.equals(pname)) {
                        this.tpPlayerName = pname;
                        this.level.playSound((PlayerEntity) null, entitylivingbaseIn.xo, entitylivingbaseIn.yo, entitylivingbaseIn.zo, SRPSounds.INFECTEDENDERMAN_PORTAL.get(), this.getSoundSource(), 0.3F, 1.0F);
                    }
                } else {
                    this.tpPlayerName = null;
                }
            }

            if (iattributeinstance != null && !iattributeinstance.hasModifier(ATTACKING_SPEED_BOOST)) {
                iattributeinstance.addTransientModifier(ATTACKING_SPEED_BOOST);
            }
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SCREAMING, false);
        this.entityData.define(CRAWLING, false);
    }

    public void playEndermanSound() {
        if (this.tickCount >= this.lastCreepySound + 400) {
            this.lastCreepySound = this.tickCount;
            if (!this.isSilent()) {
                this.level.playLocalSound(this.getX(), this.getY() + (double) this.getEyeHeight(), this.getZ(), SoundEvents.ENDERMAN_STARE, this.getSoundSource(), 2.5F, 1.0F, false);
            }
        }
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        if (CRAWLING.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) {
            for (int i = 0; 2 > i; ++i) {
                this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth(), this.getY() + this.random.nextDouble() * (double) this.getBbHeight() - 0.25D, this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth(), (this.random.nextDouble() - 0.5D) * 2.0D, -this.random.nextDouble(), (this.random.nextDouble() - 0.5D) * 2.0D);
            }
        } else if (this.getTarget() != null && this.tickCount % 20 == 0 && this.distanceToSqr(this.getTarget()) > 4.0D && this.random.nextInt(SRPConfigMobs.infendermantelefreq) == 0 && !this.teleportAllies()) {
            this.teleportRandomly();
        }

        if (!this.level.isClientSide) {
            if (this.ally > 0) {
                ++this.ally;
                this.teleportAlly();
            }

            if (this.spotCool >= 0) {
                --this.spotCool;
            }

            if (this.toTeleCool >= 0) {
                --this.toTeleCool;
            }

            if (this.srpTicks == 10 && this.hasEffect(SRPPotions.RAGE_E.get())) {
                this.spotCool = 0;
                this.toTeleCool = 0;
            }
        }

        this.jumping = false;
    }

    protected boolean teleportAllies() {
        if (0 >= this.ally && SRPConfigMobs.infendermanteleally && 0 >= this.toTeleCool && 0 >= this.spotCool) {
            LivingEntity target = this.getTarget();
            if (target == null) {
                return false;
            } else {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(64.0D);
                List<EntityPInfected> moblist = this.level.getEntitiesOfClass(EntityPInfected.class, axisalignedbb);

                for (EntityPInfected mob : moblist) {
                    if (mob != this && mob.getTarget() == null && 15 >= mob.getParasiteType() && (!(mob instanceof EntityCanMelt) || !((EntityCanMelt) mob).isMelting()) && 2.0F <= mob.getHealth() - SRPConfigMobs.infendermanTeleDamage && this.teleportToEntity(mob, 1.0D)) {
                        this.setCoordTarget(target.getX(), target.getY(), target.getZ());
                        this.toTele = mob;
                        this.setWorkTask(false);
                        this.ally = 1;
                        return true;
                    }
                }
                for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
                    if (mob instanceof EntityMudo && mob.getTarget() == null && 2.0F <= mob.getHealth() - SRPConfigMobs.infendermanTeleDamage && this.teleportToEntity(mob, 1.0D)) {
                        this.setCoordTarget(target.getX(), target.getY(), target.getZ());
                        this.toTele = mob;
                        this.setWorkTask(false);
                        this.ally = 1;
                        return true;
                    }
                }
                return false;
            }
        } else {
            return false;
        }
    }
    private void teleportAlly() {
        if (this.ally >= 8) {
            if (this.toTele != null) {
                if (!this.toTele.isAlive()) {
                    this.toTele = null;
                    this.ally = 0;
                    this.setWorkTask(true);
                    boolean flag2 = false;
                    for (int lag2 = 10; !flag2 && lag2 > 0; --lag2) {
                        flag2 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0D);
                    }
                    return;
                }
                boolean flag1 = false;
                for (int lag1 = 10; !flag1 && lag1 > 0; --lag1) {
                    flag1 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0D);
                    if (flag1) {
                        break;
                    }
                }
                if (flag1) {
                    this.toTele.copyPosition(this);
                    if (this.toTele.getParasiteIDRegister() != 59 && this.toTele.getParasiteIDRegister() != 69) {
                        this.toTele.hurt(DamageSource.FALL, SRPConfigMobs.infendermanTeleDamage);
                    }
                    if (this.isOnFire() && this.random.nextInt(4) != 0) {
                        this.toTele.setSecondsOnFire(8);
                    }
                    this.level.playSound((PlayerEntity) null, this.toTele.xo, this.toTele.yo, this.toTele.zo, SRPSounds.INFECTEDENDERMAN_PORTAL.get(), this.getSoundSource(), 1.0F, 1.0F);
                    LivingEntity target = this.getTarget();
                    if (target != null && target.isAlive()) {
                        this.toTele.setTarget(target);
                    }
                }
            } else {
                boolean flag2 = false;
                for (int lag2 = 10; !flag2 && lag2 > 0; --lag2) {
                    flag2 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0D);
                }
            }
            this.setWorkTask(true);
            this.ally = 0;
            this.toTele = null;
            this.toTeleCool = SRPConfigMobs.infendermanallyCool;
        }
    }
    protected boolean teleportRandomly() {
        if (this.spotCool > 0) {
            return false;
        } else {
            double d0 = this.getX() + (this.random.nextDouble() - 0.5D) * 64.0D;
            double d1 = this.getY() + (double) (this.random.nextInt(64) - 32);
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5D) * 64.0D;
            return this.getTarget() != null && 100.0D > this.getTarget().distanceToSqr(d0, d1, d2) ? false : this.teleportTo(d0, d1, d2);
        }
    }
    protected boolean teleportToEntity(Entity in, double dis) {
        double d1 = in.getX() + (this.random.nextDouble() - 0.5D) * dis;
        double d2 = in.getY() + (double) (this.random.nextInt(16) - 8) * dis;
        double d3 = in.getZ() + (this.random.nextDouble() - 0.5D) * dis;
        return this.teleportTo(d1, d2, d3);
    }
    protected boolean teleportToPos(double x, double y, double z, double dis) {
        double d1 = x + (this.random.nextDouble() - 0.5D) * dis;
        double d2 = y + (double) (this.random.nextInt(16) - 8) * dis;
        double d3 = z + (this.random.nextDouble() - 0.5D) * dis;
        return this.getTarget() != null && 100.0D > this.getTarget().distanceToSqr(d1, d2, d3) ? false : this.teleportTo(d1, d2, d3);
    }
    protected boolean teleportEntityTo(EntityParasiteBase in, double x, double y, double z, double dis) {
        double d1 = x + (this.random.nextDouble() - 0.5D) * dis;
        double d2 = y + (double) (this.random.nextInt(16) - 8) * dis;
        double d3 = z + (this.random.nextDouble() - 0.5D) * dis;
        return this.teleportTo(in, d1, d2, d3);
    }
    private boolean teleportTo(double x, double y, double z) {
        EntityTeleportEvent.EnderEntity event = new EntityTeleportEvent.EnderEntity(this, x, y, z);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            return false;
        } else {
            boolean flag = this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false);
            if (flag) {
                this.level.playSound((PlayerEntity) null, this.xo, this.yo, this.zo, SRPSounds.INFECTEDENDERMAN_PORTAL.get(), this.getSoundSource(), 1.0F, 1.0F);
                this.playSound(SRPSounds.INFECTEDENDERMAN_PORTAL.get(), 1.0F, 1.0F);
            }
            return flag;
        }
    }
    @Override
    public boolean randomTeleport(double x, double y, double z, boolean showParticles) {
        double d0 = this.getX();
        double d1 = this.getY();
        double d2 = this.getZ();
        double targetY = y;
        boolean flag = false;
        BlockPos blockpos = new BlockPos(x, y, z);
        World world = this.level;
        Random random = this.getRandom();
        if (world.hasChunkAt(blockpos)) {
            boolean flag1 = false;
            while (!flag1 && blockpos.getY() > 0) {
                BlockPos blockpos1 = blockpos.below();
                BlockState iblockstate = world.getBlockState(blockpos1);
                if (!iblockstate.getMaterial().blocksMotion() && !(iblockstate.getBlock() instanceof FlowingFluidBlock)) {
                    --targetY;
                    blockpos = blockpos1;
                } else {
                    flag1 = true;
                }
            }
            if (flag1) {
                this.teleportTo(x, targetY, z);
                if (world.noCollision(this, this.getBoundingBox()) && !world.contains
                AnyLiquid(this.getBoundingBox())) {
                    flag = true;
                }
            }
        }
        if (!flag) {
            this.teleportTo(d0, d1, d2);
            return false;
        } else {
            for (int j = 0; 128 > j; ++j) {
                double d6 = (double) j / 127.0D;
                float f = (random.nextFloat() - 0.5F) * 0.2F;
                float f1 = (random.nextFloat() - 0.5F) * 0.2F;
                float f2 = (random.nextFloat() - 0.5F) * 0.2F;
                double d3 = d0 + (this.getX() - d0) * d6 + (random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D;
                double d4 = d1 + (this.getY() - d1) * d6 + random.nextDouble() * (double) this.getBbHeight();
                double d5 = d2 + (this.getZ() - d2) * d6 + (random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D;
                world.addParticle(ParticleTypes.PORTAL, d3, d4, d5, (double) f, (double) f1, (double) f2);
            }
            this.getNavigation().stop();
            return true;
        }
    }
    private boolean teleportTo(EntityParasiteBase in, double x, double y, double z) {
        EntityTeleportEvent.EnderEntity event = new EntityTeleportEvent.EnderEntity(this, x, y, z);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            return false;
        } else {
            boolean flag = in.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false);
            if (flag) {
                in.level.playSound((PlayerEntity) null, in.xo, in.yo, in.zo, SoundEvents.ENDERMAN_TELEPORT, in.getSoundSource(), 1.0F, 1.0F);
                in.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            }
            return flag;
        }
    }
    private void setCoordTarget(double x, double y, double z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
    }
    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFENDERMAN_HEADCHANCE >= this.random.nextDouble()) {
            ParasiteEventEntity.spawnM(this, new String[]{"srparasites:sim_endermanhead;1;1"}, 0, false, this.getName().getString());
        }
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        this.spotCool = 0;
        if (this.isInvulnerableTo(source)) {
            return false;
        } else if (source instanceof IndirectEntityDamageSource) {
            for (int i = 0; 64 > i; ++i) {
                if (this.teleportRandomly()) {
                    return true;
                }
            }
            return false;
        } else {
            boolean flag = super.hurt(source, amount);
            if (source.isBypassArmor() && this.random.nextInt(SRPConfigMobs.infendermantelefreq) == 0 && !this.teleportAllies()) {
                this.teleportRandomly();
            }
            return flag;
        }
    }
    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag) {
            if ((double) SRPConfig.infectedBleedingChance > this.random.nextDouble() && entityIn instanceof LivingEntity) {
                SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity) entityIn, 100, 0);
            }
            if (this.random.nextInt(SRPConfigMobs.infendermantelefreq) == 0 && !this.teleportAllies()) {
                this.teleportRandomly();
            }
        }
        return flag;
    }
    @Override
    public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.tpPlayerName = null;
    }
    public boolean isScreaming() {
        return this.entityData.get(SCREAMING);
    }
    public boolean isCrawling() {
        return this.entityData.get(CRAWLING);
    }
    public void setCrawling(boolean in) {
        this.entityData.set(CRAWLING, in);
        this.refreshDimensions();
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return sizeIn.height * 0.88F;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDENDERMAN_GROWL.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDENDERMAN_HURT.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDENDERMAN_DEATH.get();
    }
    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }
    @Override
    public EntityPFeral getFeral() {
        return new EntityFerEnderman(this.level);
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("thiscancrawl", this.isCrawling());
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("thiscancrawl", 99)) {
            this.setCrawling(compound.getBoolean("thiscancrawl"));
        }
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
            this.setCrawling(true);
        }
        return floo;
    }
}
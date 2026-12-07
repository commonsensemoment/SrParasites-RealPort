package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.block.BlockInfestRemain;
import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityWave;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityHost extends EntityPMalleable implements IRangedAttackMob, EntityCutomAttack {
    private boolean open;
    private float buried;
    private int blockI;
    private int buriedC;
    private static final DataParameter<Boolean> UP = EntityDataManager.defineId(EntityHost.class, DataSerializers.BOOLEAN);
    private float attackTimer;
    private boolean up;
    private int border;
    private boolean skillshockwave;
    private float currentHeight = 0.25F;

    public EntityHost(EntityType<? extends EntityHost> type, World worldIn) {
        super(type, worldIn);
        this.borderOrb = -1;
        this.goalSelector.removeGoal(this.folow);
        this.setPathfindingMalus(PathNodeType.WATER, -1.0F);
        this.canModRender = 0;
        this.type = 11;
        this.buried = 4.8F;
        this.maxUpStep = 1.0F;
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.primitiveWalls, false, (Predicate<LivingEntity>) null, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.primitiveWalls, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
        }

        this.xpReward = SRPAttributes.XP_PRIMITIVE;
        this.damageCap = SRPConfig.primitiveCap;
        this.canD = SRPConfig.primitivedespawn;
        this.foodSteal = SRPConfig.primitiveFoodSteal;
        this.pointCap = SRPConfig.primitivePointCap;
        this.pointReduction = SRPConfig.primitivePointRed;
        this.chanceLearn = SRPConfig.primitiveChanceLe;
        this.chanceLearnFire = SRPConfig.primitiveChanceLeFire;
        this.DamageTypeCap = SRPConfig.primitivePointDamCap;
        this.MiniDamage = SRPConfig.primitiveMinDamage;
        this.regen = SRPConfig.primitiveRegen * SRPConfig.globalHealthMultiplier;
        this.oneMindDeathValue = SRPConfig.primitiveOneMindDeathV;
        this.regenEff = 1;
        this.adaptationCap = 0.95F;
    }

    public EntityHost(World worldIn) {
        this(SRPEntities.HOST.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 48;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3D, false, 0.0D, 3.0D, true));
        this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 8.0F));
        this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, 1.3D, 50, 8.0F));
        this.goalSelector.addGoal(2, new EntityAISkill(this, 40, (int) SRPConfig.primitiveFollow, 2, false, 1, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(UP, false);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(0.9F, this.currentHeight);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.HOST_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.HOST_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.12D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HOST_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    public void aiStep() {
        if (this.isNoAi()) {
            this.setParasiteStatus(3);
            this.setBurrowed(true);
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.setBaseValue(0.0D);
            }
            this.buriedC = 80;
            if (this.buriedC > 0) {
                --this.buriedC;
            }
            ++this.blockI;
            if (this.up) {
                this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
                if (this.attackTimer > 1.0F) {
                    this.up = false;
                }
            } else {
                this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
            }
            this.checkBurrowed();
        } else {
            super.aiStep();
            if (this.buriedC > 0) {
                --this.buriedC;
            }
            ++this.blockI;
            if (this.up) {
                this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
                if (this.attackTimer > 1.0F) {
                    this.up = false;
                }
            } else {
                this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
            }

            this.spawnRupters();
            this.checkBurrowed();
            this.checkSpeed();
            this.teleportByGround();
            if (!this.getBurrowed() && (this.getX() != this.xo || this.getZ() != this.zo)) {
                this.spawnGroundParticles();
            }

            if (!this.level.isClientSide && this.srpTicks == 10 && this.killcount > (double) SRPConfigMobs.hostHerd && ParasiteEventEntity.canSpawnNext) {
                ParasiteEventEntity.spawnNext(this, new EntityHostII(this.level), true, true);
            }
        }
    }

    private void spawnRupters() {
        if (SRPConfigMobs.mudoEnabled && !this.level.isClientSide && !this.getBurrowed()) {
            if (this.getTarget() != null && this.random.nextInt(150) == 0) {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(16.0D);
                List<EntityMudo> moblist = this.level.getEntitiesOfClass(EntityMudo.class, axisalignedbb);
                if (4 >= moblist.size()) {
                    EntityMudo out = new EntityMudo(this.level);
                    out.copyPosition(this);
                    this.level.addFreshEntity(out);
                    out.setTarget(this.getTarget());
                }
            } else if (this.random.nextInt(400) == 0) {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(16.0D);
                List moblist = this.level.getEntitiesOfClass(EntityMudo.class, axisalignedbb);
                if (3 >= moblist.size()) {
                    EntityMudo out = new EntityMudo(this.level);
                    out.copyPosition(this);
                    this.level.addFreshEntity(out);
                }
            }
        }
    }
    private void checkBurrowed() {
        if (this.getBurrowed()) {
            if (3.5F > this.currentHeight) {
                this.currentHeight += 0.05F;
                this.refreshDimensions();
            }
            if (this.buried >= 0.0F) {
                this.buried -= 0.08F;
                this.spawnGroundParticles();
                this.open = false;
                this.level.broadcastEntityEvent(this, (byte) 12);
            } else {
                this.open = true;
                this.level.broadcastEntityEvent(this, (byte) 11);
            }
        } else {
            if (this.currentHeight > 0.25F) {
                this.currentHeight -= 0.05F;
                this.refreshDimensions();
            }
            if (4.8F > this.buried) {
                this.buried += 0.08F;
                this.spawnGroundParticles();
                this.open = false;
                this.level.broadcastEntityEvent(this, (byte) 12);
            }
        }
    }
    private void checkSpeed() {
        if (!this.level.isClientSide) {
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (this.getTarget() != null) {
                if (9.0D >= this.distanceToSqr(this.getTarget())) {
                    this.setParasiteStatus(3);
                    this.setBurrowed(true);
                    if (speed != null) speed.setBaseValue(0.0D);
                    this.buriedC = 80;
                } else if (0 >= this.buriedC) {
                    this.setParasiteStatus(0);
                    this.setBurrowed(false);
                    if (speed != null) speed.setBaseValue(0.12D);
                }
            } else if (this.getBurrowed() && 0 >= this.buriedC) {
                this.setParasiteStatus(0);
                this.setBurrowed(false);
                if (speed != null) speed.setBaseValue(0.12D);
            }
            if (this.blockI > 20) {
                this.blockI = 0;
                BlockState block = this.level.getBlockState(this.blockPosition().below());
                if (!(block.getBlock() instanceof IMetaName) && block.isSolidRender(this.level, this.blockPosition().below()) && this.level.getBlockState(this.blockPosition()).getBlock() == Blocks.AIR) {
                    this.level.setBlockAndUpdate(this.blockPosition(), SRPBlocks.InfestRemain.get().defaultBlockState().setValue(BlockInfestRemain.VARIANT, BlockInfestRemain.EnumType.MEDIUM));
                }
            }
        }
    }
    private void spawnGroundParticles() {
        BlockState state = this.level.getBlockState(this.blockPosition().below());
        if (state.getBlock() != Blocks.AIR) {
            for (int i = 0; 15 > i; ++i) {
                this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, state), this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 3.0F) - (double) this.getBbWidth(), this.getY(), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 3.0F) - (double) this.getBbWidth(), this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
            }
        }
    }
    private void teleportByGround() {
        if (this.srpTicks == 10 && !this.getBurrowed() && this.random.nextInt(3) == 0 && 0.25F >= this.currentHeight) {
            LivingEntity target = this.getTarget();
            if (target != null && target.distanceToSqr(this) > 49.0D && ParasiteEventEntity.teleportDigging(this, 10.0F, target.blockPosition(), 4, 1)) {
                this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 30, 30, false, false));
            }
        }
    }
    @Override
    public void push(double x, double y, double z) {
        if (this.getBurrowed()) {
            super.push(x, y, z);
        }
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) {
            return false;
        } else if (source == DamageSource.IN_WALL) {
            return false;
        } else if (source == DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, amount);
        } else if (!this.getBurrowed() && 1.0F > this.currentHeight) {
            if (source == DamageSource.DROWN) {
                return false;
            } else {
                return source.getEntity() == null ? super.hurt(source, amount) : false;
            }
        } else {
            return super.hurt(source, amount);
        }
    }
    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (!this.hasEffect(Effects.MOVEMENT_SLOWDOWN) || this.getBurrowed()) {
            if (!(target.distanceToSqr(this) > 169.0D)) {
                this.buriedC = 80;
                if (this.getBurrowed() && this.currentHeight > 1.0F) {
                    double d0 = target.getY() + (double) target.getEyeHeight() - 1.1D;
                    double d1 = target.getX() + target.getDeltaMovement().x - this.getX();
                    double d2 = d0 - this.getY();
                    double d3 = target.getZ() + target.getDeltaMovement().z - this.getZ();
                    float f = MathHelper.sqrt(d1 * d1 + d3 * d3);
                    EntityBomb bomb = new EntityBomb(this.level, this, false);
                    bomb.setFuse(80);
                    bomb.setStren(0.0F);
                    bomb.setSkin(1);
                    bomb.setDamage((float) SRPAttributes.HOST_BOMBDAMAGE, 4);
                    bomb.xRot -= -20.0F;
                    bomb.shootTwo(d1, d2 + (double) (f * 0.2F), d3, 0.75F, 8.0F);
                    this.level.addFreshEntity(bomb);
                    bomb.updateSTR();
                } else {
                    this.setParasiteStatus(3);
                    this.setBurrowed(true);
                    ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
                    if (speed != null) speed.setBaseValue(0.0D);
                    this.getNavigation().stop();
                }
            }
        }
    }
    @Override
    public boolean doHurtTarget(Entity entityIn) {
        if (this.getBurrowed() && !(1.0F > this.currentHeight)) {
            boolean flag = super.doHurtTarget(entityIn);
            if (flag) {
                this.buriedC += 160;
                if (entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothPrimitive > this.random.nextDouble()) {
                    LivingEntity target = (LivingEntity) entityIn;
                    if (!target.hasEffect(SRPPotions.COTH_E.get())) {
                        if (target.hasEffect(SRPPotions.EPEL_E.get())) {
                            if (this.random.nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                                target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                            }
                        } else {
                            target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                        }
                    }
                }
            }
            return flag;
        } else if (entityIn == null) {
            return false;
        } else if (this.distanceToSqr(entityIn) > 4.0D) {
            return false;
        } else {
            this.setParasiteStatus(3);
            this.setBurrowed(true);
            ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.setBaseValue(0.0D);
            this.buriedC = 160;
            return false;
        }
    }
    @Override
    public boolean attackEntityAsMobAOE(Entity entityIn) {
        this.up = true;
        this.attackTimer = 0.0F;
        this.level.broadcastEntityEvent(this, (byte) 13);
        boolean flag = false;
        this.playSound(SRPSounds.SWIPE.get(), 1.0F, 1.0F);
        this.playSound(SRPSounds.SWIPE.get(), 1.0F, 2.0F);
        this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(3.0D);
        for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob != this && !(mob instanceof EntityParasiteBase) && this.canSee(mob) && this.doHurtTarget(mob)) {
                flag = true;
            }
        }
        return flag;
    }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > (double) SRPConfigMobs.hostHerd && this.isAlive() && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityHostII(this.level), true, true);
        }
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return !this.getBurrowed() ? SRPSounds.HOST_UN.get() : SRPSounds.HOST_GROWL.get();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.HOST_HURT.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.HOST_DEATH.get();
    }
    public boolean getBurrowed() {
        return this.entityData.get(UP);
    }
    public void setBurrowed(boolean in) {
        this.entityData.set(UP, in);
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return sizeIn.height;
    }
    @OnlyIn(Dist.CLIENT)
    public float getBurrowTimer() {
        return this.buried;
    }
    @OnlyIn(Dist.CLIENT)
    public boolean getOpen() {
        return this.open;
    }
    @OnlyIn(Dist.CLIENT)
    public float getAttackTimer() {
        return this.attackTimer;
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 11) {
            this.open = true;
        } else if (id == 12) {
            this.open = false;
        } else if (id == 13) {
            this.up = true;
            this.attackTimer = 0.0F;
        } else if (id == 100) {
            for (int i = 0; 1 >= i; ++i) {
                this.spawnParticles(ParticleTypes.FLAME);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }
    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillshockwave;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillshockwave = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.shockwave();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void shockwave() {
        this.getNavigation().stop();
        if (this.border == 0) {
            float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
            this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
            ++this.border;
        } else {
            if (2 >= this.border) {
                this.level.broadcastEntityEvent(this, (byte) 100);
            }
            if (this.tickCount % 20 == 0) {
                ++this.border;
                if (this.getTarget() == null) {
                    this.skillshockwave = true;
                    this.border = 0;
                } else {
                    if (this.border == 2) {
                        this.spawnShock();
                        this.up = true;
                        this.attackTimer = 0.0F;
                        this.level.broadcastEntityEvent(this, (byte) 12);
                        this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
                    }
                    if (this.border > 3) {
                        this.skillshockwave = true;
                        this.border = 0;
                    }
                }
            }
        }
    }
    private void spawnShock() {
        EntityWave wa = new EntityWave(this.level);
        float f19 = MathHelper.sin(this.yRot * ((float) Math.PI / 180.0F) - this.yBodyRot * 0.01F);
        float f14 = 0.17453292F;
        float f16 = MathHelper.cos(f14);
        float f4 = MathHelper.cos(this.yRot * ((float) Math.PI / 180.0F) - this.yBodyRot * 0.01F);
        wa.setPos(this.getX() + -1.0D * (double) (f19 * 3.0F * f16), this.getY(), this.getZ() - -1.0D * (double) (f4 * 3.0F * f16));
        ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        double dmg = dmgAttr != null ? dmgAttr.getValue() * 0.3D : 1.0D;
        wa.setDamages(dmg, this.MiniDamage, 1, 60);
        this.level.addFreshEntity(wa);
        wa.setTarget(this.getTarget());
    }
}
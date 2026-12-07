package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.CooldownTracker;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityScaryOrb extends Entity {
    public float prevRenderYawOffset;
    public float renderYawOffset;
    public float prevRotationYawHead;
    public float rotationYawHead;
    public float prevLimbSwingAmount;
    public float limbSwingAmount;
    public float limbSwing;
    public int hurtTime;
    public int deathTime;
    protected int lastActiveTime;
    protected int timeSinceIgnited;
    protected int timerDDD;
    EntityPMalleable father;
    private boolean followF;
    private double poosX;
    private double poosY;
    private double poosZ;
    private float orbWidth = 0.5F;
    private float orbHeight = 0.5F;
    private static final DataParameter<Integer> SELFE = EntityDataManager.defineId(EntityScaryOrb.class, DataSerializers.INT);
    private static final DataParameter<Integer> FUSE = EntityDataManager.defineId(EntityScaryOrb.class, DataSerializers.INT);
    private static final DataParameter<Integer> WAITSTART = EntityDataManager.defineId(EntityScaryOrb.class, DataSerializers.INT);

    public EntityScaryOrb(EntityType<? extends EntityScaryOrb> type, World worldIn) {
        super(type, worldIn);
        this.noCulling = true;
        this.lastActiveTime = 0;
        this.timeSinceIgnited = 0;
        this.followF = true;
        this.setFuseState(7);
        this.setStartState(40);
    }

    public EntityScaryOrb(World worldIn) {
        this(SRPEntities.ORB.get(), worldIn);
    }

    public EntityScaryOrb(World worldIn, EntityPMalleable in, int fuse, int waitStart) {
        this(worldIn);
        this.father = in;
        this.prevRenderYawOffset = in.yBodyRotO;
        this.renderYawOffset = in.yBodyRot;
        this.prevRotationYawHead = in.yHeadRotO;
        this.rotationYawHead = in.yHeadRot;
        this.prevLimbSwingAmount = in.animationSpeedOld;
        this.limbSwingAmount = in.animationSpeed;
        this.limbSwing = in.animationPosition;
        this.setFuseState(fuse);
        this.setStartState(waitStart);
    }

    public EntityScaryOrb(World worldIn, EntityPMalleable in, int fuse, int waitStart, boolean stayPY) {
        this(worldIn, in, fuse, waitStart);
        this.followF = stayPY;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(SELFE, -1);
        this.entityData.define(FUSE, -1);
        this.entityData.define(WAITSTART, -1);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(this.orbWidth, this.orbHeight);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > this.getStartState()) {
            this.setSelfeState(1);
            this.dyingBurst(true, 1);
            if (this.level.isClientSide) {
                if (this.father != null) {
                    this.prevRenderYawOffset = this.father.yBodyRotO;
                    this.renderYawOffset = this.father.yBodyRot;
                    this.prevRotationYawHead = this.father.yHeadRotO;
                    this.rotationYawHead = this.father.yHeadRot;
                }
                this.spawnOrbEffects(4);
                return;
            }

            if (this.father != null) {
                if (this.father.isAlive() && this.followF) {
                    this.setPos(this.father.getX(), this.father.getY() - this.random.nextDouble() * 0.1D, this.father.getZ());
                } else {
                    this.setPos(this.poosX, this.poosY - this.random.nextDouble() * 0.1D, this.poosZ);
                    if (this.followF) {
                        this.remove();
                    }
                }
            } else {
                this.setPos(this.poosX, this.poosY - this.random.nextDouble() * 0.1D, this.poosZ);
            }
        } else {
            if (this.level.isClientSide) {
                this.spawnOrbEffects(4);
                return;
            }

            if (this.father != null) {
                if (this.father.isAlive() && this.followF) {
                    this.poosX = this.father.getX();
                    this.poosY = this.father.getY();
                    this.poosZ = this.father.getZ();
                    this.setPos(this.father.getX(), this.father.getY() - this.random.nextDouble() * 0.1D, this.father.getZ());
                } else {
                    if (this.followF) {
                        this.remove();
                    }
                    this.poosX = this.getX();
                    this.poosY = this.getY();
                    this.poosZ = this.getZ();
                }
            } else {
                this.poosX = this.getX();
                this.poosY = this.getY();
                this.poosZ = this.getZ();
            }
        }
    }

    public int getStartState() {
        return this.entityData.get(WAITSTART);
    }

    public void setStartState(int state) {
        this.entityData.set(WAITSTART, state);
    }

    public int getFuseState() {
        return this.entityData.get(FUSE);
    }

    public void setFuseState(int state) {
        this.entityData.set(FUSE, state);
    }

    public int getSelfeState() {
        return this.entityData.get(SELFE);
    }

    public void setSelfeState(int state) {
        this.entityData.set(SELFE, state);
    }

    protected void dyingBurst(boolean fromDeath, int value) {
        int i = this.getSelfeState();
        this.timeSinceIgnited += i * value;
        if (0 > this.timeSinceIgnited) {
            this.timeSinceIgnited = 0;
        }

        if (this.timeSinceIgnited >= this.getFuseState()) {
            this.timeSinceIgnited = this.getFuseState();
            this.selfExplode();
        } else {
            this.orbWidth += 0.8F;
            this.orbHeight += 0.32F;
            this.refreshDimensions();
        }
    }

    protected void selfExplode() {
        this.setSelfeState(2);
        if (this.getSelfeState() == 2) {
            ++this.timerDDD;
            if (this.timerDDD > 15) {
                if (!this.level.isClientSide) {
                    if (this.father == null) {
                        float f = this.getBbWidth() / 2.0F;
                        float f1 = this.getBbHeight();
                        AxisAlignedBB axisalignedbb = new AxisAlignedBB(this.getX() - (double) f, this.getY(), this.getZ() - (double) f, this.getX() + (double) f, this.getY() + (double) f1, this.getZ() + (double) f);

                        for (PlayerEntity player : this.level.getEntitiesOfClass(PlayerEntity.class, axisalignedbb)) {
                            if (!player.isCreative()) {
                                int ccc = 100;
                                CooldownTracker track = player.getCooldowns();

                                for (int i = 0; player.inventory.items.size() > i; ++i) {
                                    ItemStack stack = player.inventory.items.get(i);
                                    if (!stack.isEmpty() && track.getCooldownPercent(stack.getItem(), 1.0F) == 0.0F) {
                                        track.addCooldown(stack.getItem(), ccc);
                                    }
                                }

                                ItemStack offhand = player.getItemBySlot(EquipmentSlotType.OFFHAND);
                                if (!offhand.isEmpty() && track.getCooldownPercent(offhand.getItem(), 1.0F) == 0.0F) {
                                    track.addCooldown(offhand.getItem(), ccc);
                                }
                            }
                        }

                        this.remove();
                        return;
                    }

                    float f = this.getBbWidth() / 2.0F;
                    float f1 = this.getBbHeight();
                    AxisAlignedBB axisalignedbb = new AxisAlignedBB(this.getX() - (double) f, this.getY(), this.getZ() - (double) f, this.getX() + (double) f, this.getY() + (double) f1, this.getZ() + (double) f);
                    List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);

                    for (LivingEntity mob : moblist) {
                        this.father.scaryOrbEffect(mob, moblist.size());
                    }
                } else {
                    int par = this.getFuseState();
                    par += par / 2;

                    for (int i = 0; par >= i; ++i) {
                        this.spawnParticles(ParticleTypes.EXPLOSION);
                    }

                    for (int i = 0; par >= i; ++i) {
                        ParticleSpawner.spawnParticle(SRPEnumParticle.EEN, this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D, this.getY() + this.random.nextDouble() * 2.0D * (double) this.getBbHeight(), this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D, this.random.nextGaussian(), 0.0D, this.random.nextGaussian(), 0, 0, 0);
                    }
                }
                this.playSound(SRPSounds.ORB_E.get(), 1.0F, 1.0F);
                this.remove();
            }
        }
    }
    @Override
    public void push(Entity entityIn) {
    }
    @Override
    public AxisAlignedBB getBoundingBoxForCulling() {
        return new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
    }
    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
    }
    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnParticles(IParticleData particleType) {
        double d0 = this.random.nextGaussian() * 0.02D;
        double d1 = this.random.nextGaussian() * 0.02D;
        double d2 = this.random.nextGaussian() * 0.02D;
        this.level.addParticle(particleType, this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2);
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b) {
        double d0 = this.random.nextGaussian() * 0.02D;
        double d1 = this.random.nextGaussian() * 0.02D;
        double d2 = this.random.nextGaussian() * 0.02D;
        ParticleSpawner.spawnParticle(particleType, this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2, r, g, b);
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnOrbEffects(int cap1) {
        for (int i = -cap1; cap1 >= i; ++i) {
            for (int j = -cap1; cap1 >= j; ++j) {
                if (i > -2 && 2 > i && j == -1) {
                    j = 2;
                }
                if (this.random.nextInt(16) == 0) {
                    for (int k = 0; 5 >= k; ++k) {
                        ParticleSpawner.spawnParticle(SRPEnumParticle.EEN, this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D, this.getY() + this.random.nextDouble() * 2.0D * (double) this.getBbHeight(), this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D, (double) ((float) i + this.random.nextFloat()) - 0.5D, (double) ((float) k - this.random.nextFloat() - 1.0F), (double) ((float) j + this.random.nextFloat()) - 0.5D, 0, 0, 0);
                    }
                }
            }
        }
    }
    @OnlyIn(Dist.CLIENT)
    public float getSelfeFlashIntensity(float p_70831_1_) {
        return ((float) this.lastActiveTime + (float) (this.timeSinceIgnited - this.lastActiveTime) * p_70831_1_ * 5.0F) / (float) (this.getFuseState() - 2);
    }
    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
    @Override
    public boolean fireImmune() {
        return true;
    }
}
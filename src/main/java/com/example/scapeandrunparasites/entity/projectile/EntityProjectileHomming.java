package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityProjectileHomming extends MobEntity {
    private float damage;
    private LivingEntity owner;
    private Entity target;
    @Nullable
    private UUID ownerUniqueId;
    private BlockPos ownerBlockPos;
    @Nullable
    private UUID targetUniqueId;
    private BlockPos targetBlockPos;

    public EntityProjectileHomming(EntityType<? extends EntityProjectileHomming> type, World worldIn) {
        super(type, worldIn);
        this.noPhysics = true;
        this.moveControl = new AIMoveControl(this);
        this.setNoGravity(true);
    }

    public EntityProjectileHomming(World worldIn) {
        this(SRPEntities.HOMMING.get(), worldIn);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D);
    }

    @Override
    public SoundCategory getSoundSource() {
        return SoundCategory.HOSTILE;
    }

    @OnlyIn(Dist.CLIENT)
    public EntityProjectileHomming(World worldIn, double x, double y, double z, double motionXIn, double motionYIn, double motionZIn) {
        this(worldIn);
        this.moveTo(x, y, z, this.yRot, this.xRot);
        this.setDeltaMovement(motionXIn, motionYIn, motionZIn);
    }

    public EntityProjectileHomming(World worldIn, LivingEntity ownerIn, Entity targetIn, float damage) {
        this(worldIn);
        this.owner = ownerIn;
        BlockPos blockpos = ownerIn.blockPosition();
        double d0 = (double) blockpos.getX() + 0.5D;
        double d1 = (double) blockpos.getY() + 0.5D;
        double d2 = (double) blockpos.getZ() + 0.5D;
        this.moveTo(d0, d1, d2, this.yRot, this.xRot);
        this.target = targetIn;
        this.damage = damage;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        if (this.owner != null) {
            BlockPos blockpos = this.owner.blockPosition();
            CompoundNBT nbttagcompound = NBTUtil.createUUID(this.owner.getUUID()).copy() instanceof CompoundNBT ? (CompoundNBT) NBTUtil.createUUID(this.owner.getUUID()).copy() : new CompoundNBT();
            nbttagcompound.putUUID("UUID", this.owner.getUUID());
            nbttagcompound.putInt("X", blockpos.getX());
            nbttagcompound.putInt("Y", blockpos.getY());
            nbttagcompound.putInt("Z", blockpos.getZ());
            compound.put("Owner", nbttagcompound);
        }

        if (this.target != null) {
            BlockPos blockpos1 = this.target.blockPosition();
            CompoundNBT nbttagcompound1 = new CompoundNBT();
            nbttagcompound1.putUUID("UUID", this.target.getUUID());
            nbttagcompound1.putInt("X", blockpos1.getX());
            nbttagcompound1.putInt("Y", blockpos1.getY());
            nbttagcompound1.putInt("Z", blockpos1.getZ());
            compound.put("Target", nbttagcompound1);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Owner", 10)) {
            CompoundNBT nbttagcompound = compound.getCompound("Owner");
            if (nbttagcompound.hasUUID("UUID")) {
                this.ownerUniqueId = nbttagcompound.getUUID("UUID");
            }
            this.ownerBlockPos = new BlockPos(nbttagcompound.getInt("X"), nbttagcompound.getInt("Y"), nbttagcompound.getInt("Z"));
        }

        if (compound.contains("Target", 10)) {
            CompoundNBT nbttagcompound1 = compound.getCompound("Target");
            if (nbttagcompound1.hasUUID("UUID")) {
                this.targetUniqueId = nbttagcompound1.getUUID("UUID");
            }
            this.targetBlockPos = new BlockPos(nbttagcompound1.getInt("X"), nbttagcompound1.getInt("Y"), nbttagcompound1.getInt("Z"));
        }
    }

    @Override
    public void tick() {
        if (!this.level.isClientSide && this.level.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        } else {
            super.tick();
            if (!this.level.isClientSide) {
                if (this.target == null && this.targetUniqueId != null) {
                    this.remove();
                }

                if (this.owner == null && this.ownerUniqueId != null) {
                    this.remove();
                }

                if (this.target != null && this.target.isAlive()) {
                    this.moveControl.setWantedPosition(this.target.getX(), this.target.getY() - (double) this.target.getBbHeight() * 1.5D, this.target.getZ(), 1.5D);
                }

                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(2.0D);
                List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
                boolean flag = false;

                for (LivingEntity mob : moblist) {
                    if (mob != null && !(mob instanceof EntityParasiteBase) && !(mob instanceof EntityProjectileHomming)) {
                        DamageSource damagesource = this.owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, this.owner);
                        if (!flag) {
                            flag = mob.hurt(damagesource, this.damage);
                        }
                    }
                }

                if (flag) {
                    this.remove();
                }

                if (this.tickCount > 200) {
                    this.remove();
                }
            }
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return 16384.0D > distance;
    }

    protected void bulletHit(RayTraceResult result) {
        if (result.getType() != RayTraceResult.Type.ENTITY) {
            if (this.level instanceof ServerWorld) {
                ((ServerWorld) this.level).sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 7, 0.2D, 0.2D, 0.2D, 0.0D);
            }
        } else {
            Entity hit = ((net.minecraft.util.math.EntityRayTraceResult) result).getEntity();
            if (!(hit instanceof EntityParasiteBase)) {
                DamageSource damagesource = this.owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, this.owner);
                hit.hurt(damagesource, this.damage);
            }
            this.remove();
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level.isClientSide) {
            this.playSound(SoundEvents.SHULKER_BULLET_HURT, 1.0F, 1.0F);
            if (this.level instanceof ServerWorld) {
                ((ServerWorld) this.level).sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 15, 0.2D, 0.2D, 0.2D, 0.0D);
            }
            this.remove();
        }
        return true;
    }

    class AIMoveControl extends MovementController {
        public AIMoveControl(EntityProjectileHomming vex) {
            super(vex);
        }

        @Override
        public void tick() {
            if (this.operation == MovementController.Action.MOVE_TO) {
                double d0 = this.wantedX - EntityProjectileHomming.this.getX();
                double d1 = this.wantedY - EntityProjectileHomming.this.getY();
                double d2 = this.wantedZ - EntityProjectileHomming.this.getZ();
                double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                d3 = (double) MathHelper.sqrt(d3);
                if (EntityProjectileHomming.this.getBoundingBox().getSize() > d3) {
                    this.operation = MovementController.Action.WAIT;
                    EntityProjectileHomming.this.setDeltaMovement(EntityProjectileHomming.this.getDeltaMovement().scale(0.5D));
                } else {
                    EntityProjectileHomming.this.setDeltaMovement(EntityProjectileHomming.this.getDeltaMovement().add(d0 / d3 * 0.05D * this.speedModifier, d1 / d3 * 0.05D * this.speedModifier, d2 / d3 * 0.05D * this.speedModifier));
                    if (EntityProjectileHomming.this.target == null) {
                        EntityProjectileHomming.this.yRot = -((float) MathHelper.atan2(EntityProjectileHomming.this.getDeltaMovement().x, EntityProjectileHomming.this.getDeltaMovement().z)) * (180.0F / (float) Math.PI);
                    } else {
                        double d4 = EntityProjectileHomming.this.target.getX() - EntityProjectileHomming.this.getX();
                        double d5 = EntityProjectileHomming.this.target.getZ() - EntityProjectileHomming.this.getZ();
                        EntityProjectileHomming.this.yRot = -((float) MathHelper.atan2(d4, d5)) * (180.0F / (float) Math.PI);
                    }
                }
            }
        }
    }
}
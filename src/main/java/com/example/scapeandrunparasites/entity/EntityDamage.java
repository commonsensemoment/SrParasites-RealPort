package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityDamage extends Entity {
    private int lifeTicks;
    private LivingEntity caster;
    private UUID casterUuid;
    private float mobDamage;
    private boolean pulling;
    private float str;
    private boolean follow;
    private Entity ffollow;
    private EntitySize customSize = EntitySize.scalable(1.2F, 0.9F);

    public EntityDamage(EntityType<? extends EntityDamage> type, World worldIn) {
        super(type, worldIn);
        this.lifeTicks = 10;
    }

    public EntityDamage(World worldIn) {
        this(SRPEntities.ENTITY_DAMAGE.get(), worldIn);
    }

    public EntityDamage(World worldIn, double x, double y, double z, float rotation, LivingEntity casterIn, float damage, boolean pull, float strenght) {
        this(worldIn);
        this.setCaster(casterIn);
        this.yRot = rotation * (180.0F / (float) Math.PI);
        this.setPos(x, y, z);
        this.mobDamage = damage;
        this.pulling = pull;
        this.str = strenght;
    }

    public EntityDamage(World worldIn, double x, double y, double z, float rotation, LivingEntity casterIn, float damage, boolean pull, float strenght, float w, float h) {
        this(worldIn, x, y, z, rotation, casterIn, damage, pull, strenght);
        this.customSize = EntitySize.scalable(w, h);
        this.refreshDimensions();
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return this.customSize;
    }

    @Override
    protected void defineSynchedData() {
    }

    public void setCaster(@Nullable LivingEntity in) {
        this.caster = in;
        this.casterUuid = in == null ? null : in.getUUID();
    }

    public void setFollower(Entity in) {
        this.follow = true;
        this.ffollow = in;
    }

    @Nullable
    public LivingEntity getCaster() {
        if (this.caster == null && this.casterUuid != null && this.level instanceof ServerWorld) {
            Entity entity = ((ServerWorld) this.level).getEntity(this.casterUuid);
            if (entity instanceof LivingEntity) {
                this.caster = (LivingEntity) entity;
            }
        }
        return this.caster;
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
        if (compound.hasUUID("OwnerUUID")) {
            this.casterUuid = compound.getUUID("OwnerUUID");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
        if (this.casterUuid != null) {
            compound.putUUID("OwnerUUID", this.casterUuid);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
            if (this.follow) {
                if (this.ffollow == null) {
                    if (0 > --this.lifeTicks) {
                        this.remove();
                    }
                } else {
                    AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(1.5D);

                    for (LivingEntity entityIn : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                        RayTraceResult ray = this.level.clip(new RayTraceContext(
                                new Vector3d(this.getX(), this.getY() + (double) this.getEyeHeight(), this.getZ()),
                                new Vector3d(entityIn.getX(), entityIn.getY() + (double) entityIn.getEyeHeight(), entityIn.getZ()),
                                RayTraceContext.BlockMode.COLLIDER,
                                RayTraceContext.FluidMode.NONE,
                                this
                        ));
                        if (ray.getType() == RayTraceResult.Type.MISS) {
                            this.damage(entityIn);
                        }
                    }

                    int i1 = MathHelper.floor(this.getY() + 0.1D);
                    double l1 = this.getX();
                    double i2 = this.getZ();
                    int offsetT = 0;
                    int BGrange = 2;
                    int BGheight = 2;

                    for (int k2 = -1 * BGrange; BGrange >= k2; ++k2) {
                        for (int l2 = -1 * BGrange; BGrange >= l2; ++l2) {
                            for (int j = 1 + offsetT; BGheight + offsetT >= j; ++j) {
                                double i3 = l1 + (double) k2;
                                double k = (double) (i1 + j);
                                double l = i2 + (double) l2;
                                BlockPos blockpos = new BlockPos(i3, k, l);
                                BlockState iblockstate = this.level.getBlockState(blockpos);
                                Block block = iblockstate.getBlock();
                                float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                        if (((double)bHard <= 0.3 && bHard >= 0.0F || block instanceof IMetaName) && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get() && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this.getCaster(), blockpos, iblockstate)) {
                                    this.level.destroyBlock(blockpos, true);
                                }
                            }
                        }
                    }

                    this.setPos(this.ffollow.getX(), this.ffollow.getY(), this.ffollow.getZ());
                    if (!this.ffollow.isAlive()) {
                        this.ffollow = null;
                    }
                }
            } else {
                for (LivingEntity entitylivingbase : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.3D, 0.0D, 0.2D))) {
                    this.damage(entitylivingbase);
                }

                if (0 > --this.lifeTicks) {
                    this.remove();
                }
            }
        }
    }

    private void damage(LivingEntity in) {
        if (!(in instanceof EntityParasiteBase)) {
            LivingEntity entitylivingbase = this.getCaster();
            if (in.isAlive() && !in.isInvulnerable() && in != entitylivingbase) {
                if (entitylivingbase == null) {
                    in.hurt(DamageSource.MAGIC, this.mobDamage);
                } else {
                    if (entitylivingbase.isAlliedTo(in)) {
                        return;
                    }

                    if (this.pulling) {
                        if (in instanceof PlayerEntity) {
                            this.knockBack2(in, this.str, in.getX() - this.caster.getX(), in.getZ() - this.caster.getZ());
                        } else {
                            this.knockBack2(in, this.str / 3.0F, in.getX() - this.caster.getX(), in.getZ() - this.caster.getZ());
                        }
                    } else {
                        this.knockBack2(in, this.str, this.caster.getX() - in.getX(), this.caster.getZ() - in.getZ());
                    }

                    entitylivingbase.doHurtTarget(in);
                }
            }
        }
    }

    private void knockBack2(Entity entityIn, float strength, double xRatio, double zRatio) {
        float f = MathHelper.sqrt(xRatio * xRatio + zRatio * zRatio);
        if (f > 0.0F) {
            double mx = entityIn.getDeltaMovement().x / 2.0D - xRatio / (double) f * (double) strength;
            double mz = entityIn.getDeltaMovement().z / 2.0D - zRatio / (double) f * (double) strength;
            double my = entityIn.getDeltaMovement().y;
            if (entityIn.isOnGround()) {
                my = Math.min(my / 2.0D + (double) strength, 0.4D);
            }
            entityIn.setDeltaMovement(mx, my, mz);
        }
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}


package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectilePullball extends EntitySRPProjectile {
    private byte type;

    public EntityProjectilePullball(EntityType<? extends EntityProjectilePullball> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityProjectilePullball(World worldIn) {
        this(SRPEntities.PULLING_BALL.get(), worldIn);
    }

    public EntityProjectilePullball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ, byte t) {
        super(SRPEntities.PULLING_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.type = t;
    }

    @Override
    protected IParticleData getTrailParticle() {
        return ParticleTypes.POOF;
    }

    @Override
    protected void onHit(RayTraceResult result) {
        if (!this.level.isClientSide) {
            if (result.getType() != RayTraceResult.Type.ENTITY) {
                this.setWebsAround();
            }
            this.remove();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount == 5) {
            switch (this.type) {
                case 1:
                    this.xPower *= 2.0D;
                    this.zPower *= 2.0D;
                    break;
                case 2:
                    this.xPower *= 4.0D;
                    this.zPower *= 4.0D;
                    break;
            }
        }

        if (!this.level.isClientSide) {
            switch (this.type) {
                case 1:
                    this.pRanrac();
                    break;
                case 2:
                    this.aRanrac();
                    break;
            }
        }
    }

    private void pRanrac() {
        Entity owner = this.getOwner();
        if (owner instanceof EntityRanrac) {
            EntityRanrac ra = (EntityRanrac) owner;
            if (!ra.hasTargetedEntity()) {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(2.0D);

                for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                    if (!(mob instanceof EntityParasiteBase) && ra.canSee(mob)) {
                        if (mob == ra.getTarget()) {
                            if (!mob.isAlive()) {
                                this.remove();
                                return;
                            }

                            ra.setParasiteStatus(3);
                            mob.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2, false, false));
                            ra.setTargetedEntity(mob.getId());
                            ra.getNavigation().moveTo(mob, 0.0D);
                            ra.resetPullSkill();
                        }
                    }
                }
            } else {
                this.remove();
            }
        }
    }

    private void aRanrac() {
        Entity owner = this.getOwner();
        if (owner instanceof EntityRanracAdapted) {
            EntityRanracAdapted ra = (EntityRanracAdapted) owner;
            if (!ra.hasTargetedEntity()) {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(2.5D);

                for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                    if (!(mob instanceof EntityParasiteBase) && ra.canSee(mob)) {
                        if (mob == ra.getTarget()) {
                            if (!mob.isAlive()) {
                                this.remove();
                                return;
                            }

                            ra.setParasiteStatus(3);
                            mob.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 2, false, false));
                            ra.setTargetedEntity(mob.getId());
                            ra.getNavigation().moveTo(mob, 0.0D);
                            ra.resetPullSkill();
                        }
                    }
                }
            } else {
                this.remove();
            }
        }
    }

    private void setWebsAround() {
        int totalWebs = this.random.nextInt(3) + 1;
        int[] positionss = new int[]{-1, 0, 1};

        for (int i = 1; totalWebs >= i; ++i) {
            int pox = positionss[this.random.nextInt(3)];
            int poy = positionss[this.random.nextInt(3)];
            int poz = positionss[this.random.nextInt(3)];
            BlockPos targetPos = new BlockPos(this.getX() + (double) pox, this.getY() + (double) poy, this.getZ() + (double) poz);
            if (this.level.getBlockState(targetPos).getBlock() == Blocks.AIR) {
                this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState());
            }
        }
    }
}


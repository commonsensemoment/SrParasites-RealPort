package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.block.BlockWebBase;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class EntityProjectileWebball extends EntitySRPProjectile {
    private byte type;

    public EntityProjectileWebball(EntityType<? extends EntityProjectileWebball> type, World worldIn) {
        super(type, worldIn);
        this.type = 1;
    }

    public EntityProjectileWebball(World worldIn) {
        this(SRPEntities.WEB_BALL.get(), worldIn);
    }

    public EntityProjectileWebball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
        super(SRPEntities.WEB_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.type = 1;
    }

    public EntityProjectileWebball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ, byte t) {
        super(SRPEntities.WEB_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.type = t;
    }

    @Override
    protected IParticleData getTrailParticle() {
        return ParticleTypes.POOF;
    }

    @Override
    protected void onHit(RayTraceResult result) {
        if (!this.level.isClientSide) {
            Entity owner = this.getOwner();
            if (SRPConfigMobs.dorpaWeb) {
                this.setWebsAround();
            } else if (result.getType() == RayTraceResult.Type.ENTITY) {
                Entity hit = ((EntityRayTraceResult) result).getEntity();
                if (hit instanceof LivingEntity) {
                    LivingEntity target = (LivingEntity) hit;
                    if (target instanceof EntityParasiteBase) {
                        this.remove();
                        return;
                    }

                    int i = 3;
                    if (this.level.getDifficulty() == Difficulty.NORMAL) {
                        i = 6;
                    } else if (this.level.getDifficulty() == Difficulty.HARD) {
                        i = 9;
                    }

                    DamageSource damagesource = owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, owner);
                    target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, i * 20, 1));
                    target.hurt(damagesource, SRPAttributes.DORPA_RANGED_DAMAGE);
                    if (owner instanceof EntityParasiteBase) {
                        this.attackEntityAsMobMinimum(target, (EntityParasiteBase) owner);
                    }
                }
            }

            this.remove();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 60) {
            this.setWebsAround();
            this.remove();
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
                switch (this.type) {
                    case 1:
                        this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState());
                        break;
                    case 2:
                        this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState().setValue(BlockWebBase.VARIANT, BlockWebBase.EnumType.TWO));
                        break;
                    case 3:
                        this.level.setBlockAndUpdate(targetPos, SRPBlocks.SRPWeb.get().defaultBlockState().setValue(BlockWebBase.VARIANT, BlockWebBase.EnumType.THREE));
                        break;
                }
            }
        }
    }
}


package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.block.BlockInfestedRubble;
import com.example.scapeandrunparasites.block.BlockInfestedStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ThrowableEntity;
import net.minecraft.network.IPacket;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityThrowableAntiInfestedBlock extends ThrowableEntity {
    public EntityThrowableAntiInfestedBlock(EntityType<? extends EntityThrowableAntiInfestedBlock> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityThrowableAntiInfestedBlock(World worldIn) {
        this(SRPEntities.ANTI_INFESTED.get(), worldIn);
    }

    public EntityThrowableAntiInfestedBlock(World worldIn, LivingEntity throwerIn) {
        super(SRPEntities.ANTI_INFESTED.get(), throwerIn, worldIn);
    }

    public EntityThrowableAntiInfestedBlock(World worldIn, double x, double y, double z) {
        super(SRPEntities.ANTI_INFESTED.get(), x, y, z, worldIn);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void onHit(RayTraceResult result) {
        if (result.getType() == RayTraceResult.Type.ENTITY) {
            ((EntityRayTraceResult) result).getEntity().hurt(DamageSource.thrown(this, this.getOwner()), 0.0F);
        }

        if (!this.level.isClientSide) {
            int i1 = MathHelper.floor(this.getY() + 0.1D);
            double l1 = this.getX();
            double i2 = this.getZ();
            int offsetT = 5;
            int range = 7;

            for (int k2 = -1 * range; 1 * range >= k2; ++k2) {
                for (int l2 = -1 * range; 1 * range >= l2; ++l2) {
                    for (int j = -1 * offsetT; 1 * offsetT >= j; ++j) {
                        double i3 = l1 + (double) k2;
                        double k = (double) (i1 + j);
                        double l = i2 + (double) l2;
                        BlockPos blockpos = new BlockPos(i3, k, l);
                        BlockState iblockstate = this.level.getBlockState(blockpos);
                        Block block = iblockstate.getBlock();
                        if (block == SRPBlocks.InfestedStain.get()) {
                            BlockState revertStain = SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, 5);
                            this.level.setBlockAndUpdate(blockpos, revertStain);
                            this.level.getBlockTicks().scheduleTick(blockpos, revertStain.getBlock(), 40);
                        }

                        if (block == SRPBlocks.InfestedRubble.get()) {
                            BlockState revertRubble = SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, 5);
                            this.level.setBlockAndUpdate(blockpos, revertRubble);
                            this.level.getBlockTicks().scheduleTick(blockpos, revertRubble.getBlock(), 40);
                        }
                    }
                }
            }

            this.remove();
        } else {
            double d0 = this.random.nextGaussian() * 0.02D;
            double d1 = this.random.nextGaussian() * 0.02D;
            double d2 = this.random.nextGaussian() * 0.02D;
            this.level.addParticle(ParticleTypes.POOF, this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2);
        }
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}

package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.block.BlockInfestRemain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EntityAIBlockResidue extends Goal {
    private final EntityParasiteBase parent;
    private int range;
    private int blockBreakCounter;

    public EntityAIBlockResidue(EntityParasiteBase ghast, int range) {
        this.parent = ghast;
        this.range = range;
        this.blockBreakCounter = 200;
    }

    @Override
    public boolean canUse() {
        return this.parent.getTarget() == null && !this.parent.isInWater();
    }

    @Override
    public void stop() {
        this.parent.setParasiteStatus(0);
        this.blockBreakCounter = 200;
    }

    @Override
    public void tick() {
        if (this.blockBreakCounter > 0) {
            if (this.parent.level.random.nextInt(6) == 0) {
                --this.blockBreakCounter;
            }
        } else {
            --this.blockBreakCounter;
            if (this.blockBreakCounter == -1) {
                this.parent.setParasiteStatus(25);
                this.parent.getNavigation().stop();
                this.parent.playSound(SRPSounds.ADAPTED_V.get(), 2.0F, 1.0F);
            }

            if (this.blockBreakCounter == -40) {
                this.parent.playSound(SRPSounds.ADAPTED_V.get(), 2.0F, 1.0F);
            }

            this.parent.particleStatus((byte) 13);
            if (this.blockBreakCounter == -60) {
                double i1 = (double) MathHelper.floor(this.parent.getY() + 0.1D);
                double l1 = this.parent.getX();
                double i2 = this.parent.getZ();
                World world = this.parent.level;

                for (int k2 = -1 * this.range; 1 * this.range >= k2; ++k2) {
                    for (int l2 = -1 * this.range; 1 * this.range >= l2; ++l2) {
                        double i3 = l1 + (double) k2;
                        double l = i2 + (double) l2;
                        BlockPos blockpos = new BlockPos(i3, i1, l);
                        Block block = this.parent.level.getBlockState(blockpos).getBlock();
                        Block blockDown = this.parent.level.getBlockState(blockpos.below()).getBlock();
                        if (block == Blocks.AIR && blockDown != Blocks.AIR && world.getBlockState(blockpos.below()).isSolidRender(world, blockpos.below()) && blockDown != SRPBlocks.InfestedStain.get() && this.parent.level.random.nextInt(2) == 0) {
                            this.parent.level.setBlockAndUpdate(blockpos, SRPBlocks.InfestRemain.get().defaultBlockState().setValue(BlockInfestRemain.VARIANT, BlockInfestRemain.EnumType.MEDIUM));
                        }
                    }
                }
            }

            if (this.blockBreakCounter == -100) {
                this.parent.setParasiteStatus(0);
                this.blockBreakCounter = 200;
            }
        }
    }
}


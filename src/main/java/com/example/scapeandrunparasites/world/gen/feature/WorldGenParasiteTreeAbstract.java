package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldWriter;
import net.minecraft.world.World;

public abstract class WorldGenParasiteTreeAbstract {
    private final boolean doBlockNotify;

    public WorldGenParasiteTreeAbstract(boolean notify) {
        this.doBlockNotify = notify;
    }

    public abstract boolean generate(World worldIn, Random rand, BlockPos position);

    protected void setBlockAndNotifyAdequately(IWorldWriter worldIn, BlockPos pos, BlockState state) {
        if (this.doBlockNotify) {
            worldIn.setBlock(pos, state, 3);
        } else {
            worldIn.setBlock(pos, state, 2 | 16);
        }
    }

    protected boolean canGrowInto(Block blockType) {
        Material material = blockType.defaultBlockState().getMaterial();
        return material == Material.AIR
                || material == Material.LEAVES
                || blockType == Blocks.GRASS_BLOCK
                || blockType == Blocks.DIRT
                || blockType.is(BlockTags.LOGS)
                || blockType.is(BlockTags.LEAVES)
                || blockType.is(BlockTags.SAPLINGS)
                || blockType == Blocks.VINE
                || blockType == SRPBlocks.ParasiteBush.get();
    }

    protected void setDirtAt(World worldIn, BlockPos pos) {
        if (worldIn.getBlockState(pos).getBlock() != Blocks.DIRT) {
            this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState());
        }
    }

    public boolean isReplaceable(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        return state.isAir(world, pos)
                || block.is(BlockTags.LEAVES)
                || block.is(BlockTags.LOGS)
                || this.canGrowInto(block)
                || block == SRPBlocks.ParasiteBush.get();
    }
}

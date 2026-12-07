package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockInfestedBush;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteBush extends WorldGenParasiteGenAbstract {
    private final BlockState tallGrassState;
    private int type;
    private boolean parasite;

    public WorldGenParasiteBush(boolean notify, BlockParasiteBush.EnumType variant, int type) {
        super(notify);
        this.tallGrassState = SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, variant);
        this.type = type;
        this.parasite = true;
    }

    public WorldGenParasiteBush(boolean notify, BlockInfestedBush.EnumType variant, int type) {
        super(notify);
        this.tallGrassState = SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, variant);
        this.type = type;
        this.parasite = false;
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        if (this.type == 3) {
            this.flowerGen(worldIn, rand, position);
            return true;
        } else if (this.type == 4) {
            for (int i = 0; 128 > i; ++i) {
                BlockPos blockpos = position.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
                if (this.parasite) {
                    if (worldIn.getBlockState(blockpos).getBlock() == Blocks.AIR && this.tallGrassState.canSurvive(worldIn, blockpos) && this.checkFloor(worldIn, blockpos)) {
                        this.VinGen(worldIn, rand, blockpos);
                    }
                } else if (worldIn.getBlockState(blockpos).getBlock() == Blocks.AIR && this.tallGrassState.canSurvive(worldIn, blockpos) && this.checkFloor(worldIn, blockpos)) {
                    this.VinGen(worldIn, rand, blockpos);
                }
            }

            this.VinGen(worldIn, rand, position);
            return true;
        } else {
            for (BlockState iblockstate = worldIn.getBlockState(position); (iblockstate.getBlock() == Blocks.AIR || iblockstate.getBlock().is(BlockTags.LEAVES)) && position.getY() > 0; iblockstate = worldIn.getBlockState(position)) {
                position = position.below();
            }

            switch (this.type) {
                case 1:
                    for (int i = 0; 128 > i; ++i) {
                        BlockPos blockpos = position.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
                        if (worldIn.getBlockState(blockpos).getBlock() == Blocks.AIR && this.tallGrassState.canSurvive(worldIn, blockpos) && this.checkFloor(worldIn, blockpos)) {
                            worldIn.setBlock(blockpos, this.tallGrassState, 2);
                        }
                    }
                    break;
                case 2:
                    for (int i = 0; 4 > i; ++i) {
                        BlockPos blockpos = position.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
                        if (worldIn.getBlockState(blockpos).getBlock() == Blocks.AIR && this.tallGrassState.canSurvive(worldIn, blockpos) && this.checkFloor(worldIn, blockpos)) {
                            worldIn.setBlock(blockpos, this.tallGrassState, 2);
                        }
                    }
            }

            return true;
        }
    }

    public boolean flowerGen(World worldIn, Random rand, BlockPos position) {
        for (int i = 0; 64 > i; ++i) {
            BlockPos blockpos = position.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
            if (worldIn.getBlockState(blockpos).getBlock() == Blocks.AIR && 255 > blockpos.getY() && this.tallGrassState.canSurvive(worldIn, blockpos) && this.checkFloor(worldIn, blockpos)) {
                worldIn.setBlock(blockpos, this.tallGrassState, 2);
            }
        }

        return true;
    }

    public boolean VinGen(World worldIn, Random rand, BlockPos position) {
        for (int i = 0; 10 > i; ++i) {
            BlockPos blockpos = position.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
            if (worldIn.getBlockState(blockpos).getBlock() == Blocks.AIR) {
                int j = 1 + rand.nextInt(rand.nextInt(3) + 3);

                for (int k = 0; j > k; ++k) {
                    BlockPos targetPos = blockpos.above(k);
                    if (this.tallGrassState.canSurvive(worldIn, targetPos) && worldIn.getBlockState(targetPos).getBlock() == Blocks.AIR) {
                        worldIn.setBlock(targetPos, this.tallGrassState, 2);
                    }
                }
            }
        }

        return true;
    }

    private boolean checkFloor(World worldIn, BlockPos position) {
        return worldIn.getBlockState(position.below()).isSolidRender(worldIn, position.below());
    }
}


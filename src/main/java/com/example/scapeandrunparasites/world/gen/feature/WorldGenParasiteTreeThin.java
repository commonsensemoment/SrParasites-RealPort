package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteCanister;
import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteTreeThin extends WorldGenParasiteTreeAbstract {
    public WorldGenParasiteTreeThin(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        int i = 16;
        boolean flag = true;
        if (worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR) {
            return false;
        } else if (position.getY() >= 1 && worldIn.getMaxBuildHeight() >= position.getY() + i + 1) {
            for (int j = position.getY(); position.getY() + 1 + i >= j; ++j) {
                int k = 1;
                if (j == position.getY()) {
                    k = 0;
                }

                if (j >= position.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable blockpos$mutableblockpos = new BlockPos.Mutable();

                for (int l = position.getX() - k; position.getX() + k >= l && flag; ++l) {
                    for (int i1 = position.getZ() - k; position.getZ() + k >= i1 && flag; ++i1) {
                        if (j >= 0 && worldIn.getMaxBuildHeight() > j) {
                            if (!this.isReplaceable(worldIn, blockpos$mutableblockpos.set(l, j, i1))) {
                                flag = false;
                            }
                        } else {
                            flag = false;
                        }
                    }
                }
            }

            if (!flag) {
                return false;
            } else {
                BlockPos current = position;

                while (!worldIn.getBlockState(current.below()).isSolidRender(worldIn, current.below()) && current.below().getY() >= 1) {
                    current = current.below();
                    this.placeTrunk(worldIn, current);
                }

                current = this.placeColumn(worldIn, position, 3, rand, 0.0D, 4);
                this.grow(worldIn, current.north(), rand, 1);
                this.grow(worldIn, current.east(), rand, 2);
                this.grow(worldIn, current.south(), rand, 3);
                this.grow(worldIn, current.west(), rand, 4);
                return true;
            }
        } else {
            return false;
        }
    }

    private void placeThin(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteThin.get().defaultBlockState());
    }

    private void placeCanister(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteCanister.get().defaultBlockState().setValue(BlockParasiteCanister.VARIANT, BlockParasiteCanister.EnumType.LUMP));
    }

    private void placeTrunk(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE));
    }

    private BlockPos placeColumn(World worldIn, BlockPos pos, int times, Random rand, double extraChance, int minimum) {
        int current = pos.getY();
        int atm = current;
        BlockPos newPos = pos;
        times = rand.nextInt(times) + minimum;
        if (worldIn.getBlockState(pos.below()).getBlock() == Blocks.AIR && extraChance >= rand.nextDouble()) {
            this.placeCanister(worldIn, pos.below());
        }

        while (atm + times > current && minimum != 1) {
            this.placeThin(worldIn, newPos);
            newPos = newPos.above();
            ++current;
        }

        this.placeThin(worldIn, newPos);
        return newPos;
    }

    private void grow(World worldIn, BlockPos pos, Random rand, int direction) {
        pos = this.placeColumn(worldIn, pos, 2, rand, 0.3D, 2);
        if (rand.nextInt(3) == 0) {
            pos = this.directionToGrow(pos, direction);
            pos = this.placeColumn(worldIn, pos, 3, rand, 0.5D, 2);
            if (rand.nextInt(5) == 0) {
                pos = this.directionToGrow(pos, direction);
                this.placeColumn(worldIn, pos, 3, rand, 0.7D, 2);
            } else {
                pos = this.directionToGrow(pos, direction);
                this.placeColumn(worldIn, pos, 1, rand, 0.7D, 1);
            }
        } else {
            pos = this.directionToGrow(pos, direction);
            this.placeColumn(worldIn, pos, 1, rand, 0.5D, 1);
        }
    }

    private BlockPos directionToGrow(BlockPos pos, int choice) {
        switch (choice) {
            case 1:
                return pos.north();
            case 2:
                return pos.east();
            case 3:
                return pos.south();
            default:
                return pos.west();
        }
    }
}


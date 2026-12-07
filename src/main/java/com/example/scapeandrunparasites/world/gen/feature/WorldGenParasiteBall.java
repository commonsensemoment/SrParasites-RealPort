package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.world.gen.WorldGenCustomStructures;
import com.example.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteBall extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteBall(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        int i = 12;
        boolean flag = true;
        if (worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR) {
            return false;
        } else if (position.getY() >= 1 && worldIn.getMaxBuildHeight() >= position.getY() + i + 1) {
            for (int j = position.getY(); position.getY() + 1 + i >= j; ++j) {
                int k = 4;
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
                int extra = rand.nextInt(4);
                BlockPos current = position.above(2 + extra);
                WorldGenCustomStructures.generateInPosition(new WorldGenStructure("ball"), new Random(), worldIn, current, 3);
                BlockPos center = new BlockPos(position.getX(), position.getY(), position.getZ());
                boolean skip = true;

                for (int z = 1; 4 >= z; ++z) {
                    if (0.5D >= rand.nextDouble() && skip) {
                        skip = false;
                    } else {
                        BlockPos root = center.above(3 + extra);
                        root = this.getDirectionRoot(root, z, 3);
                        this.placeThin(worldIn, root);
                        root = root.below();
                        this.placeThin(worldIn, root);
                        root = this.getDirectionRoot(root, z, 1);
                        this.placeThin(worldIn, root);

                        while (!worldIn.getBlockState(root.below()).isSolidRender(worldIn, root.below())) {
                            root = root.below();
                            this.placeThin(worldIn, root);
                        }

                        for (int j = 1; 4 >= j; ++j) {
                            BlockPos roots = this.getDirectionRoot(root, j, 1);
                            if (!worldIn.getBlockState(roots).isSolidRender(worldIn, roots)) {
                                this.placeThin(worldIn, roots);
                            }
                        }
                    }
                }

                return true;
            }
        } else {
            return false;
        }
    }

    private void placeThin(World worldIn, BlockPos pos) {
        if (worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
            this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteThin.get().defaultBlockState());
        } else {
            this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE));
        }
    }

    private BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 1:
                return center.south(times);
            case 2:
                return center.west(times);
            case 3:
                return center.north(times);
            default:
                return center.east(times);
        }
    }
}


package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteTallFlower extends WorldGenParasiteGenAbstract {
    private BlockState plant;
    private BlockState petal;
    private BlockState base;

    public WorldGenParasiteTallFlower(boolean notify) {
        super(notify);
        this.plant = SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.PLANT);
        this.petal = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
        this.base = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        int i = 25;
        boolean flag = true;
        if (worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR) {
            return false;
        } else if (position.getY() >= 1 && worldIn.getMaxBuildHeight() >= position.getY() + i + 1) {
            for (int j = position.getY(); position.getY() + 1 + i >= j; ++j) {
                int k = 2;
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
                int lag = 0;
                BlockPos current = position;

                while (!worldIn.getBlockState(current.below()).isSolidRender(worldIn, current.below()) && current.below().getY() >= 1) {
                    current = current.below();

                    for (int yyy = 0; lag >= yyy; ++yyy) {
                        for (int xs = -1; 1 >= xs; ++xs) {
                            for (int zs = -1; 1 >= zs; ++zs) {
                                this.placeBlock(worldIn, new BlockPos(current.getX() + xs, current.getY(), current.getZ() + zs), this.base);
                            }
                        }
                    }
                }

                current = position;
                lag = rand.nextInt(2) + 1;

                for (int yyy = 0; lag > yyy; ++yyy) {
                    for (int xs = -1; 1 >= xs; ++xs) {
                        for (int zs = -1; 1 >= zs; ++zs) {
                            this.placeBlock(worldIn, new BlockPos(current.getX() + xs, current.getY(), current.getZ() + zs), this.base);
                        }
                    }

                    current = current.above();
                }

                current = current.below();
                current = current.above();
                this.placeBlock(worldIn, current, this.base);

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos var27 = this.getDirectionRoot(current, dir, 1);
                    this.placeColumn(worldIn, var27, 2, rand, 0.0D, this.base);
                }

                current = this.placeColumn(worldIn, current, 5, rand, 0.0D, this.plant);
                if (rand.nextInt(8) != 0) {
                    current = this.getDirectionRoot(current, rand.nextInt(4), 1);
                }

                current = this.placeColumn(worldIn, current, 5, rand, 0.0D, this.plant);
                if (rand.nextInt(8) != 0) {
                    current = this.getDirectionRoot(current, rand.nextInt(4), 1);
                }

                current = this.placeColumn(worldIn, current, 5, rand, 0.0D, this.plant);
                if (rand.nextInt(5) != 0) {
                    if (rand.nextInt(8) != 0) {
                        current = this.getDirectionRoot(current, rand.nextInt(4), 1);
                    }

                    current = this.placeColumn(worldIn, current, 5, rand, 0.0D, this.plant);
                }

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos var28 = this.getDirectionRoot(current, dir, 1);
                    this.placeBlock(worldIn, var28, this.petal);
                }

                current = this.placeColumn(worldIn, current, 1, rand, 0.0D, this.petal);
                lag = 2;

                for (int yyy = 0; lag > yyy; ++yyy) {
                    for (int xs = -1; 1 >= xs; ++xs) {
                        for (int zs = -1; 1 >= zs; ++zs) {
                            this.placeBlock(worldIn, new BlockPos(current.getX() + xs, current.getY(), current.getZ() + zs), this.petal);
                        }
                    }

                    current = current.above();
                }

                this.placeBlock(worldIn, current, this.petal);

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos var29 = this.getDirectionRoot(current.below(2), dir, 2);
                    var29 = this.placeColumn(worldIn, var29, 4, rand, 0.0D, this.petal);
                    var29 = this.getDirectionRoot(var29, dir, 1);
                    var29 = this.placeColumn(worldIn, var29, 2, rand, 0.0D, this.petal);
                    var29 = this.getDirectionRoot(var29, dir, 1);
                    this.placeColumn(worldIn, var29, 1, rand, 0.0D, this.petal);
                }

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos var34 = this.getDirectionRoot(current.below(2), dir, 2);
                    var34 = this.directionToGrow(var34, (dir + 1) % 4, false);
                    var34 = this.directionToGrow(var34, (dir + 1) % 4, false);
                    this.placeColumn(worldIn, var34, 3, rand, 0.0D, this.petal);
                }

                return true;
            }
        } else {
            return false;
        }
    }

    private void placeBlock(World worldIn, BlockPos pos, BlockState state) {
        this.setBlockAndNotifyAdequately(worldIn, pos, state);
    }

    private BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 0:
                return center.south(times);
            case 1:
                return center.west(times);
            case 2:
                return center.north(times);
            default:
                return center.east(times);
        }
    }

    private BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, double extraChance, BlockState state) {
        int current = pos.getY();
        int atm = current;

        BlockPos newPos;
        for (newPos = pos; atm + in > current; ++current) {
            this.placeBlock(worldIn, newPos, state);
            newPos = newPos.above();
        }

        return newPos;
    }

    private BlockPos directionToGrow(BlockPos atm, int choice, boolean sideCurse) {
        atm = atm.above();
        if (sideCurse) {
            switch (choice) {
                case 0:
                    atm = atm.north();
                    atm = atm.east();
                    break;
                case 1:
                    atm = atm.north();
                    atm = atm.west();
                    break;
                case 10:
                    atm = atm.east();
                    atm = atm.north();
                    break;
                case 11:
                    atm = atm.east();
                    atm = atm.south();
                    break;
                case 20:
                    atm = atm.south();
                    atm = atm.east();
                    break;
                case 21:
                    atm = atm.south();
                    atm = atm.west();
                    break;
                case 30:
                    atm = atm.west();
                    atm = atm.north();
                    break;
                default:
                    atm = atm.west();
                    atm = atm.south();
            }

            return atm;
        } else {
            switch (choice) {
                case 0:
                    atm = atm.north();
                    break;
                case 1:
                    atm = atm.east();
                    break;
                case 2:
                default:
                    atm = atm.south();
                    break;
                case 3:
                    atm = atm.west();
            }

            return atm;
        }
    }
}
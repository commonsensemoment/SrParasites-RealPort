package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteTenFlower extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteTenFlower(boolean notify) {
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
                int lag = 0;
                BlockPos current = position;

                while (!worldIn.getBlockState(current.below()).isSolidRender(worldIn, current.below()) && current.below().getY() >= 1) {
                    current = current.below();

                    for (int yyy = 0; lag >= yyy; ++yyy) {
                        for (int xs = -1; 1 >= xs; ++xs) {
                            for (int zs = -1; 1 >= zs; ++zs) {
                                this.placeTrunk(worldIn, new BlockPos(current.getX() + xs, current.getY(), current.getZ() + zs));
                            }
                        }
                    }
                }

                current = position;
                lag = rand.nextInt(2) + 1;

                for (int yyy = 0; lag >= yyy; ++yyy) {
                    for (int xs = -1; 1 >= xs; ++xs) {
                        for (int zs = -1; 1 >= zs; ++zs) {
                            this.placeTrunk(worldIn, new BlockPos(current.getX() + xs, current.getY(), current.getZ() + zs));
                        }
                    }

                    current = current.above();
                }

                current = current.below();
                int times = 0;
                int dirHelper = 0;

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos posHelper2 = this.getDirectionRoot(current, dir, 2);
                    this.placeTrunk(worldIn, posHelper2);
                }

                current = current.above();

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos posHelper2 = current;
                    times = 1;

                    for (int var19 = rand.nextInt(2) + 3; var19 >= times; ++times) {
                        posHelper2 = this.getDirectionRoot(posHelper2, dir, 1);
                        this.placeTrunk(worldIn, posHelper2);
                    }

                    posHelper2 = posHelper2.above();
                    this.placeTrunk(worldIn, posHelper2);
                    posHelper2 = this.getDirectionRoot(posHelper2, dir, 1);
                    this.placeTrunk(worldIn, posHelper2);
                    BlockPos posHelper0 = posHelper2;

                    for (int help = 1; 3 >= help; help += 2) {
                        dirHelper = (dir + help) % 4;
                        posHelper2 = this.getDirectionRoot(posHelper0, dirHelper, 1);
                        posHelper2 = posHelper2.above();
                        posHelper2 = this.placeColumn(worldIn, posHelper2, rand.nextInt(3) + 1, rand, 0.0D);
                        int firrr = help != 1 || dir != 0 && dir != 3 ? 1 : 0;
                        if (dir == 2 && help == 3) {
                            firrr = 0;
                        }

                        if (dir == 1 && help == 3) {
                            firrr = 0;
                        }

                        posHelper2 = this.directionToGrow(posHelper2.below(), dir * 10 + firrr, true);
                        posHelper2 = this.placeColumn(worldIn, posHelper2, rand.nextInt(3) + 1, rand, 0.0D);
                        posHelper2 = this.directionToGrow(posHelper2, dir * 10 + firrr, true);
                        this.placeColumn(worldIn, posHelper2.below(), rand.nextInt(3) + 1, rand, 0.0D);
                    }
                }

                current = this.placeColumn(worldIn, current, rand.nextInt(4) + 4, rand, 0.0D);

                for (int dir = 0; 3 >= dir; ++dir) {
                    BlockPos posHelper2 = this.placeColumn(worldIn, this.getDirectionRoot(current, dir, 1), rand.nextInt(3) + 2, rand, 0.0D);
                    int glob = 3;
                    posHelper2 = posHelper2.below(2);

                    for (int kkk = 0; glob >= kkk; ++kkk) {
                        if (kkk == 0) {
                            this.placeColumn(worldIn, this.getDirectionRoot(posHelper2, dir, 1), 1, rand, 0.0D);
                            posHelper2 = posHelper2.above();
                        }

                        posHelper2 = this.getDirectionRoot(posHelper2, dir, kkk == 0 ? 2 : 1);
                        posHelper2 = this.placeColumn(worldIn, posHelper2, rand.nextInt(4) + 1, rand, 0.0D);
                    }
                }

                return true;
            }
        } else {
            return false;
        }
    }

    private void placeTrunk(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER));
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

    private BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, double extraChance) {
        int current = pos.getY();
        int atm = current;

        BlockPos newPos;
        for (newPos = pos; atm + in > current; ++current) {
            this.placeTrunk(worldIn, newPos);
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


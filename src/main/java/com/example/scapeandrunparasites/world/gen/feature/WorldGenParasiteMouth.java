package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.state.properties.Half;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteMouth extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteMouth(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        this.genMouth(worldIn, rand, position);
        int rana = rand.nextInt(7) + 1;
        if (rand.nextBoolean()) {
            rana *= -1;
        }

        int x = rana + position.getX();
        int z = position.getZ();
        if (x == 7) {
            rana = rand.nextInt(7) + 1;
            if (rand.nextBoolean()) {
                rana *= -1;
            }
            z += rana;
        } else {
            rana = 7;
            if (rand.nextBoolean()) {
                rana *= -1;
            }
            z += rana;
        }

        BlockPos newp = new BlockPos(x, position.getY(), z);
        newp = ParasiteEventEntity.getFloor(worldIn, newp, 5);
        if (newp != null) {
            this.genMouth(worldIn, rand, newp);
        }

        return true;
    }

    private void genMouth(World worldIn, Random rand, BlockPos position) {
        for (int yyy = 0; 2 >= yyy; ++yyy) {
            for (int xs = -2; 2 >= xs; ++xs) {
                for (int zs = -2; 2 >= zs; ++zs) {
                    if (worldIn.getBlockState(new BlockPos(position.getX() + xs, position.getY() + yyy, position.getZ() + zs)).getBlock() != Blocks.AIR) {
                        return;
                    }
                }
            }
        }

        this.placePeri(worldIn, position, 1, 2);
        this.placePeri(worldIn, position, 2, 1);
        BlockPos current = position;
        int i = 7;

        while ((!worldIn.getBlockState(current.below()).isSolidRender(worldIn, current.below()) || i >= 0) && current.below().getY() > 2) {
            --i;
            this.setBlockAndNotifyAdequately(worldIn, current, Blocks.AIR.defaultBlockState());
            current = current.below();
            this.placePeri(worldIn, current, 5, 1);
        }

        this.placeFlesh(worldIn, current);
    }

    private void placeMouth(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteMouth.get().defaultBlockState());
    }

    private void placeFlesh(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH));
    }

    private void placeFleshStair(World worldIn, BlockPos pos, int direction, boolean bottom, int times) {
        switch (direction) {
            case 0:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.south(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.SOUTH).setValue(StairsBlock.HALF, Half.BOTTOM));
                    this.placeColumn(worldIn, pos.south(times).below(), 2, (Random) null, 0.0D);
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.south(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.SOUTH).setValue(StairsBlock.HALF, Half.TOP));
                }
                break;
            case 1:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.west(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.WEST).setValue(StairsBlock.HALF, Half.BOTTOM));
                    this.placeColumn(worldIn, pos.west(times).below(), 2, (Random) null, 0.0D);
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.west(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.WEST).setValue(StairsBlock.HALF, Half.TOP));
                }
                break;
            case 2:
            default:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.north(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.NORTH).setValue(StairsBlock.HALF, Half.BOTTOM));
                    this.placeColumn(worldIn, pos.north(times).below(), 2, (Random) null, 0.0D);
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.north(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.NORTH).setValue(StairsBlock.HALF, Half.TOP));
                }
                break;
            case 3:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.east(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.EAST).setValue(StairsBlock.HALF, Half.BOTTOM));
                    this.placeColumn(worldIn, pos.east(times).below(), 2, (Random) null, 0.0D);
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.east(times), SRPBlocks.ParasiteStainFleshStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.EAST).setValue(StairsBlock.HALF, Half.TOP));
                }
        }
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
        int currentY = pos.getY();
        int atm = current;

        BlockPos newPos;
        for (newPos = pos; atm + in > current && currentY > 2; ++current) {
            --currentY;
            this.placeFlesh(worldIn, newPos);
            newPos = newPos.below();
        }

        return newPos;
    }

    private void placePeri(World worldIn, BlockPos position, int type, int area) {
        for (int i = 0; 3 >= i; ++i) {
            BlockPos helper = this.getDirectionRoot(position, i, area);
            this.placeColumn(worldIn, helper.below(), 2, (Random) null, 0.0D);
            if (type == 5) {
                this.placeFlesh(worldIn, helper);
            } else if (type == 1) {
                this.placeFleshStair(worldIn, helper, i, true, 0);
            } else {
                this.placeMouth(worldIn, helper);
            }

            BlockPos rootH = helper;

            for (int o = 0; 2 > o; ++o) {
                if (o == 0) {
                    helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                } else {
                    helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                }

                this.placeColumn(worldIn, helper.below(), 2, (Random) null, 0.0D);
                if (type == 5) {
                    this.placeFlesh(worldIn, helper);
                } else if (type == 1) {
                    this.placeFleshStair(worldIn, helper, i, true, 0);
                } else {
                    this.placeMouth(worldIn, helper);
                }
            }
        }
    }

    private BlockPos directionToGrow(BlockPos atm, int choice, boolean sideCurse) {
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
                    atm = atm.south();
                    break;
                case 11:
                    atm = atm.east();
                    atm = atm.north();
                    break;
                case 20:
                    atm = atm.south();
                    atm = atm.west();
                    break;
                case 21:
                    atm = atm.south();
                    atm = atm.east();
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


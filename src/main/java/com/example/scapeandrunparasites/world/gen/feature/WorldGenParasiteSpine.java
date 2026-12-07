package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.state.properties.Half;
import net.minecraft.state.properties.SlabType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteSpine extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteSpine(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        int i = 28;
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
                BlockPos current = position;
                int partner = rand.nextInt(4);
                BlockPos twoCurrent = this.directionToGrow(position, partner, false);
                int atmm = (partner + 1) % 4;

                while (!worldIn.getBlockState(current.below()).isSolidRender(worldIn, current.below()) && current.below().getY() >= 1) {
                    current = current.below();
                    twoCurrent = twoCurrent.below();
                    this.placeTrunk(worldIn, current);
                    this.placeTrunk(worldIn, twoCurrent);

                    for (int z = 0; 3 >= z; ++z) {
                        this.placeTrunk(worldIn, this.directionToGrow(current, z, false));
                        this.placeTrunk(worldIn, this.directionToGrow(twoCurrent, z, false));
                    }
                }

                twoCurrent = this.directionToGrow(position, partner, false);
                this.placeStair(worldIn, position, atmm, true, 1, false);
                current = this.placeColumn(worldIn, position, 4, rand, partner, 27, true);
                this.placeStair(worldIn, current, atmm, true, 0, false);
                this.placeColumn(worldIn, this.directionToGrow(position, (atmm + 2) % 4, false), 5, rand, partner, -1, false);
                this.placeStair(worldIn, twoCurrent, atmm, true, 1, false);
                twoCurrent = this.placeColumn(worldIn, twoCurrent, 4, rand, (partner + 2) % 4, 27, true);
                this.placeStair(worldIn, twoCurrent, atmm, true, 0, false);
                this.placeColumn(worldIn, this.directionToGrow(this.directionToGrow(position, partner, false), (atmm + 2) % 4, false), 5, rand, partner, -1, false);
                this.placeStair(worldIn, twoCurrent.below(4), partner, true, 1, false);
                this.placeStair(worldIn, current.below(4), (partner + 2) % 4, true, 1, false);
                current = this.directionToGrow(current.above(), atmm, true);
                current = this.placeColumn(worldIn, current, 2, rand, partner, 14, true);
                this.placeStair(worldIn, current, atmm, true, 0, false);
                twoCurrent = this.directionToGrow(twoCurrent.above(), atmm, true);
                twoCurrent = this.placeColumn(worldIn, twoCurrent, 2, rand, (partner + 2) % 4, 14, true);
                this.placeStair(worldIn, twoCurrent, atmm, true, 0, false);
                int randomG = rand.nextInt(4) + 3;
                current = this.directionToGrow(current.above(), atmm, true);
                this.placeStair(worldIn, current.below(), (atmm + 2) % 4, false, 0, false);
                current = this.placeColumn(worldIn, current, randomG, rand, partner, 7, true);
                this.placeStair(worldIn, current, atmm, true, 0, false);
                twoCurrent = this.directionToGrow(twoCurrent.above(), atmm, true);
                this.placeStair(worldIn, twoCurrent.below(), (atmm + 2) % 4, false, 0, false);
                twoCurrent = this.placeColumn(worldIn, twoCurrent, randomG, rand, (partner + 2) % 4, 7, true);
                this.placeStair(worldIn, twoCurrent, atmm, true, 0, false);
                randomG = rand.nextInt(5) + 6;
                current = this.directionToGrow(current.above(), atmm, true);
                this.placeStair(worldIn, current.below(), (atmm + 2) % 4, false, 0, false);
                current = this.placeColumn(worldIn, current, randomG, rand, partner, 2, true);
                this.placeStair(worldIn, current, atmm, true, 0, false);
                twoCurrent = this.directionToGrow(twoCurrent.above(), atmm, true);
                this.placeStair(worldIn, twoCurrent.below(), (atmm + 2) % 4, false, 0, false);
                twoCurrent = this.placeColumn(worldIn, twoCurrent, randomG, rand, (partner + 2) % 4, 2, true);
                this.placeStair(worldIn, twoCurrent, atmm, true, 0, false);
                randomG = rand.nextInt(5) + 6;
                current = this.directionToGrow(current.above(), atmm, true);
                this.placeStair(worldIn, current.below(), (atmm + 2) % 4, false, 0, false);
                current = this.placeColumn(worldIn, current, randomG, rand, partner, 0, true);
                this.placeStair(worldIn, current, atmm, true, 0, false);
                twoCurrent = this.directionToGrow(twoCurrent.above(), atmm, true);
                this.placeStair(worldIn, twoCurrent.below(), (atmm + 2) % 4, false, 0, false);
                twoCurrent = this.placeColumn(worldIn, twoCurrent, randomG, rand, (partner + 2) % 4, 0, true);
                this.placeStair(worldIn, twoCurrent, atmm, true, 0, false);
                return true;
            }
        } else {
            return false;
        }
    }

    private void placeStair(World worldIn, BlockPos pos, int direction, boolean bottom, int times, boolean slab) {
        switch (direction) {
            case 0:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.south(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.SOUTH).setValue(StairsBlock.HALF, Half.BOTTOM));
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.south(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.SOUTH).setValue(StairsBlock.HALF, Half.TOP));
                    if (slab) {
                        this.setBlockAndNotifyAdequately(worldIn, pos.south(times + 1), SRPBlocks.ParasiteRubbleSlabHalf.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                    }
                }
                break;
            case 1:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.west(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.WEST).setValue(StairsBlock.HALF, Half.BOTTOM));
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.west(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.WEST).setValue(StairsBlock.HALF, Half.TOP));
                    if (slab) {
                        this.setBlockAndNotifyAdequately(worldIn, pos.west(times + 1), SRPBlocks.ParasiteRubbleSlabHalf.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                    }
                }
                break;
            case 2:
            default:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.north(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.NORTH).setValue(StairsBlock.HALF, Half.BOTTOM));
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.north(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.NORTH).setValue(StairsBlock.HALF, Half.TOP));
                    if (slab) {
                        this.setBlockAndNotifyAdequately(worldIn, pos.north(times + 1), SRPBlocks.ParasiteRubbleSlabHalf.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                    }
                }
                break;
            case 3:
                if (bottom) {
                    this.setBlockAndNotifyAdequately(worldIn, pos.east(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.EAST).setValue(StairsBlock.HALF, Half.BOTTOM));
                } else {
                    this.setBlockAndNotifyAdequately(worldIn, pos.east(times), SRPBlocks.ParasiteRubbleBoneStair.get().defaultBlockState().setValue(StairsBlock.FACING, Direction.EAST).setValue(StairsBlock.HALF, Half.TOP));
                    if (slab) {
                        this.setBlockAndNotifyAdequately(worldIn, pos.east(times + 1), SRPBlocks.ParasiteRubbleSlabHalf.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
                    }
                }
        }
    }
    private void placeTrunk(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteRubble.get().defaultBlockState());
    }
    private BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, int direction, int slabs, boolean stair) {
        int current = pos.getY();
        int atm = current;
        int times = 0;
        BlockPos newPos;
        for (newPos = pos; atm + in > current; ++times) {
            if (times % 2 == 0 && stair) {
                if (slabs > 20) {
                    this.placeStair(worldIn, newPos, direction, false, 2, false);
                    slabs -= 10;
                } else if (slabs > 10) {
                    slabs -= 10;
                    this.placeStair(worldIn, newPos, direction, false, 2, false);
                    this.placeStair(worldIn, newPos.above(), (direction + 2) % 4, true, -2, false);
                    this.placeStair(worldIn, newPos.above(), direction, false, 3, slabs > 5);
                } else {
                    this.placeStair(worldIn, newPos, direction, false, 2, slabs > 0);
                    --slabs;
                }
            }
            this.placeTrunk(worldIn, newPos);
            newPos = newPos.above();
            ++current;
        }
        return newPos;
    }
    private BlockPos directionToGrow(BlockPos atm, int choice, boolean reverse) {
        if (reverse) {
            switch (choice) {
                case 0:
                    atm = atm.south();
                    break;
                case 1:
                    atm = atm.west();
                    break;
                case 2:
                default:
                    atm = atm.north();
                    break;
                case 3:
                    atm = atm.east();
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
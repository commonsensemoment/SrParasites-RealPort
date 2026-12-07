package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockBase;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class WorldGenParasiteColonyBase extends WorldGenParasiteGenAbstract {
    protected int type;
    protected BlockState floor;
    protected BlockState tacle;
    protected BlockState wall;
    protected BlockState floorColony;

    public WorldGenParasiteColonyBase(boolean notify, int stage) {
        super(notify);
        this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
        this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
        this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
        this.floorColony = SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH);
        this.type = stage;
    }

    protected void placeBlock(World worldIn, BlockPos pos, BlockState state) {
        this.setBlockAndNotifyAdequately(worldIn, pos, state);
    }

    protected void placeVine(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
    }

    protected void placeReplacement(World worldIn, BlockPos pos, BlockState in) {
        this.setBlockAndNotifyAdequately(worldIn, pos, in);
    }

    protected BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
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

    protected BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, double extraChance, BlockState state) {
        int current = pos.getY();
        int atm = current;

        BlockPos newPos;
        for (newPos = pos; atm + in > current; ++current) {
            this.placeBlock(worldIn, newPos, state);
            newPos = newPos.below();
        }

        this.placeBlock(worldIn, newPos, state);
        return newPos;
    }

    protected BlockPos directionToGrow(BlockPos atm, int choice, boolean sideCurse) {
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

    protected void addVines(World worldIn, BlockPos position, Random rand, int longer) {
        if (worldIn.getBlockState(position).getBlock() == Blocks.AIR) {
            this.placeVine(worldIn, position);

            for (int chance = longer; worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR && worldIn.getBlockState(position.below(2)).getBlock() == Blocks.AIR; --chance) {
                if (rand.nextInt(chance) == 0) {
                    return;
                }

                position = position.below();
                this.placeVine(worldIn, position);
            }
        }
    }

    protected void replaceLayer(World worldIn, BlockPos position, int range, BlockState toReplace, BlockState in) {
        int xx = position.getX();
        int zz = position.getZ();
        int yy = position.getY();

        for (int x = xx - range; xx + range >= x; ++x) {
            for (int z = zz - range; zz + range >= z; ++z) {
                BlockPos neww = new BlockPos(x, yy, z);
                if (worldIn.getBlockState(neww) == toReplace) {
                    this.placeReplacement(worldIn, neww, in);
                }
            }
        }
    }

    protected void addFloor(World worldIn, BlockPos position, int range, boolean fill) {
        if (fill) {
            this.placeReplacement(worldIn, position, this.floorColony);
        }

        int offsetN = 2;

        for (BlockPos atm = position.north(); !(worldIn.getBlockState(atm).getBlock() instanceof BlockBase); offsetN += 2) {
            this.placeReplacement(worldIn, atm, this.floorColony);
            this.genFloorFloor(worldIn, atm.below(), 15, fill);
            this.placeReplacement(worldIn, atm.south(offsetN), this.floorColony);
            this.genFloorFloor(worldIn, atm.south(offsetN).below(), 15, fill);
            atm = atm.north();
        }

        for (BlockPos here = position.west(1); !(worldIn.getBlockState(here).getBlock() instanceof BlockBase); here = here.east()) {
            int offsetN2 = 2;

            for (BlockPos atm = here.north(); !(worldIn.getBlockState(atm).getBlock() instanceof BlockBase); offsetN2 += 2) {
                this.placeReplacement(worldIn, atm, this.floorColony);
                this.genFloorFloor(worldIn, atm.below(), 15, fill);
                this.placeReplacement(worldIn, atm.south(offsetN2), this.floorColony);
                this.genFloorFloor(worldIn, atm.south(offsetN2).below(), 15, fill);
                atm = atm.north();
            }

            this.placeReplacement(worldIn, here, this.floorColony);
            this.genFloorFloor(worldIn, here.below(), 15, fill);
        }

        for (BlockPos var9 = position.east(1); !(worldIn.getBlockState(var9).getBlock() instanceof BlockBase); var9 = var9.west()) {
            int offsetN3 = 2;

            for (BlockPos atm = var9.north(); !(worldIn.getBlockState(atm).getBlock() instanceof BlockBase); offsetN3 += 2) {
                this.placeReplacement(worldIn, atm, this.floorColony);
                this.genFloorFloor(worldIn, atm.below(), 15, fill);
                this.placeReplacement(worldIn, atm.south(offsetN3), this.floorColony);
                this.genFloorFloor(worldIn, atm.south(offsetN3).below(), 15, fill);
                atm = atm.north();
            }

            this.placeReplacement(worldIn, var9, this.floorColony);
            this.genFloorFloor(worldIn, var9.below(), 15, fill);
        }

        if (!fill) {
            this.addFloorSpace(worldIn, position);
        }
    }

    private void genFloorFloor(World worldIn, BlockPos position, int range, boolean fill) {
        if (fill) {
            for (BlockPos filler = position; (worldIn.getBlockState(filler).getBlock() == Blocks.AIR || worldIn.getBlockState(filler).getBlock() == SRPBlocks.ParasiteBush.get() || worldIn.getBlockState(filler).getBlock().is(BlockTags.LEAVES) || worldIn.getBlockState(filler).getBlock() instanceof BushBlock) && range > 0; --range) {
                this.placeReplacement(worldIn, filler, this.floor);
                filler = filler.below();
            }
        }
    }

    private void addFloorSpace(World worldIn, BlockPos position) {
        int xx = position.getX();
        int zz = position.getZ();
        int yy = position.getY();
        int range = 1;

        for (int x = xx - range; xx + range >= x; ++x) {
            for (int z = zz - range; zz + range >= z; ++z) {
                BlockPos neww = new BlockPos(x, yy, z);
                if (worldIn.getBlockState(neww) == this.floorColony) {
                    this.placeReplacement(worldIn, neww, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    protected void addMobSpawner(World worldIn, BlockPos position, int type, double chance) {
    }
}


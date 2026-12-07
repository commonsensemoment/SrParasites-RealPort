package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockColonyCore;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPFluids;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteColonyCore extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteColonyCore(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        int core = 1;
        switch (core) {
            case 1:
                this.placeDirt(worldIn, position.below());
                this.placeCore(worldIn, position, core);

                for (int i = 0; 3 >= i; ++i) {
                    BlockPos helper = this.directionToGrow(position, i, false);
                    if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                        this.placeTrunk(worldIn, helper.below());
                    }

                    this.placeTrunk(worldIn, helper);
                    BlockPos rootH = helper;

                    for (int o = 0; 2 > o; ++o) {
                        if (o == 0) {
                            helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                        } else {
                            helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                        }

                        if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                            this.placeTrunk(worldIn, helper.below());
                        }

                        this.placeTrunk(worldIn, helper);
                    }

                    helper = this.directionToGrow(rootH, i, false);
                    if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                        this.placeTrunk(worldIn, helper.below());
                    }

                    this.placeTrunk(worldIn, helper);
                    rootH = helper;

                    for (int o = 0; 2 > o; ++o) {
                        if (o == 0) {
                            helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                        } else {
                            helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                        }

                        if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                            this.placeTrunk(worldIn, helper.below());
                        }

                        this.placeTrunk(worldIn, helper);
                    }

                    helper = this.directionToGrow(rootH, i, false);
                    if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                        this.placeTrunk(worldIn, helper.below());
                    }

                    this.placeTrunk(worldIn, helper);
                }

                position = position.above();
                this.placeTrunk(worldIn, position);
                this.placePeri(worldIn, position);
                position = position.above();
                this.placeTrunk(worldIn, position);
            case 2:
            case 3:
            default:
                return true;
        }
    }

    private void placeTen(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER));
    }

    private void placeTrunk(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.COLONY));
    }

    private void placeCore(World worldIn, BlockPos pos, int stage) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ColonyHeart.get().defaultBlockState().setValue(BlockColonyCore.ACTIVE, stage));
    }

    private void placeDirt(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState());
    }

    private void placeLiquid(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPFluids.DEADBLOOD_BLOCK.get().defaultBlockState());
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
            this.placeTen(worldIn, newPos);
            newPos = newPos.below();
        }

        this.placeTen(worldIn, newPos);
        return newPos;
    }

    private void placePeri(World worldIn, BlockPos position) {
        for (int i = 0; 3 >= i; ++i) {
            BlockPos helper = this.directionToGrow(position, i, false);
            if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                this.placeTrunk(worldIn, helper.below());
            }

            this.placeTrunk(worldIn, helper);
            BlockPos rootH = helper;

            for (int o = 0; 2 > o; ++o) {
                if (o == 0) {
                    helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                } else {
                    helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                }

                if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                    this.placeTrunk(worldIn, helper.below());
                }

                this.placeTrunk(worldIn, helper);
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


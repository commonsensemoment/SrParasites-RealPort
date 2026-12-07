package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteColonyB3 extends WorldGenParasiteColonyBase {
    public WorldGenParasiteColonyB3(boolean notify, int stage) {
        super(notify, stage);
        this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
        this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
        this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        this.placeWallsTopOut(worldIn, position.below(3), 3, rand, 1, this.floorColony);
        this.addFloor(worldIn, position.below(1), 10, true);
        int ll1 = 9;
        BlockPos helper = this.placeWallsBottomS(worldIn, position, ll1, rand, this.wall, position.getY());
        int ll2 = 5;
        helper = this.placeWallsTopInS(worldIn, helper, ll2, true, rand, 12, this.wall);
        int hei = 12;
        helper = this.placeWallsBottom(worldIn, helper, hei, rand, this.wall, helper.getY());
        this.addFloor(worldIn, helper.below(hei), 10, false);
        int l1 = 3;
        helper = this.placeWallsTopIn(worldIn, helper, l1, true, rand, 35, this.wall);
        int l2 = 4;
        helper = this.placeWallsTopOut(worldIn, helper, l2, rand, 15, this.wall);
        int l3 = 3;
        helper = this.placeWallsTopIn(worldIn, helper, l3, false, rand, 40, this.wall);
        this.addFloor(worldIn, helper.below(l3 + l2 + l1), 10, false);
        if (rand.nextInt(5) == 0) {
        }

        this.placeBlock(worldIn, helper, this.floor);
        switch (this.type) {
            case 1:
            case 2:
            case 3:
            default:
                this.replaceLayer(worldIn, position.above(0), 10, this.wall, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
                this.replaceLayer(worldIn, position.above(hei - 1), 10, this.wall, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
                this.replaceLayer(worldIn, position.above(hei), 10, this.wall, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
                this.addFloor(worldIn, position.above(hei + 2), 10, false);
                this.replaceLayer(worldIn, position.above(hei + l1), 10, this.wall, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
                this.replaceLayer(worldIn, position.above(hei + l1 + l2 - 1), 10, this.wall, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE));
                return true;
        }
    }

    private BlockPos placeWallsBottom(World worldIn, BlockPos position, int loop, Random rand, BlockState state, int oY) {
        BlockPos currentP = position;

        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;

            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 4);
                BlockPos rootH = helper;

                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 2);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 2);
                        }

                        if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }

                        this.placeBlock(worldIn, helper, state);
                    }
                }

                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;

                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                            if (current == 5 && times != 1 && rand.nextInt(2) == 0) {
                                BlockPos var28 = this.directionToGrow(helper, i, false);
                                this.placeBlock(worldIn, var28, this.tacle);

                                while (!worldIn.getBlockState(var28.below()).isSolidRender(worldIn, var28.below()) && var28.below().getY() >= 1) {
                                    if (rand.nextInt(1) == 0) {
                                        var28 = this.directionToGrow(var28, i * 10, true);
                                    } else {
                                        var28 = this.directionToGrow(var28, i, false);
                                    }

                                    int llimit = oY > var28.getY() ? 5 : 2;
                                    int llimitO = oY > var28.getY() ? 4 : 0;
                                    var28 = this.placeColumn(worldIn, var28, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                }

                                this.placeBlock(worldIn, var28.below(), this.tacle);
                            }

                            if (current == loop - 2 && times != 1) {
                                BlockPos var30 = this.directionToGrow(helper, i, false);
                                if (worldIn.getBlockState(var30.below(5)).getBlock() == Blocks.AIR) {
                                    BlockPos var34 = this.directionToGrow(helper, i, false);
                                    this.placeBlock(worldIn, var34, this.tacle);

                                    while (!worldIn.getBlockState(var34.below()).isSolidRender(worldIn, var34.below()) && var34.below().getY() >= 1) {
                                        if (rand.nextInt(1) == 0) {
                                            var34 = this.directionToGrow(var34, i * 10, true);
                                        } else {
                                            var34 = this.directionToGrow(var34, i, false);
                                        }

                                        int llimit = oY > var34.getY() ? 5 : 2;
                                        int llimitO = oY > var34.getY() ? 4 : 0;
                                        var34 = this.placeColumn(worldIn, var34, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                    }

                                    this.placeBlock(worldIn, var34.below(), this.tacle);
                                }
                            }
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                            if (current == 5 && times != 1 && rand.nextInt(2) == 0) {
                                BlockPos atm = this.directionToGrow(helper, i, false);
                                this.placeBlock(worldIn, atm, this.tacle);

                                while (!worldIn.getBlockState(atm.below()).isSolidRender(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    if (rand.nextInt(1) == 0) {
                                        atm = this.directionToGrow(atm, i * 10 + 1, true);
                                    } else {
                                        atm = this.directionToGrow(atm, i, false);
                                    }

                                    int llimit = oY > atm.getY() ? 5 : 2;
                                    int llimitO = oY > atm.getY() ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                }

                                this.placeBlock(worldIn, atm.below(), this.tacle);
                            }

                            if (current == loop - 2 && times != 1) {
                                BlockPos var27 = this.directionToGrow(helper, i, false);
                                if (worldIn.getBlockState(var27.below(5)).getBlock() == Blocks.AIR) {
                                    BlockPos atm = this.directionToGrow(helper, i, false);
                                    this.placeBlock(worldIn, atm, this.tacle);

                                    while (!worldIn.getBlockState(atm.below()).isSolidRender(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                        if (rand.nextInt(1) == 0) {
                                            atm = this.directionToGrow(atm, i * 10 + 1, true);
                                        } else {
                                            atm = this.directionToGrow(atm, i, false);
                                        }

                                        int llimit = oY > atm.getY() ? 5 : 2;
                                        int llimitO = oY > atm.getY() ? 4 : 0;
                                        atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                    }
                                    this.placeBlock(worldIn, atm.below(), this.tacle);
                                }
                            }
                        }
                        if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                    this.placeBlock(worldIn, helper.below(), state);
                }
                this.placeBlock(worldIn, helper, state);
            }
            ++current;
        }
        return currentP;
    }
    private BlockPos placeWallsTopIn(World worldIn, BlockPos position, int loop, boolean vine, Random rand, int longer, BlockState state) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 5);
                BlockPos rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 4);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 4);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (vine && current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 2);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 2);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (vine && current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (vine && current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, helper, state);
                if (vine && current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, helper.below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
    private BlockPos placeWallsTopOut(World worldIn, BlockPos position, int loop, Random rand, int longer, BlockState state) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 6);
                BlockPos rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 4);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 4);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 2);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 2);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, helper, state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, helper.below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
    private void addEntrance(World worldIn, BlockPos position, Random rand, BlockState state) {
        int chance = 1;
        for (int i = 0; 3 >= i; ++i) {
            if (rand.nextInt(chance) == 0) {
                BlockPos helper2 = this.getDirectionRoot(position, i, 5);
                BlockPos root = helper2;
                for (int door = 0; 5 > door; ++door) {
                    worldIn.setBlockAndUpdate(this.getDirectionRoot(helper2.above(door), i, 1), Blocks.AIR.defaultBlockState());
                    if (door == 4) {
                        this.addVines(worldIn, this.getDirectionRoot(helper2.above(door), i, 1), rand, rand.nextInt(4) + 2);
                    }
                    if (door == 4) {
                        BlockPos atmd = this.getDirectionRoot(helper2.above(door), i, 1);
                        for (int o = 0; 2 > o; ++o) {
                            if (o == 0) {
                                helper2 = this.getDirectionRoot(atmd, (i + 1) % 4, 1);
                            } else {
                                helper2 = this.getDirectionRoot(atmd, (i + 3) % 4, 1);
                            }
                            this.placeBlock(worldIn, helper2, state);
                            this.addVines(worldIn, helper2.below(), rand, rand.nextInt(4) + 2);
                        }
                    }
                }
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper2 = this.getDirectionRoot(root, (i + 1) % 4, times);
                        } else {
                            helper2 = this.getDirectionRoot(root, (i + 3) % 4, times);
                        }
                        if (times == 2) {
                            helper2 = this.getDirectionRoot(helper2, i, 1);
                            this.placeColumn(worldIn, helper2.above(3), 3, rand, 0.0D, this.wall);
                            helper2 = this.getDirectionRoot(helper2, i, 1);
                            this.placeBlock(worldIn, helper2, state);
                            for (int door = 0; 1 > door; ++door) {
                                if (o == 0) {
                                    helper2 = this.getDirectionRoot(root, (i + 1) % 4, 3);
                                } else {
                                    helper2 = this.getDirectionRoot(root, (i + 3) % 4, 3);
                                }
                                this.placeBlock(worldIn, helper2, state);
                                helper2 = this.getDirectionRoot(helper2, i, 1);
                                this.placeBlock(worldIn, helper2, state);
                            }
                        } else {
                            for (int door = 0; 4 > door; ++door) {
                                worldIn.setBlockAndUpdate(helper2.above(door), Blocks.AIR.defaultBlockState());
                            }
                        }
                    }
                }
                chance += 2 + i;
            }
        }
    }
    private BlockPos placeWallsBottomS(World worldIn, BlockPos position, int loop, Random rand, BlockState state, int oY) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 2);
                BlockPos rootH = helper;
                for (int o = 0; 1 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 1);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                        }
                        if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                            if (current == 2 && rand.nextInt(2) == 0) {
                                BlockPos var28 = this.directionToGrow(helper, i, false);
                                this.placeBlock(worldIn, var28, this.tacle);
                                while (!worldIn.getBlockState(var28.below()).isSolidRender(worldIn, var28.below()) && var28.below().getY() >= 1) {
                                    if (rand.nextInt(1) == 0) {
                                        var28 = this.directionToGrow(var28, i * 10, true);
                                    } else {
                                        var28 = this.directionToGrow(var28, i, false);
                                    }
                                    int llimit = oY > var28.getY() ? 5 : 2;
                                    int llimitO = oY > var28.getY() ? 4 : 0;
                                    var28 = this.placeColumn(worldIn, var28, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                }
                                this.placeBlock(worldIn, var28.below(), this.tacle);
                            }
                            if (current == loop - 3) {
                                BlockPos var30 = this.directionToGrow(helper, i, false);
                                if (worldIn.getBlockState(var30.below(4)).getBlock() == Blocks.AIR) {
                                    BlockPos var34 = this.directionToGrow(helper, i, false);
                                    this.placeBlock(worldIn, var34, this.tacle);
                                    while (!worldIn.getBlockState(var34.below()).isSolidRender(worldIn, var34.below()) && var34.below().getY() >= 1) {
                                        if (rand.nextInt(1) == 0) {
                                            var34 = this.directionToGrow(var34, i * 10, true);
                                        } else {
                                            var34 = this.directionToGrow(var34, i, false);
                                        }
                                        int llimit = oY > var34.getY() ? 5 : 2;
                                        int llimitO = oY > var34.getY() ? 4 : 0;
                                        var34 = this.placeColumn(worldIn, var34, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                    }
                                    this.placeBlock(worldIn, var34.below(), this.tacle);
                                }
                            }
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                            if (current == 5 && times != 1 && rand.nextInt(2) == 0) {
                                BlockPos atm = this.directionToGrow(helper, i, false);
                                this.placeBlock(worldIn, atm, this.tacle);
                                while (!worldIn.getBlockState(atm.below()).isSolidRender(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    if (rand.nextInt(1) == 0) {
                                        atm = this.directionToGrow(atm, i * 10 + 1, true);
                                    } else {
                                        atm = this.directionToGrow(atm, i, false);
                                    }
                                    int llimit = oY > atm.getY() ? 5 : 2;
                                    int llimitO = oY > atm.getY() ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                }
                                this.placeBlock(worldIn, atm.below(), this.tacle);
                            }
                            if (current == loop - 2 && times != 1) {
                                BlockPos var27 = this.directionToGrow(helper, i, false);
                                if (worldIn.getBlockState(var27.below(5)).getBlock() == Blocks.AIR) {
                                    BlockPos atm = this.directionToGrow(helper, i, false);
                                    this.placeBlock(worldIn, atm, this.tacle);
                                    while (!worldIn.getBlockState(atm.below()).isSolidRender(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                        if (rand.nextInt(1) == 0) {
                                            atm = this.directionToGrow(atm, i * 10 + 1, true);
                                        } else {
                                            atm = this.directionToGrow(atm, i, false);
                                        }
                                        int llimit = oY > atm.getY() ? 5 : 2;
                                        int llimitO = oY > atm.getY() ? 4 : 0;
                                        atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                    }
                                    this.placeBlock(worldIn, atm.below(), this.tacle);
                                }
                            }
                        }
                        if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                            this.placeBlock(worldIn, helper.below(), state);
                        }
                        this.placeBlock(worldIn, helper, state);
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 0);
                if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                    this.placeBlock(worldIn, helper.below(), state);
                }
                this.placeBlock(worldIn, helper, state);
            }
            ++current;
        }
        return currentP;
    }
    private BlockPos placeWallsTopInS(World worldIn, BlockPos position, int loop, boolean vine, Random rand, int longer, BlockState state) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 3);
                BlockPos rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 1);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (vine && current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 1);
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times);
                        }
                        this.placeBlock(worldIn, helper, state);
                        if (vine && current == 0 && rand.nextBoolean()) {
                            this.addVines(worldIn, helper.below(), rand, longer);
                        }
                    }
                }
                helper = this.getDirectionRoot(rootH, i, 0);
                this.placeBlock(worldIn, helper, state);
                if (vine && current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, helper.below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
}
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

   public boolean generate(World worldIn, Random rand, BlockPos posss) {
      this.replaceCircleGround(worldIn, posss.below(), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(2), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(3), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      int missing = 40;
      this.generateSphere(worldIn, posss, 4, 3, rand, false, 6, false, 2, 1, 5, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL), SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), Blocks.AIR.defaultBlockState(), missing);
      posss = posss.above(12);
      int radius = 8;
      double theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      int height = 20;
      int xx = 1;
      int zz = 2;
      int tic = 1;
      int cool = 1;
      int changeX = 0;
      int changeZ = 0;

      for(int i = 0; i < height; ++i) {
         --changeX;
         --changeZ;
         if (worldIn.random.nextInt(2) == 0 && changeX <= 0) {
            if (worldIn.random.nextInt(2) == 0) {
               xx = Math.min(3, xx + 1);
               zz = Math.min(2, zz + 1);
            } else {
               xx = Math.max(1, xx - 1);
               zz = Math.max(1, zz - 1);
            }

            changeX = cool;
         }

         this.generateCircle(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, xx, zz, 1, 20000, 6);
         int hx = xx - tic;
         int hz = zz - tic;
         this.generateCircle(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss, hx, hz, 1, 20000, 6);
         posss = posss.above(1);
      }

      this.generateSphere(worldIn, posss, 3, 3, rand, false, 3, false, 2, 1, 5, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL), SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), Blocks.AIR.defaultBlockState(), missing);
      posss = posss.above(10);
      if (rand.nextBoolean()) {
         this.addEntrance(worldIn, rand, posss, 5);
         return true;
      } else {
         radius = 4;
         theta = rand.nextDouble() * (double)2.0F * Math.PI;
         posss = this.getCirclePoint(posss, radius, theta);
         height = 15;
         xx = 1;
         zz = 1;
         tic = 1;
         cool = 1;
         changeX = 0;
         changeZ = 0;

         for(int i = 0; i < height; ++i) {
            --changeX;
            --changeZ;
            if (worldIn.random.nextInt(2) == 0 && changeX <= 0) {
               if (worldIn.random.nextInt(2) == 0) {
                  xx = Math.min(2, xx + 1);
                  zz = Math.min(1, zz + 1);
               } else {
                  xx = Math.max(1, xx - 1);
                  zz = Math.max(1, zz - 1);
               }

               changeX = cool;
            }

            this.generateCircle(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, xx, zz, 1, 20000, 6);
            int hx = xx - tic;
            int hz = zz - tic;
            this.generateCircle(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss, hx, hz, 1, 20000, 6);
            posss = posss.above(1);
         }

         this.generateSphere(worldIn, posss, 3, 3, rand, false, 3, false, 2, 1, 5, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL), SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), Blocks.AIR.defaultBlockState(), missing);
         this.addEntrance(worldIn, rand, posss, 5);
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
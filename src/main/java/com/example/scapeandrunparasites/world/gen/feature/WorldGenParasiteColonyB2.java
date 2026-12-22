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

public class WorldGenParasiteColonyB2 extends WorldGenParasiteColonyBase {
    public WorldGenParasiteColonyB2(boolean notify, int stage) {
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
      int height = 22 + rand.nextInt(10);
      int kil = 3;
      int sec = 2;
      double spa = (double)(height / sec);
      this.generateDNAHelix(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, (double)kil, sec, spa);
      this.generateDNAHelix(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.SACKFLESH), worldIn, worldIn.random, posss.above(1), (double)kil, sec, spa);
      this.generateDNAHelix(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE), worldIn, worldIn.random, posss.above(2), (double)kil, sec, spa);
      --kil;
      this.generateDNAHelix(Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss.above(3), (double)kil, sec, spa);
      kil += 2;
      sec = 2;
      this.generateDNAHelix(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER), worldIn, worldIn.random, posss, (double)kil, sec, spa);
      posss = posss.above(height);
      if (rand.nextBoolean()) {
         return true;
      } else {
         this.generateSphere(worldIn, posss, 4, 3, rand, rand.nextInt(20) == 0, 4, true, 1, 3, 2, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER), Blocks.AIR.defaultBlockState(), missing);
         return true;
      }
   }

    private BlockPos placeWallsOne(World worldIn, BlockPos position, int loop, Random rand, int longer, BlockState state, int oY) {
        BlockPos currentP = position;

        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;

            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 1);
                BlockPos rootH = helper;

                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 1);
                            if (times == 2 && current == 0) {
                                BlockPos atm = helper.below();
                                this.placeBlock(worldIn, atm, state);

                                while (!worldIn.getBlockState(atm.below()).isSolidRender(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = this.getDirectionRoot(atm, (i + 4) % 4, 1);
                                    atm = this.getDirectionRoot(atm, (i + 3) % 4, 1);
                                    int llimit = oY > atm.getY() ? 5 : 2;
                                    int llimitO = oY > atm.getY() ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                }
                            }
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
                            if (times == 2 && current == 0) {
                                BlockPos atm = helper.below();
                                this.placeBlock(worldIn, atm, state);

                                while (!worldIn.getBlockState(atm.below()).isSolidRender(worldIn, atm.below()) && atm.below().getY() >= 1) {
                                    atm = this.getDirectionRoot(atm, (i + 4) % 4, 1);
                                    atm = this.getDirectionRoot(atm, (i + 1) % 4, 1);
                                    int llimit = oY > atm.getY() ? 5 : 2;
                                    int llimitO = oY > atm.getY() ? 4 : 0;
                                    atm = this.placeColumn(worldIn, atm, rand.nextInt(llimit) + 2 + llimitO, rand, 0.0D, this.tacle);
                                }
                            }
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
                this.placeBlock(worldIn, this.getDirectionRoot(helper, i, 1), state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, this.getDirectionRoot(helper, i, 1).below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
    private BlockPos placeWallsTwo(World worldIn, BlockPos position, int loop, Random rand, int longer, BlockState state) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 2);
                BlockPos rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 1);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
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
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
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
                this.placeBlock(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1), state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1).below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
    private BlockPos placeWallsThree(World worldIn, BlockPos position, int loop, Random rand, int longer, BlockState state) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 2);
                BlockPos rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 2 >= times; ++times) {
                        if (o == 0) {
                            helper = this.getDirectionRoot(rootH, (i + 1) % 4, times + 1);
                        } else {
                            helper = this.getDirectionRoot(rootH, (i + 3) % 4, times + 1);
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
                    for (int times = 1; 3 >= times; ++times) {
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
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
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
                this.placeBlock(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1), state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, this.getDirectionRoot(helper, (i + 2) % 4, 1).below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
    private BlockPos placeWallsFour(World worldIn, BlockPos position, int loop, Random rand, int longer, BlockState state) {
        BlockPos currentP = position;
        for (int current = 0; loop > current; currentP = currentP.above()) {
            BlockPos helpRoot = currentP;
            for (int i = 0; 3 >= i; ++i) {
                BlockPos helper = this.getDirectionRoot(helpRoot, i, 4);
                BlockPos rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 3 >= times; ++times) {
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
                rootH = helper;
                for (int o = 0; 2 > o; ++o) {
                    for (int times = 1; 1 >= times; ++times) {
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
                this.getDirectionRoot(rootH, i, 1);
                this.placeBlock(worldIn, rootH, state);
                if (current == 0 && rand.nextBoolean()) {
                    this.addVines(worldIn, rootH.below(), rand, longer);
                }
            }
            ++current;
        }
        return currentP;
    }
}
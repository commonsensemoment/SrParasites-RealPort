package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockColonyCore;
import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPFluids;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteColonyCore extends WorldGenParasiteColonyBase {

    @Override
   public boolean generate(World worldIn, Random rand, BlockPos posss) {
      this.replaceCircleGround(worldIn, posss.below(), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(2), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(3), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      int missing = 40;
      posss = posss.below(7);
      int height = 12 + rand.nextInt(3);
      int xx = 2;
      int zz = 2;
      int tic = 6;
      int cool = 3;
      int changeX = 0;
      int changeZ = 0;

      for(int i = 0; i < height; ++i) {
         --changeX;
         --changeZ;
         if (worldIn.random.nextInt(2) == 0 && changeX <= 0) {
            if (worldIn.random.nextInt(3) == 0) {
               xx = Math.min(8, xx + 2);
               zz = Math.min(8, zz + 2);
            } else {
               xx = Math.max(5, xx - 1);
               zz = Math.max(5, zz - 1);

                    }

            changeX = cool;
         }

         this.generateCircle(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, xx, zz, 1, 20000, 6);
         int hx = xx - tic;
         int hz = zz - tic;
         this.generateCircle(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss, hx, hz, 1, 20000, 6);
         posss = posss.above(1);
      }

      int bonusH = rand.nextInt(5);
      height = 10 + rand.nextInt(5);
      int kil = 3;
      int sec = 2;
      double spa = (double)(height / sec);
      posss = posss.below(3);
      this.generateDNAHelix(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, (double)kil, sec, spa);
      this.generateDNAHelix(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.SACKFLESH), worldIn, worldIn.random, posss.above(1), (double)kil, sec, spa);
      this.generateDNAHelix(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE), worldIn, worldIn.random, posss.above(2), (double)kil, sec, spa);
      --kil;
      this.generateDNAHelix(Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss.above(3), (double)kil, sec, spa);
      kil += 2;
      sec = 2;
      this.generateDNAHelix(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER), worldIn, worldIn.random, posss, (double)kil, sec, spa);
      posss = posss.above(height);
      this.generateSphere(worldIn, posss, 8, 6, rand, false, 6, false, 2, 1, 5, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.AIR.defaultBlockState(), missing);
      posss = posss.above(22);
      int radius = 7;
      double theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      height = 7;
      xx = 1;
      zz = 2;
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
      radius = 7;
      theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      height = 27;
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

         this.generateCircle(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, xx, zz, 1, 20000, 6);
         int hx = xx - tic;
         int hz = zz - tic;
         this.generateCircle(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss, hx, hz, 1, 20000, 6);
         posss = posss.above(1);
      }

      this.generateSphere(worldIn, posss, 3, 3, rand, false, 3, false, 2, 1, 5, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL), SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), Blocks.AIR.defaultBlockState(), missing);
      radius = 13;
      theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      height = 10;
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
      posss = posss.above(7);
      radius = 2;
      height = 8;
      xx = 1;
      zz = 2;
      tic = 1;
      cool = 1;
      changeX = 0;
      changeZ = 0;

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
         this.placeCore(worldIn, posss, 1);
         return true;
      } else {
         radius = 4;
         theta = rand.nextDouble() * (double)2.0F * Math.PI;
         posss = this.getCirclePoint(posss, radius, theta);
         height = 7;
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
         this.placeCore(worldIn, posss, 1);
                return true;
        }
    }

    private void placeCore(World worldIn, BlockPos pos, int stage) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ColonyHeart.get().defaultBlockState().setValue(BlockColonyCore.ACTIVE, stage));
    }

    private void placeLiquid(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPFluids.DEADBLOOD_BLOCK.get().defaultBlockState());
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
   public WorldGenParasiteColonyCore(boolean notify, int stage) {
      super(notify, stage);
      this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
      this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
      this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
   }
}


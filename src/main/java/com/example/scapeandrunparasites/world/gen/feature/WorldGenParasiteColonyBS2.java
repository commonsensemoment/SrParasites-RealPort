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

public class WorldGenParasiteColonyBS2 extends WorldGenParasiteColonyBase {
   private BlockState floor;
   private BlockState tacle;
   private BlockState wall;

   public WorldGenParasiteColonyBS2(boolean notify, int stage) {
      super(notify, stage);
      this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
      this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
      this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
   }

   public boolean generate(World worldIn, Random rand, BlockPos posss) {
      this.replaceCircleGround(worldIn, posss.below(), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(2), 8, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(3), 8, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      int missing = 40;
      int radius = 7;
      double theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      int height = 28;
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
      height = 47;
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
      radius = 2;
      theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      height = 17;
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
      return true;
   }
}

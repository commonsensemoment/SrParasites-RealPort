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

public class WorldGenParasiteColonyBS4 extends WorldGenParasiteColonyBase {
   private BlockState floor;
   private BlockState tacle;
   private BlockState wall;

   public WorldGenParasiteColonyBS4(boolean notify, int stage) {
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
      int height = 22 + rand.nextInt(3);
      int xx = 2;
      int zz = 2;
      int tic = 2;
      int cool = 3;
      int changeX = 0;
      int changeZ = 0;

      for(int i = 0; i < height; ++i) {
         --changeX;
         --changeZ;
         if (worldIn.random.nextInt(2) == 0 && changeX <= 0) {
            if (worldIn.random.nextInt(3) == 0) {
               xx = Math.min(9, xx + 2);
               zz = Math.min(9, zz + 2);
            } else {
               xx = Math.max(3, xx - 1);
               zz = Math.max(3, zz - 1);
            }

            changeX = cool;
         }

         this.generateCircle(SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BONE), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss, xx, zz, 1, 20000, 6);
         int hx = xx - tic;
         int hz = zz - tic;
         this.generateCircle(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss, hx, hz, 1, 20000, 6);
         posss = posss.above(1);
      }

      int bonusH = rand.nextInt(5);
      posss = posss.above(18 + bonusH - zz / 2 * 2);
      if (rand.nextBoolean()) {
         this.generateSphere(worldIn, posss, zz + 1, 2, rand, false, 1, false, 1, 1, 5, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), Blocks.AIR.defaultBlockState(), missing);
      }

      this.generateDNAHelix(Blocks.BONE_BLOCK.defaultBlockState(), worldIn, worldIn.random, posss.below(3), (double)(zz - 2), 2, (double)(11 + bonusH));
      return true;
   }
}

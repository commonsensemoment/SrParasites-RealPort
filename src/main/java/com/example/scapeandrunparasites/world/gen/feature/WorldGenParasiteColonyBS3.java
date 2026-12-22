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

public class WorldGenParasiteColonyBS3 extends WorldGenParasiteColonyBase {
   private BlockState floor;
   private BlockState tacle;
   private BlockState wall;

   public WorldGenParasiteColonyBS3(boolean notify, int stage) {
      super(notify, stage);
      this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
      this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
      this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
   }

   public boolean generate(World worldIn, Random rand, BlockPos posss) {
      BlockPos enter = posss;
      this.replaceCircleGround(worldIn, posss.below(), 12, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(2), 8, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      this.replaceCircleGround(worldIn, posss.below(3), 8, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.RED));
      int radius = 3;
      double theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(posss, radius, theta);
      int missing = 40;
      this.generateSphere(worldIn, posss, 2, 10, rand, false, 3, false, 2, 1, 2, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL), SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), Blocks.AIR.defaultBlockState(), missing);
      radius = 6;
      theta = rand.nextDouble() * (double)2.0F * Math.PI;
      posss = this.getCirclePoint(enter, radius, theta);
      this.generateSphere(worldIn, posss, 2, 10, rand, false, 3, false, 4, 2, 4, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL), SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), Blocks.AIR.defaultBlockState(), missing);
      return true;
   }
}

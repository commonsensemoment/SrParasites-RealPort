package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteNexusProtection3 extends WorldGenParasiteColonyBase {
   public WorldGenParasiteNexusProtection3(boolean notify, int stage) {
      super(notify, stage);
      this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
      this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
      this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
   }

   public boolean generate(World worldIn, Random rand, BlockPos posss) {
      int radius = 8;
      int steps = 64;
      BlockState pillarBlock = SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FUNGUS);
      BlockState pillarBlock2 = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);

      for(BlockPos pos : this.getCirclePoints(posss, radius, steps)) {
         int min = 1;
         int max = 5;
         this.generatePillar(worldIn, pos, worldIn.random.nextInt(max - min + 1) + min, pillarBlock, pillarBlock2);
      }

      pillarBlock = SRPBlocks.ParasiteFog.get().defaultBlockState();

      while(radius > 0) {
         --radius;

         for(BlockPos pos : this.getCirclePoints(posss, radius, steps)) {
            int min = 7;
            int max = 14;
            this.generatePillar(worldIn, pos, worldIn.random.nextInt(max - min + 1) + min, pillarBlock, pillarBlock);
         }
      }

      this.generateCircle(SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER), SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), worldIn, worldIn.random, posss.below(5), 8, 8, 5, 2, 0);
      this.generateCircle(SRPBlocks.ParasiteFog.get().defaultBlockState(), SRPBlocks.ParasiteFog.get().defaultBlockState(), worldIn, worldIn.random, posss.below(5), 4, 4, 5, 20000000, 0);
      this.replaceCircleGround(worldIn, posss.below(), 8, pillarBlock2);
      return true;
   }
}

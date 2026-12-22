package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.world.gen.WorldGenCustomStructures;
import com.example.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteNexusProtection2 extends WorldGenParasiteColonyBase {
   public WorldGenParasiteNexusProtection2(boolean notify, int stage) {
      super(notify, stage);
      this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
      this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
      this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
   }

   public boolean generate(World worldIn, Random rand, BlockPos posss) {
      int radius = 6;
      int height = 5;
      BlockState pillarBlock = Blocks.STONE.defaultBlockState();
      this.generateRandomPillar(worldIn, posss.below(1), radius, height, pillarBlock);
      radius = 9;
      height = 9;
      pillarBlock = Blocks.STONE.defaultBlockState();
      this.generateRandomPillar(worldIn, posss.below(1), radius, height, pillarBlock);
      return true;
   }

   public void generateRandomPillar(World worldIn, BlockPos center, int radius, int height, BlockState blockState) {
      Random rand = new Random();
      double theta = rand.nextDouble() * (double)2.0F * Math.PI;
      BlockPos basePos = this.getCirclePoint(center, radius, theta);
      basePos = ParasiteEventEntity.getFloor(worldIn, basePos, 7);
      if (basePos != null) {
         String out;
         basePos = basePos.below();
         out = "beckon_";
         int outt = worldIn.random.nextInt(4) + 2;
         out = out + outt + "x" + outt;
         label27:
         switch (outt) {
            case 2:
               out = out + "_1";
               break;
            case 3:
               switch (worldIn.random.nextInt(5) + 1) {
                  case 1:
                     out = out + "_1";
                     break label27;
                  case 2:
                     out = out + "_2";
                     break label27;
                  case 3:
                     out = out + "_3";
                     break label27;
                  case 4:
                     out = out + "_4";
                     break label27;
                  case 5:
                     out = out + "_5";
                  default:
                     break label27;
               }
            case 4:
               switch (worldIn.random.nextInt(2) + 1) {
                  case 1:
                     out = out + "_1";
                     break label27;
                  case 2:
                     out = out + "_2";
                  default:
                     break label27;
               }
            case 5:
               out = out + "_1";
         }

         System.out.println("ds aa222 " + out);
         WorldGenCustomStructures.generateInPosition(new WorldGenStructure(out), rand, worldIn, basePos, 0, 0, 0);
      }
   }
}

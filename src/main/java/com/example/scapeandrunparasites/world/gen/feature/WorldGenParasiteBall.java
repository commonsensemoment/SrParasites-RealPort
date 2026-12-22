package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.world.gen.WorldGenCustomStructures;
import com.example.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteBall extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteBall(boolean notify) {
        super(notify);
    }

   public boolean generate(World worldIn, Random rand, BlockPos position) {
      int i = 12;
      boolean flag = true;
      if (worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR) {
         return false;
      } else if (position.getY() >= 1 && position.getY() + i + 1 <= worldIn.getMaxBuildHeight()) {
         for(int j = position.getY(); j <= position.getY() + 1 + i; ++j) {
            int k = 4;
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

            for(int l = position.getX() - k; l <= position.getX() + k && flag; ++l) {
               for(int i1 = position.getZ() - k; i1 <= position.getZ() + k && flag; ++i1) {
                  if (j >= 0 && j < worldIn.getMaxBuildHeight()) {
                     if (!this.isReplaceable(worldIn, blockpos$mutableblockpos.set(l, j, i1))) {
                        flag = false;
                     }
                  } else {
                     flag = false;
                  }
               }
            }
         }

         if (!flag) {
            return false;
         } else {
            int extra = rand.nextInt(4);
            BlockPos current = position.above(2 + extra);
            WorldGenCustomStructures.generateInPosition(new WorldGenStructure("ball"), new Random(), worldIn, current, 3, 0, 3);
            BlockPos center = new BlockPos(position.getX(), position.getY(), position.getZ());
            boolean skip = true;

            for(int z = 1; z <= 4; ++z) {
               if (rand.nextDouble() <= (double)0.5F && skip) {
                  skip = false;
               } else {
                  BlockPos root = center.above(3 + extra);
                  root = this.getDirectionRoot(root, z, 3);
                  this.placeThin(worldIn, root);
                  root = root.below();
                  this.placeThin(worldIn, root);
                  root = this.getDirectionRoot(root, z, 1);
                  this.placeThin(worldIn, root);

                  while(!worldIn.getBlockState(root.below()).isSolidRender()) {
                     root = root.below();
                     this.placeThin(worldIn, root);
                  }

                  for(int j = 1; j <= 4; ++j) {
                     BlockPos roots = this.getDirectionRoot(root, j, 1);
                     if (!worldIn.getBlockState(roots).isSolidRender()) {
                        this.placeThin(worldIn, roots);
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

    private void placeThin(World worldIn, BlockPos pos) {
        if (worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
            this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteThin.get().defaultBlockState());
        } else {
            this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE));
        }
    }

    private BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 1:
                return center.south(times);
            case 2:
                return center.west(times);
            case 3:
                return center.north(times);
            default:
                return center.east(times);
        }
    }
}


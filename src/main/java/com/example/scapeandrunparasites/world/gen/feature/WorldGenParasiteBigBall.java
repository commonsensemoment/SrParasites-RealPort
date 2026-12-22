package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.world.gen.WorldGenCustomStructures;
import com.example.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteBigBall extends WorldGenParasiteGenAbstract {
    public WorldGenParasiteBigBall(boolean notify) {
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
            int extra = rand.nextInt(6) + 2;
            BlockPos current = position.above(9 + extra);
            WorldGenCustomStructures.generateInPosition(new WorldGenStructure("ballbig"), new Random(), worldIn, current, 6, 0, 6);
            BlockPos center = new BlockPos(position.getX(), position.getY(), position.getZ());
            boolean skip = true;

            for(int z = 0; z <= 3; ++z) {
               if (rand.nextDouble() <= 0.15 && skip) {
                  skip = false;
               } else {
                  BlockPos root = center.above(12 + extra);
                  root = this.getDirectionRoot(root, z, 4);
                  root = this.placeColumn(worldIn, root, 3, rand, (double)0.0F);
                  int direction = rand.nextInt(4);
                  boolean glag = true;

                  for(boolean side = false; glag; direction = rand.nextInt(4)) {
                     int grow = rand.nextInt(4) + 2;
                     root = this.directionToGrow(root.below(), direction, side);
                     if (rand.nextDouble() <= 0.2) {
                        BlockPos atm = this.directionToGrow(root, direction, !side);
                        this.placeColumn(worldIn, this.directionToGrow(atm, direction, !side), grow, rand, (double)0.0F);
                     }

                     BlockPos var25 = this.placeColumn(worldIn, root, grow, rand, (double)0.0F);
                     BlockPos var26 = this.directionToGrow(var25.below(), direction, !side);
                     root = this.placeColumn(worldIn, var26, rand.nextInt(2) + 2, rand, (double)0.0F);
                     side = !side;
                     glag = worldIn.getBlockState(root).isSolidRender();
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

    private void placeTrunk(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.TREE));
    }

    private BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 0:
                return center.south(times);
            case 1:
                return center.west(times);
            case 2:
            default:
                return center.north(times);
            case 3:
                return center.east(times);
        }
    }

    private BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, double extraChance) {
        --in;
        int current = pos.getY();
        int atm = current;

        BlockPos newPos;
        for (newPos = pos; current > atm - in; --current) {
            this.placeTrunk(worldIn, newPos);
            newPos = newPos.below();
        }

        this.placeTrunk(worldIn, newPos);
        return newPos;
    }

    private BlockPos directionToGrow(BlockPos atm, int choice, boolean reverse) {
        if (reverse) {
            switch (choice) {
                case 0:
                    atm = atm.south();
                    break;
                case 1:
                    atm = atm.west();
                    break;
                case 2:
                default:
                    atm = atm.north();
                    break;
                case 3:
                    atm = atm.east();
            }
            return atm;
        } else {
            switch (choice) {
                case 0:
                    atm = atm.north();
                    break;
                case 1:
                    atm = atm.east();
                    break;
                case 2:
                default:
                    atm = atm.south();
                    break;
                case 3:
                    atm = atm.west();
            }
            return atm;
        }
    }
}


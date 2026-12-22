package com.example.scapeandrunparasites.block;

import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockDiseasedSponge extends BlockBase {
   public BlockDiseasedSponge() {
      super(Material.field_151583_m, "diseased_sponge", 0.6F, true, false);
      this.sound(SoundType.GRASS);
   }

   public void onPlace(BlockState state, World world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
      super.createBlockStateDefinition(state, world, pos, blockIn, fromPos);
   }

   public static boolean absorbDeadBlood(World world, BlockPos origin, Block deadBlood) {
      if (deadBlood != null && deadBlood != Blocks.AIR) {
         int removed = 0;
         Queue<Node> q = new ArrayDeque();
         q.add(new Node(origin, 0));

         while(!q.isEmpty() && removed < 64) {
            Node n = (Node)q.poll();

            for(Direction f : Direction.values()) {
               BlockPos p = n.pos.getCollisionShape(f);
               BlockState st = world.getBlockState(p);
               if (st.getBlock() == deadBlood) {
                  world.removeBlock(p);
                  ++removed;
                  if (n.depth < 6) {
                     q.add(new Node(p, n.depth + 1));
                  }
               }
            }
         }

         return removed > 0;
      } else {
         return false;
      }
   }

   private static class Node {
      final BlockPos pos;
      final int depth;

      Node(BlockPos pos, int depth) {
         this.pos = pos;
         this.depth = depth;
      }
   }
}

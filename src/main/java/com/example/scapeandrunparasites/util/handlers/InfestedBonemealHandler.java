package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.block.BlockParasiteSapling;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class InfestedBonemealHandler {
   @SubscribeEvent
   public void onBonemeal(BonemealEvent e) {
      if (e.getStack() != null && e.getStack().getItem() == SRPItems.infestedbonemeal.get()) {
         World world = e.getWorld();
         BlockPos pos = e.getPos();
         Random rand = world.random;
         BlockState state = e.getBlock();
         Block block = state.getBlock();
         if (block == SRPBlocks.ParasiteSapling.get()) {
            if (block instanceof BlockParasiteSapling) {
               BlockParasiteSapling sap = (BlockParasiteSapling)block;
               BlockParasiteSapling.EnumType type = (BlockParasiteSapling.EnumType)state.getValue(BlockParasiteSapling.VARIANT);
               boolean growable = type == BlockParasiteSapling.EnumType.CONSUMED || type == BlockParasiteSapling.EnumType.DEADHEAD || type == BlockParasiteSapling.EnumType.INFESTED;
               if (!growable) {
                  e.setResult(Result.DENY);
               } else {
                  boolean grew = false;
                  if ((Integer)state.getValue(BlockParasiteSapling.STAGE) == 0) {
                     grew = world.setBlock(pos, state.setValue(BlockParasiteSapling.STAGE, 1), 4);
                  } else {
                     sap.generateTree(world, pos, state, rand);
                     grew = true;
                  }

                  e.setResult(grew ? Result.ALLOW : Result.DENY);
               }
            }
         }
      }
   }
}

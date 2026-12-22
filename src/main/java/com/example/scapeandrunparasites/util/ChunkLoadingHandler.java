package com.example.scapeandrunparasites.util;

import java.util.List;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public class ChunkLoadingHandler implements ForgeChunkManager.LoadingCallback {
   public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
      for(ForgeChunkManager.Ticket ticket : tickets) {
         CompoundNBT tag = ticket.getModData();
         if (tag.contains("x") && tag.contains("z") && tag.contains("e")) {
            int x = tag.getInt("x");
            int z = tag.getInt("z");
            ticket.bindEntity(world.getEntity(tag.getInt("e")));
            BlockPos pos = new BlockPos(x, 0, z);
            ChunkPos chunkPos = new ChunkPos(pos);
            ForgeChunkManager.forceChunk(ticket, chunkPos);
         }
      }

   }
}

package com.example.scapeandrunparasites.client.gui;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ContainerConsumedWorkbench extends ContainerWorkbench {
   private final World world;
   private final BlockPos pos;

   public ContainerConsumedWorkbench(InventoryPlayer playerInv, World world, BlockPos pos) {
      super(playerInv, world, pos);
      this.world = world;
      this.pos = pos;
   }

   public boolean func_75145_c(PlayerEntity playerIn) {
      return this.world.getBlockState(this.pos).getBlock() instanceof BlockWorkbench;
   }
}

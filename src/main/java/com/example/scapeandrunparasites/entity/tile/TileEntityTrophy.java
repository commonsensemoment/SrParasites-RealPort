package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.nbt.CompoundNBT;

public class TileEntityTrophy extends TileEntity {
   public TileEntityTrophy() {
      super(SRPBlocks.TROPHY_TILE.get());
   }

   public transient Entity cachedRenderEntity;

   public CompoundNBT save(CompoundNBT compound) {
      super.save(compound);
      return compound;
   }

   public void load(CompoundNBT compound) {
      super.load(compound);
   }
}

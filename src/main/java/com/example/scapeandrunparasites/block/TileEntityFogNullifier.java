package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.nbt.CompoundNBT;

public class TileEntityFogNullifier extends TileEntity {
   public TileEntityFogNullifier() {
      super(SRPBlocks.FOG_NULLIFIER_TILE.get());
   }

   private int usesRemaining = 0;

   public int getUsesRemaining() {
      return this.usesRemaining;
   }

   public void setUsesRemaining(int uses) {
      this.usesRemaining = Math.max(0, uses);
   }

   public CompoundNBT save(CompoundNBT compound) {
      super.save(compound);
      compound.putInt("UsesRemaining", this.usesRemaining);
      return compound;
   }

   public void load(CompoundNBT compound) {
      super.load(compound);
      this.usesRemaining = compound.getInt("UsesRemaining");
   }
}

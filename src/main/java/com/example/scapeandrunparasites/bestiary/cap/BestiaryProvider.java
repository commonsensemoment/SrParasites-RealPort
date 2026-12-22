package com.example.scapeandrunparasites.bestiary.cap;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraftforge.common.capabilities.Capability;

public class BestiaryProvider implements ICapabilitySerializable<CompoundNBT> {
   private final IBestiaryProgress impl = new BestiaryProgress();

   public boolean hasCapability(Capability<?> capability, Direction facing) {
      return capability == BestiaryCapability.CAP;
   }

   public <T> T getCapability(Capability<T> capability, Direction facing) {
      return (T)(capability == BestiaryCapability.CAP ? this.impl : null);
   }

   public CompoundNBT serializeNBT() {
      return this.impl.serializeNBT();
   }

   public void deserializeNBT(CompoundNBT nbt) {
      this.impl.deserializeNBT(nbt);
   }
}

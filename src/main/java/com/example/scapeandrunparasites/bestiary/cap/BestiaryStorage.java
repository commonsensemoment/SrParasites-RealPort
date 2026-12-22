package com.example.scapeandrunparasites.bestiary.cap;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraftforge.common.capabilities.Capability;

public class BestiaryStorage implements Capability.IStorage<IBestiaryProgress> {
   public INBT writeNBT(Capability<IBestiaryProgress> cap, IBestiaryProgress inst, Direction side) {
      return inst == null ? new CompoundNBT() : inst.serializeNBT();
   }

   public void readNBT(Capability<IBestiaryProgress> cap, IBestiaryProgress inst, Direction side, INBT nbt) {
      if (inst != null && nbt instanceof CompoundNBT) {
         inst.deserializeNBT((CompoundNBT)nbt);
      }

   }
}

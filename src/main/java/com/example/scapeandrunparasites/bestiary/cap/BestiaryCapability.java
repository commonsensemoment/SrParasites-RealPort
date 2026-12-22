package com.example.scapeandrunparasites.bestiary.cap;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraftforge.common.capabilities.Capability;

public final class BestiaryCapability {
   @CapabilityInject(IBestiaryProgress.class)
   public static final Capability<IBestiaryProgress> CAP = null;

   private BestiaryCapability() {
   }

   public static void register() {
      CapabilityManager.INSTANCE.register(IBestiaryProgress.class, new Storage(), BestiaryProgress::new);
   }

   public static class Storage implements Capability.IStorage<IBestiaryProgress> {
      public INBT writeNBT(Capability<IBestiaryProgress> cap, IBestiaryProgress inst, Direction side) {
         return inst.serializeNBT();
      }

      public void readNBT(Capability<IBestiaryProgress> cap, IBestiaryProgress inst, Direction side, INBT nbt) {
         if (nbt instanceof CompoundNBT) {
            inst.deserializeNBT((CompoundNBT)nbt);
         }

      }
   }
}

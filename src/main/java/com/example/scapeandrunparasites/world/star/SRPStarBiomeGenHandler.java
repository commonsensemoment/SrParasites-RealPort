package com.example.scapeandrunparasites.world.star;

import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPStarBiomeGenHandler {
   @SubscribeEvent
   public void onInitBiomeGens(WorldTypeEvent.InitBiomeGens event) {
      GenLayer[] original = event.getOriginalBiomeGens();
      GenLayer[] replaced = new GenLayer[original.length];

      for(int i = 0; i < original.length; ++i) {
         if (original[i] != null) {
            replaced[i] = new GenLayerSRPDynamicStar(7231L + (long)i, original[i]);
            replaced[i].func_75905_a(event.getSeed());
         }
      }

      event.setNewBiomeGens(replaced);
   }
}

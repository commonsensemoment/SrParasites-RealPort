package com.example.scapeandrunparasites.world.star;

import com.example.scapeandrunparasites.world.SRPWorldEntitySpawner;

public class GenLayerSRPStarRouter extends GenLayer {
   private final GenLayer normalLayer;
   private final GenLayer coldLayer;
   private final GenLayer warmLayer;

   public GenLayerSRPStarRouter(long seed, GenLayer parent) {
      super(seed);
      this.field_75909_a = parent;
      this.normalLayer = parent;
      this.coldLayer = new GenLayerSRPColdStar(seed + 101L, parent);
      this.warmLayer = new GenLayerSRPWarmStar(seed + 202L, parent);
   }

   public void func_75905_a(long seed) {
      super.func_75905_a(seed);
      if (this.normalLayer != null) {
         this.normalLayer.func_75905_a(seed);
      }

      if (this.coldLayer != null) {
         this.coldLayer.func_75905_a(seed);
      }

      if (this.warmLayer != null) {
         this.warmLayer.func_75905_a(seed);
      }

   }

   public int[] func_75904_a(int areaX, int areaY, int areaWidth, int areaHeight) {
      int starType = SRPWorldEntitySpawner.starType;
      if (starType == 1) {
         return this.coldLayer.func_75904_a(areaX, areaY, areaWidth, areaHeight);
      } else {
         return starType == 2 ? this.warmLayer.func_75904_a(areaX, areaY, areaWidth, areaHeight) : this.normalLayer.func_75904_a(areaX, areaY, areaWidth, areaHeight);
      }
   }
}

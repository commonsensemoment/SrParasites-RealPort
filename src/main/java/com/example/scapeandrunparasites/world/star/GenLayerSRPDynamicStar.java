package com.example.scapeandrunparasites.world.star;


public class GenLayerSRPDynamicStar extends GenLayer {
   private final GenLayer original;
   private final GenLayer cold;
   private final GenLayer warm;

   public GenLayerSRPDynamicStar(long seed, GenLayer parent) {
      super(seed);
      this.field_75909_a = parent;
      this.original = parent;
      this.cold = new GenLayerSRPColdStar(seed ^ 25214903917L, parent);
      this.warm = new GenLayerSRPWarmStar(seed ^ 11L, parent);
   }

   public void func_75905_a(long seed) {
      super.func_75905_a(seed);
      this.cold.func_75905_a(seed);
      this.warm.func_75905_a(seed);
   }

   public int[] func_75904_a(int areaX, int areaY, int areaWidth, int areaHeight) {
      int starType = SRPStarWorldEvents.getActiveStarTypeForGeneration();
      if (starType == 1) {
         return this.cold.func_75904_a(areaX, areaY, areaWidth, areaHeight);
      } else {
         return starType == 2 ? this.warm.func_75904_a(areaX, areaY, areaWidth, areaHeight) : this.original.func_75904_a(areaX, areaY, areaWidth, areaHeight);
      }
   }
}

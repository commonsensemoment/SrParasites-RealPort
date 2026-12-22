package com.example.scapeandrunparasites.client.world;


public final class SRPClientStarWorldState {
   private static volatile int starType = -1;

   private SRPClientStarWorldState() {
   }

   public static void setStarType(int type) {
      if (type >= 0 && type <= 2) {
         starType = type;
      } else {
         starType = -1;
      }
   }

   public static int getStarType() {
      return starType;
   }

   public static boolean isKnown() {
      return starType >= 0;
   }

   public static boolean isCold() {
      return starType == 1;
   }

   public static boolean isWarm() {
      return starType == 2;
   }

   public static void reset() {
      starType = -1;
   }
}

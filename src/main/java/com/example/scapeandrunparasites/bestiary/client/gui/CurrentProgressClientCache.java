package com.example.scapeandrunparasites.bestiary.client.gui;

import net.minecraft.nbt.CompoundNBT;

public final class CurrentProgressClientCache {
   public static boolean hasData = false;
   public static int dimension = 0;
   public static int phase = 0;
   public static int udl = 0;
   public static boolean phaseUnlocked = false;
   public static boolean udUnlocked = false;
   public static double phasePassiveGain = (double)0.0F;
   public static double phaseReinforcementChance = (double)0.0F;
   public static double phaseCothSpawnChance = (double)0.0F;
   public static double phaseCropStuntChance = (double)0.0F;
   public static int phaseSleepPenalty = 0;
   public static double beckonStageIGrowPenalty = (double)1.0F;
   public static double beckonStageIIGrowPenalty = (double)1.0F;
   public static double beckonStageIIIGrowPenalty = (double)1.0F;
   public static int udDislodgmentLevel = 1;
   public static int udMergeLevel = 1;
   public static int udCollectiveConsciousnessLevel = 2;
   public static int udScentLevel = 2;
   public static int udVectorlessLevel = 2;
   public static int udNestsLevel = 3;
   public static int udVariantsLevel = 3;
   public static int udColoniesLevel = 4;
   public static int udHivesLevel = 4;
   public static int udNodesLevel = 4;
   public static double udMobChance = (double)0.5F;

   private CurrentProgressClientCache() {
   }

   public static void read(CompoundNBT tag) {
      if (tag != null) {
         dimension = tag.getInt("dimension");
         phase = tag.getInt("phase");
         udl = tag.getInt("udl");
         phaseUnlocked = tag.getBoolean("phaseUnlocked");
         udUnlocked = tag.getBoolean("udUnlocked");
         phasePassiveGain = tag.getDouble("phasePassiveGain");
         phaseReinforcementChance = tag.getDouble("phaseReinforcementChance");
         phaseCothSpawnChance = tag.getDouble("phaseCothSpawnChance");
         phaseCropStuntChance = tag.getDouble("phaseCropStuntChance");
         phaseSleepPenalty = tag.getInt("phaseSleepPenalty");
         beckonStageIGrowPenalty = tag.getDouble("beckonStageIGrowPenalty");
         beckonStageIIGrowPenalty = tag.getDouble("beckonStageIIGrowPenalty");
         beckonStageIIIGrowPenalty = tag.getDouble("beckonStageIIIGrowPenalty");
         udDislodgmentLevel = tag.getInt("udDislodgmentLevel");
         udMergeLevel = tag.getInt("udMergeLevel");
         udCollectiveConsciousnessLevel = tag.getInt("udCollectiveConsciousnessLevel");
         udScentLevel = tag.getInt("udScentLevel");
         udVectorlessLevel = tag.getInt("udVectorlessLevel");
         udNestsLevel = tag.getInt("udNestsLevel");
         udVariantsLevel = tag.getInt("udVariantsLevel");
         udColoniesLevel = tag.getInt("udColoniesLevel");
         udHivesLevel = tag.getInt("udHivesLevel");
         udNodesLevel = tag.getInt("udNodesLevel");
         udMobChance = tag.getDouble("udMobChance");
         hasData = true;
      }
   }
}

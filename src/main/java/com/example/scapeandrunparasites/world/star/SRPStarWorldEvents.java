package com.example.scapeandrunparasites.world.star;

import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldEntitySpawner;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPStarWorldEvents {
   private static boolean creatingWorld = false;
   private static int pendingCreationStarType = 0;
   private static boolean pendingCreationMushroomTrees = false;
   private static boolean pendingCreationFracturedTerrain = false;

   public static void markCreatingWorld() {
      markCreatingWorld(SRPWorldEntitySpawner.starType, false, false);
   }

   public static void markCreatingWorld(int starType) {
      markCreatingWorld(starType, false, false);
   }

   public static void markCreatingWorld(int starType, boolean mushroomTreesEnabled) {
      markCreatingWorld(starType, mushroomTreesEnabled, false);
   }

   public static void markCreatingWorld(int starType, boolean mushroomTreesEnabled, boolean fracturedTerrainEnabled) {
      creatingWorld = true;
      pendingCreationStarType = sanitizeStarType(starType);
      pendingCreationMushroomTrees = pendingCreationStarType == 1 && mushroomTreesEnabled;
      pendingCreationFracturedTerrain = pendingCreationStarType == 1 && fracturedTerrainEnabled;
      SRPWorldEntitySpawner.starType = pendingCreationStarType;
   }

   public static int getActiveStarTypeForGeneration() {
      return creatingWorld ? pendingCreationStarType : sanitizeStarType(SRPWorldEntitySpawner.starType);
   }

   private static int sanitizeStarType(int starType) {
      return starType >= 0 && starType <= 2 ? starType : 0;
   }

   @SubscribeEvent
   public void onWorldLoad(WorldEvent.Load event) {
      World world = event.getWorld();
      if (world != null && !world.isClientSide && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
         SRPStarWorldData data = SRPStarWorldData.get(world);
         if (creatingWorld) {
            data.setStarType(pendingCreationStarType);
            data.setMushroomTreesEnabled(pendingCreationStarType == 1 && pendingCreationMushroomTrees);
            data.setFracturedTerrainEnabled(pendingCreationFracturedTerrain);
            SRPWorldEntitySpawner.starType = pendingCreationStarType;
            creatingWorld = false;
            pendingCreationMushroomTrees = false;
            pendingCreationFracturedTerrain = false;
         } else {
            SRPWorldEntitySpawner.starType = data.getStarType();
         }

      }
   }

   @SubscribeEvent
   public void onWorldTick(TickEvent.WorldTickEvent event) {
      if (event.phase == Phase.END) {
         World world = event.world;
         if (world != null && !world.isClientSide && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
            if (creatingWorld) {
               SRPWorldEntitySpawner.starType = pendingCreationStarType;
            } else {
               SRPStarWorldData data = SRPStarWorldData.get(world);
               if (data.getStarType() != SRPWorldEntitySpawner.starType) {
                  SRPWorldEntitySpawner.starType = data.getStarType();
               }

            }
         }
      }
   }
}

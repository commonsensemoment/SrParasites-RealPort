package com.example.scapeandrunparasites.world.spawner;

import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.World;

public class MobCaps {
   Set<MobCap> mobCaps = new HashSet();

   public int getMobCapForDimension(int dimensionId) {
      for(MobCap mobCap : this.mobCaps) {
         if (mobCap.getDimensionId() == dimensionId) {
            return mobCap.getMobCap();
         }
      }

      return SRPConfig.worldMobCap;
   }

   public void initializeMobCaps(Set<Integer> dimensionIds) {
      for(int dimensionId : dimensionIds) {
         this.mobCaps.add(new MobCap(SRPConfig.worldMobCap, dimensionId));
      }

   }

   public void initializeMobCapsForWorlds(Set<World> worlds) {
      for(World world : worlds) {
         this.mobCaps.add(new MobCap(SRPConfig.worldMobCap, SRPSaveData.getDimId(world)));
      }

   }

   public void updateMobCapForDimension(int dimensionId, World world) {
      for(MobCap mobCap : this.mobCaps) {
         if (mobCap.getDimensionId() == dimensionId) {
            mobCap.updateMobCap(world);
            return;
         }
      }

      MobCap newMobCap = new MobCap(SRPConfig.worldMobCap, dimensionId);
      newMobCap.updateMobCap(world);
      this.mobCaps.add(newMobCap);
   }

   public void updateAllMobCaps(Set<World> worlds) {
      for(World world : worlds) {
         this.updateMobCapForDimension(SRPSaveData.getDimId(world), world);
      }

   }

   public static class MobCap {
      private int mobCap;
      private int dimensionId;

      public MobCap(int mobCap, int dimensionId) {
         this.mobCap = mobCap;
         this.dimensionId = dimensionId;
      }

      public void updateMobCap(World world) {
         int playerCount = world.players.size();
         this.setMobCap(SRPConfig.worldMobCap + playerCount * SRPConfig.worldMobCapPlusPlayer);
      }

      public int getDimensionId() {
         return this.dimensionId;
      }

      public void setDimensionId(int dimensionId) {
         this.dimensionId = dimensionId;
      }

      public int getMobCap() {
         return this.mobCap;
      }

      public void setMobCap(int mobCap) {
         this.mobCap = mobCap;
      }
   }
}

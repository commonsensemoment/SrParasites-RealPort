package com.example.scapeandrunparasites.world.star;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class GenLayerSRPWarmStar extends GenLayerSRPStarBase {
   private static final int OCEAN;
   private static final int DEEP_OCEAN;
   private static final int FROZEN_OCEAN;
   private static final int RIVER;
   private static final int BEACH;
   private static final int COLD_BEACH;
   private static final int STONE_BEACH;
   private static final int PLAINS;
   private static final int DESERT;
   private static final int DESERT_HILLS;
   private static final int SAVANNA;
   private static final int SAVANNA_PLATEAU;
   private static final int MESA;
   private static final int MESA_ROCK;
   private static final int MESA_CLEAR_ROCK;
   private static final int FOREST;
   private static final int FOREST_HILLS;
   private static final int BIRCH_FOREST;
   private static final int BIRCH_FOREST_HILLS;
   private static final int ROOFED_FOREST;
   private static final int TAIGA;
   private static final int TAIGA_HILLS;
   private static final int COLD_TAIGA;
   private static final int COLD_TAIGA_HILLS;
   private static final int EXTREME_HILLS;
   private static final int EXTREME_HILLS_EDGE;
   private static final int EXTREME_HILLS_WITH_TREES;
   private static final int SWAMPLAND;
   private static final int JUNGLE;
   private static final int JUNGLE_HILLS;
   private static final int JUNGLE_EDGE;
   private static final int MUSHROOM_ISLAND;
   private static final int MUSHROOM_ISLAND_SHORE;

   public GenLayerSRPWarmStar(long seed, GenLayer parent) {
      super(seed, parent);
   }

   public int[] func_75904_a(int areaX, int areaY, int areaWidth, int areaHeight) {
      int[] input = this.field_75909_a.func_75904_a(areaX, areaY, areaWidth, areaHeight);
      int[] output = IntCache.func_76445_a(areaWidth * areaHeight);

      for(int z = 0; z < areaHeight; ++z) {
         for(int x = 0; x < areaWidth; ++x) {
            int index = x + z * areaWidth;
            output[index] = this.convertBiome(input[index]);
         }
      }

      return output;
   }

   private int convertBiome(int biomeId) {
      if (biomeId == RIVER) {
         return DESERT;
      } else if (biomeId != OCEAN && biomeId != DEEP_OCEAN && biomeId != FROZEN_OCEAN) {
         if (biomeId != BEACH && biomeId != COLD_BEACH && biomeId != MUSHROOM_ISLAND_SHORE) {
            if (biomeId == PLAINS) {
               return SAVANNA;
            } else if (biomeId != FOREST && biomeId != BIRCH_FOREST && biomeId != ROOFED_FOREST && biomeId != TAIGA && biomeId != COLD_TAIGA && biomeId != JUNGLE && biomeId != JUNGLE_EDGE && biomeId != SWAMPLAND) {
               if (biomeId != FOREST_HILLS && biomeId != BIRCH_FOREST_HILLS && biomeId != TAIGA_HILLS && biomeId != COLD_TAIGA_HILLS && biomeId != JUNGLE_HILLS) {
                  if (biomeId != EXTREME_HILLS && biomeId != EXTREME_HILLS_EDGE && biomeId != EXTREME_HILLS_WITH_TREES) {
                     if (biomeId == DESERT) {
                        return DESERT;
                     } else if (biomeId == DESERT_HILLS) {
                        return DESERT_HILLS;
                     } else if (biomeId == SAVANNA) {
                        return SAVANNA;
                     } else if (biomeId == SAVANNA_PLATEAU) {
                        return SAVANNA_PLATEAU;
                     } else if (biomeId != MESA && biomeId != MUSHROOM_ISLAND) {
                        if (biomeId == MESA_ROCK) {
                           return MESA_ROCK;
                        } else {
                           return biomeId == MESA_CLEAR_ROCK ? MESA_CLEAR_ROCK : SAVANNA;
                        }
                     } else {
                        return MESA;
                     }
                  } else {
                     return MESA_ROCK;
                  }
               } else {
                  return SAVANNA_PLATEAU;
               }
            } else {
               return SAVANNA;
            }
         } else {
            return STONE_BEACH;
         }
      } else {
         return MESA;
      }
   }

   static {
      OCEAN = Biome.get(Biomes.field_76771_b);
      DEEP_OCEAN = Biome.get(Biomes.field_150575_M);
      FROZEN_OCEAN = Biome.get(Biomes.field_76776_l);
      RIVER = Biome.get(Biomes.field_76781_i);
      BEACH = Biome.get(Biomes.field_76787_r);
      COLD_BEACH = Biome.get(Biomes.field_150577_O);
      STONE_BEACH = Biome.get(Biomes.field_150576_N);
      PLAINS = Biome.get(Biomes.PLAINS);
      DESERT = Biome.get(Biomes.field_76769_d);
      DESERT_HILLS = Biome.get(Biomes.field_76786_s);
      SAVANNA = Biome.get(Biomes.field_150588_X);
      SAVANNA_PLATEAU = Biome.get(Biomes.field_150587_Y);
      MESA = Biome.get(Biomes.field_150589_Z);
      MESA_ROCK = Biome.get(Biomes.field_150607_aa);
      MESA_CLEAR_ROCK = Biome.get(Biomes.field_150608_ab);
      FOREST = Biome.get(Biomes.field_76767_f);
      FOREST_HILLS = Biome.get(Biomes.field_76785_t);
      BIRCH_FOREST = Biome.get(Biomes.field_150583_P);
      BIRCH_FOREST_HILLS = Biome.get(Biomes.field_150582_Q);
      ROOFED_FOREST = Biome.get(Biomes.field_150585_R);
      TAIGA = Biome.get(Biomes.field_76768_g);
      TAIGA_HILLS = Biome.get(Biomes.field_76784_u);
      COLD_TAIGA = Biome.get(Biomes.field_150584_S);
      COLD_TAIGA_HILLS = Biome.get(Biomes.field_150579_T);
      EXTREME_HILLS = Biome.get(Biomes.field_76770_e);
      EXTREME_HILLS_EDGE = Biome.get(Biomes.field_76783_v);
      EXTREME_HILLS_WITH_TREES = Biome.get(Biomes.field_150580_W);
      SWAMPLAND = Biome.get(Biomes.field_76780_h);
      JUNGLE = Biome.get(Biomes.field_76782_w);
      JUNGLE_HILLS = Biome.get(Biomes.field_76792_x);
      JUNGLE_EDGE = Biome.get(Biomes.field_150574_L);
      MUSHROOM_ISLAND = Biome.get(Biomes.field_76789_p);
      MUSHROOM_ISLAND_SHORE = Biome.get(Biomes.field_76788_q);
   }
}

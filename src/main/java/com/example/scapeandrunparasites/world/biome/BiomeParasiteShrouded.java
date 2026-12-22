package com.example.scapeandrunparasites.world.biome;

import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.block.BlockParasiteSapling;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteMouth;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteSpine;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTallFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTenFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BiomeParasiteShrouded extends BiomeParasiteBase {
   public static WorldGenAbstractTree treeP = new WorldGenParasiteTree(false);
   public static WorldGenAbstractTree treePT = new WorldGenParasiteTreeThin(false);
   public WorldGenerator grassP1;
   public WorldGenerator grassP2;

   public BiomeParasiteShrouded() {
      super((new Biome.BiomeProperties("Parasite Biome Shrouded")).func_185398_c(0.13F).func_185400_d(0.5F));
      this.grassP1 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 1);
      this.grassP2 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.POP, 2);
      this.field_76760_I.field_76832_z = 1;
      this.field_76760_I.field_189870_A = 0.0F;
      this.field_76760_I.field_76803_B = 15;
      this.field_76760_I.field_76802_A = 4;
      this.field_76760_I.field_76804_C = 2;
      this.field_76760_I.field_76800_F = 15;
      this.field_76760_I.field_76807_J = 1;
   }

   public WorldGenAbstractTree func_150567_a(Random rand) {
      return rand.nextInt(3) == 0 ? treePT : treeP;
   }

   public WorldGenerator getRandomWorldGenForGrass(Random rand) {
      return rand.nextInt(2) == 0 ? this.grassP2 : this.grassP1;
   }

   public void func_180624_a(World worldIn, Random rand, BlockPos pos) {
      super.func_180624_a(worldIn, rand, pos);
   }

   public void func_180622_a(World worldIn, Random rand, ChunkPrimer chunkPrimerIn, int x, int z, double noiseVal) {
      super.func_180622_a(worldIn, rand, chunkPrimerIn, x, z, noiseVal);
      double d0 = (double)1.0F;
      if (d0 > (double)0.0F) {
         int i = x & 15;
         int j = z & 15;

         for(int k = 255; k >= 0; --k) {
            if (chunkPrimerIn.func_177856_a(j, k, i).getMaterial() != Material.AIR) {
               if (k == 62 && chunkPrimerIn.func_177856_a(j, k, i).getBlock() != Blocks.WATER) {
                  chunkPrimerIn.func_177855_a(j, k, i, field_185372_h);
               }
               break;
            }
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   public int func_76731_a(float currentTemperature) {
      return SRPConfigWorld.biomeOneSkyColor;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_180627_b(BlockPos blockPos) {
      return SRPConfigWorld.biomeOneGrassColor;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_180625_c(BlockPos blockPos) {
      return SRPConfigWorld.biomeOneFoliageColor;
   }

   public int getWaterColorMultiplier() {
      return SRPConfigWorld.biomeOneWaterColor;
   }

   public float getRedValue() {
      return SRPConfigWorld.biomeOneFogRed / 255.0F;
   }

   public float getGreenValue() {
      return SRPConfigWorld.biomeOneFogGreen / 255.0F;
   }

   public float getBlueValue() {
      return SRPConfigWorld.biomeOneFogBlue / 255.0F;
   }

   public String[] getBlockList() {
      return SRPConfigWorld.biomeOneBlockList;
   }

   public String getDirt() {
      return "srparasites:parasitestain:0";
   }

   public String getGravel() {
      return "srparasites:parasitestain:5";
   }

   public String getLog() {
      return "srparasites:parasitetrunk:0";
   }

   public String getStone() {
      return "srparasites:parasiterubble:2";
   }

   public String getCobblestone() {
      return "srparasites:parasiterubble:0";
   }

   public String getSand() {
      return "srparasites:parasitestain:1";
   }

   public String getSandstone() {
      return "srparasites:parasiterubble:1";
   }

   public String getLeaves() {
      return "minecraft:air:0";
   }

   public String getLeavesG() {
      return "minecraft:air:0";
   }

   public String getPlank() {
      return "srparasites:parasiteplank:0";
   }

   public String getBush() {
      return "srparasites:parasitebush:0";
   }

   public void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand) {
      double bonus = (double)0.0F;
      if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR && worldIn.getBlockState(pos).getMaterial() == Material.WATER) {
         pos = ParasiteEventEntity.getFloor(worldIn, pos, 10);
         bonus = 3.0E-5;
         if (pos == null) {
            return;
         }
      }

      if (rand.nextDouble() < 0.0015) {
         if (rand.nextDouble() < 0.2) {
            WorldGenAbstractTree gen = new WorldGenParasiteTreeThin(false);
            if (!gen.generate(worldIn, rand, pos) && worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
               worldIn.setBlock(pos, SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
            }

         } else {
            WorldGenAbstractTree gen = new WorldGenParasiteTree(false);
            if (!gen.generate(worldIn, rand, pos) && worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
               worldIn.setBlock(pos, SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREETHIN));
            }

         }
      } else if (rand.nextDouble() < 0.001) {
         WorldGenParasiteTallFlower gen = new WorldGenParasiteTallFlower(false);
         if (!gen.generate(worldIn, rand, pos) && worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
            worldIn.setBlock(pos, SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.FLOWERTALL));
         }

      } else if (rand.nextDouble() < 5.0E-4) {
         WorldGenParasiteSpine gen = new WorldGenParasiteSpine(false);
         if (!gen.generate(worldIn, rand, pos)) {
         }

      } else if (rand.nextDouble() < 1.0E-4) {
         WorldGenParasiteTenFlower gen = new WorldGenParasiteTenFlower(false);
         if (!gen.generate(worldIn, rand, pos)) {
         }

      } else if (rand.nextDouble() < 7.0E-5 + bonus) {
         WorldGenParasiteBall gen = new WorldGenParasiteBall(false);
         if (!gen.generate(worldIn, rand, pos)) {
         }

      } else if (rand.nextDouble() < 2.0E-5 + bonus) {
         WorldGenParasiteBigBall gen = new WorldGenParasiteBigBall(false);
         if (!gen.generate(worldIn, rand, pos)) {
         }

      } else {
         if (rand.nextInt(500) == 0) {
            WorldGenParasiteBush gen = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TENDRIL, 4);
            gen.generate(worldIn, rand, pos);
         }

         if (rand.nextInt(250) == 0) {
            switch (rand.nextInt(3)) {
               case 0:
                  WorldGenParasiteBush gen1 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.POP, 1);
                  gen1.generate(worldIn, rand, pos);
                  break;
               case 1:
                  WorldGenParasiteBush gen2 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 2);
                  gen2.generate(worldIn, rand, pos);
                  break;
               case 2:
                  WorldGenParasiteBush gen3 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TOOH, 3);
                  gen3.generate(worldIn, rand, pos);
            }
         }

         if (rand.nextDouble() < 3.0E-4) {
            WorldGenParasiteMouth gen = new WorldGenParasiteMouth(false);
            if (gen.generate(worldIn, rand, pos)) {
               return;
            }
         }

      }
   }

   public void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand) {
      if (worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
         worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
         pos = pos.below();
         if (worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
            worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
            pos = pos.below();
            if (rand.nextInt(2) == 0) {
               if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR) {
                  return;
               }

               worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
               pos = pos.below();
               if (rand.nextInt(2) == 0) {
                  if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR) {
                     return;
                  }

                  worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
                  pos = pos.below();
                  if (rand.nextInt(2) == 0) {
                     if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR) {
                        return;
                     }

                     worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
                  }
               }
            }

         }
      }
   }
}

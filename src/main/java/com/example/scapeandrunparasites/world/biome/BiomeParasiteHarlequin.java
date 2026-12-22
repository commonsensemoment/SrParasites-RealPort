package com.example.scapeandrunparasites.world.biome;

import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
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

public class BiomeParasiteHarlequin extends BiomeParasiteBase {
   public static WorldGenAbstractTree treeP = new WorldGenParasiteTree(false);
   public static WorldGenAbstractTree treePT = new WorldGenParasiteTreeThin(false);
   public WorldGenerator grassP1;
   public WorldGenerator grassP2;

   public BiomeParasiteHarlequin() {
      super((new Biome.BiomeProperties("Parasite Biome Harlequin")).func_185398_c(0.13F).func_185400_d(0.5F).func_185410_a(0.0F).func_185395_b(0.5F).func_185411_b());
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
      return SRPConfigWorld.biomeThreeSkyColor;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_180627_b(BlockPos blockPos) {
      return SRPConfigWorld.biomeThreeGrassColor;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_180625_c(BlockPos blockPos) {
      return SRPConfigWorld.biomeThreeFoliageColor;
   }

   public int getWaterColorMultiplier() {
      return SRPConfigWorld.biomeThreeWaterColor;
   }

   public float getRedValue() {
      return SRPConfigWorld.biomeThreeFogRed / 255.0F;
   }

   public float getGreenValue() {
      return SRPConfigWorld.biomeThreeFogGreen / 255.0F;
   }

   public float getBlueValue() {
      return SRPConfigWorld.biomeThreeFogBlue / 255.0F;
   }

   public String[] getBlockList() {
      return SRPConfigWorld.biomeThreeBlockList;
   }

   public String getDirt() {
      return "srparasites:harlequinn_grass:0";
   }

   public String getGravel() {
      return "srparasites:infestedsand:0";
   }

   public String getLog() {
      return "srparasites:parasitetrunk:0";
   }

   public String getStone() {
      return "srparasites:harleskinn_block:0";
   }

   public String getCobblestone() {
      return "srparasites:harleskinn_block:0";
   }

   public String getSand() {
      return "srparasites:harleskinn_block:0";
   }

   public String getSandstone() {
      return "srparasites:harleskinn_block:0";
   }

   public String getLeaves() {
      return "srparasites:alveoli:0";
   }

   public String getLeavesG() {
      return "srparasites:alveoli_growth:0";
   }

   public String getPlank() {
      return "srparasites:harleskinn_block:0";
   }

   public String getBush() {
      return "srparasites:alveoli_growth:0";
   }

   public void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand) {
   }

   public void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand) {
   }
}

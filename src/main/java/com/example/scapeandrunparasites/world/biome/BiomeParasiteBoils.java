package com.example.scapeandrunparasites.world.biome;

import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteGenAbstract;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeAbstract;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BiomeParasiteBoils {
   public static final WorldGenParasiteTreeAbstract treeP = new WorldGenParasiteTree(false);
   public static final WorldGenParasiteTreeAbstract treePT = new WorldGenParasiteTreeThin(false);
   public static final WorldGenParasiteGenAbstract grassP1 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 1);
   public static final WorldGenParasiteGenAbstract grassP2 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.POP, 2);

   public BiomeParasiteBoils() {
      super((new Biome.BiomeProperties("Parasite Biome Boils")).func_185398_c(0.13F).func_185400_d(0.5F));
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

   public static Biome create() {
      return BiomeParasite.createParasiteBiome(0.13F, 0.5F);
   }

   public static WorldGenParasiteTreeAbstract getRandomTreeFeature(Random rand) {
      return rand.nextInt(3) == 0 ? treePT : treeP;
   }

   public static WorldGenParasiteGenAbstract getRandomWorldGenForGrass(Random rand) {
      return rand.nextInt(2) == 0 ? grassP2 : grassP1;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_76731_a(float currentTemperature) {
      return SRPConfigWorld.biomeTwoSkyColor;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_180627_b(BlockPos blockPos) {
      return SRPConfigWorld.biomeTwoGrassColor;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_180625_c(BlockPos blockPos) {
      return SRPConfigWorld.biomeTwoFoliageColor;
   }

   public int getWaterColorMultiplier() {
      return SRPConfigWorld.biomeTwoWaterColor;
   }

   public float getRedValue() {
      return SRPConfigWorld.biomeTwoFogRed / 255.0F;
   }

   public float getGreenValue() {
      return SRPConfigWorld.biomeTwoFogGreen / 255.0F;
   }

   public float getBlueValue() {
      return SRPConfigWorld.biomeTwoFogBlue / 255.0F;
   }

   public String[] getBlockList() {
      return null;
   }

   public String getDirt() {
      return null;
   }

   public String getGravel() {
      return null;
   }

   public String getLog() {
      return null;
   }

   public String getStone() {
      return null;
   }

   public String getCobblestone() {
      return null;
   }

   public String getSand() {
      return null;
   }

   public String getSandstone() {
      return null;
   }

   public String getLeaves() {
      return null;
   }

   public String getLeavesG() {
      return null;
   }

   public String getPlank() {
      return null;
   }

   public String getBush() {
      return null;
   }

   public void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand) {
   }

   public void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand) {
   }
}


package com.example.scapeandrunparasites.world.biome;

import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteGenAbstract;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeAbstract;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import java.util.Random;
import net.minecraft.world.biome.Biome;

public class BiomeInfestedPlain {
   public static final WorldGenParasiteTreeAbstract treeP = new WorldGenParasiteTree(false);
   public static final WorldGenParasiteTreeAbstract treePT = new WorldGenParasiteTreeThin(false);
   public static final WorldGenParasiteGenAbstract grassP1 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 1);
   public static final WorldGenParasiteGenAbstract grassP2 = new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.POP, 2);

   public static Biome create() {
      return BiomeParasite.createParasiteBiome(0.13F, 0.5F);
   }

   public static WorldGenParasiteTreeAbstract getRandomTreeFeature(Random rand) {
      return rand.nextInt(3) == 0 ? treePT : treeP;
   }

   public static WorldGenParasiteGenAbstract getRandomWorldGenForGrass(Random rand) {
      return rand.nextInt(2) == 0 ? grassP2 : grassP1;
   }
}


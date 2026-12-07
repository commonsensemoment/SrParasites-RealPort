package com.example.scapeandrunparasites.world.biome;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.block.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;

public class BiomeParasite {
   public static ConfiguredSurfaceBuilder<SurfaceBuilderConfig> createParasiteSurfaceBuilder() {
      return SurfaceBuilder.DEFAULT.configured(new SurfaceBuilderConfig(
              SRPBlocks.ParasiteStain.get().defaultBlockState(),
              SRPBlocks.ParasiteStain.get().defaultBlockState(),
              Blocks.GRAVEL.defaultBlockState()
      ));
   }

   public static Biome createParasiteBiome(float depth, float scale) {
      MobSpawnInfo.Builder spawnBuilder = new MobSpawnInfo.Builder();
      BiomeGenerationSettings.Builder genBuilder = new BiomeGenerationSettings.Builder()
              .surfaceBuilder(createParasiteSurfaceBuilder());

      DefaultBiomeFeatures.addDefaultCarvers(genBuilder);
      DefaultBiomeFeatures.addDefaultUndergroundVariety(genBuilder);
      DefaultBiomeFeatures.addDefaultOres(genBuilder);
      DefaultBiomeFeatures.addSurfaceFreezing(genBuilder);

      BiomeParasiteDecorator.decorate(genBuilder);

      BiomeAmbience ambience = new BiomeAmbience.Builder()
              .waterColor(SRPConfigWorld.biomeWaterColor)
              .waterFogColor(SRPConfigWorld.biomeWaterColor)
              .fogColor(SRPConfigWorld.biomeSkyColor)
              .skyColor(SRPConfigWorld.biomeSkyColor)
              .grassColorOverride(SRPConfigWorld.biomeGrassColor)
              .foliageColorOverride(SRPConfigWorld.biomeFoliageColor)
              .build();

      return new Biome.Builder()
              .precipitation(Biome.RainType.RAIN)
              .biomeCategory(Biome.Category.PLAINS)
              .depth(depth)
              .scale(scale)
              .temperature(0.5F)
              .downfall(0.5F)
              .specialEffects(ambience)
              .mobSpawnSettings(spawnBuilder.build())
              .generationSettings(genBuilder.build())
              .build();
   }
}


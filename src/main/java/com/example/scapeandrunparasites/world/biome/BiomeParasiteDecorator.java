package com.example.scapeandrunparasites.world.biome;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import java.util.Random;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.Features;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.placement.AtSurfaceWithExtraConfig;
import net.minecraft.world.gen.placement.ChanceConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class BiomeParasiteDecorator {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, SRPMain.MOD_ID);

    public static final RegistryObject<Feature<NoFeatureConfig>> PARASITE_TREE_FEATURE = FEATURES.register("parasite_tree", () ->
            new Feature<NoFeatureConfig>(NoFeatureConfig.CODEC) {
                @Override
                public boolean place(ISeedReader reader, ChunkGenerator generator, Random rand, BlockPos pos, NoFeatureConfig config) {
                    if (reader instanceof World) {
                        return BiomeParasiteBoils.getRandomTreeFeature(rand).generate((World) reader, rand, pos);
                    }
                    return false;
                }
            });

    public static final RegistryObject<Feature<NoFeatureConfig>> PARASITE_BIG_BALL_FEATURE = FEATURES.register("parasite_big_ball", () ->
            new Feature<NoFeatureConfig>(NoFeatureConfig.CODEC) {
                @Override
                public boolean place(ISeedReader reader, ChunkGenerator generator, Random rand, BlockPos pos, NoFeatureConfig config) {
                    if (reader instanceof World) {
                        return (new WorldGenParasiteBigBall(false)).generate((World) reader, rand, pos);
                    }
                    return false;
                }
            });

    public static final RegistryObject<Feature<NoFeatureConfig>> PARASITE_BALL_FEATURE = FEATURES.register("parasite_ball", () ->
            new Feature<NoFeatureConfig>(NoFeatureConfig.CODEC) {
                @Override
                public boolean place(ISeedReader reader, ChunkGenerator generator, Random rand, BlockPos pos, NoFeatureConfig config) {
                    if (reader instanceof World) {
                        return (new WorldGenParasiteBall(false)).generate((World) reader, rand, pos);
                    }
                    return false;
                }
            });

    public static final RegistryObject<Feature<NoFeatureConfig>> PARASITE_VEGETATION_FEATURE = FEATURES.register("parasite_vegetation", () ->
            new Feature<NoFeatureConfig>(NoFeatureConfig.CODEC) {
                @Override
                public boolean place(ISeedReader reader, ChunkGenerator generator, Random rand, BlockPos pos, NoFeatureConfig config) {
                    if (!(reader instanceof World)) {
                        return false;
                    }
                    World world = (World) reader;
                    for (int l2 = 0; 4 > l2; ++l2) {
                        BlockPos blockpos1 = pos.offset(rand.nextInt(16), 0, rand.nextInt(16));
                        (new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 2)).generate(world, rand, blockpos1);
                    }
                    for (int i3 = 0; 15 > i3; ++i3) {
                        BlockPos blockpos1 = pos.offset(rand.nextInt(16), 0, rand.nextInt(16));
                        if (rand.nextInt(10) == 0) {
                            BiomeParasiteBoils.getRandomWorldGenForGrass(rand).generate(world, rand, blockpos1);
                        } else {
                            (new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TENDRIL, 4)).generate(world, rand, blockpos1);
                        }
                    }
                    for (int j3 = 0; 2 > j3; ++j3) {
                        BlockPos blockpos1 = pos.offset(rand.nextInt(16), 0, rand.nextInt(16));
                        (new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 2)).generate(world, rand, blockpos1);
                    }
                    for (int j5 = 0; 15 > j5; ++j5) {
                        BlockPos blockpos1 = pos.offset(rand.nextInt(16), 0, rand.nextInt(16));
                        (new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TENDRIL, 4)).generate(world, rand, blockpos1);
                    }
                    return true;
                }
            });

    private static ConfiguredFeature<?, ?> treeConfigured;
    private static ConfiguredFeature<?, ?> bigBallConfigured;
    private static ConfiguredFeature<?, ?> ballConfigured;
    private static ConfiguredFeature<?, ?> vegetationConfigured;

    private static ConfiguredFeature<?, ?> getOrRegister(String name, ConfiguredFeature<?, ?> feature) {
        ResourceLocation id = new ResourceLocation(SRPMain.MOD_ID, name);
        ConfiguredFeature<?, ?> existing = WorldGenRegistries.CONFIGURED_FEATURE.get(id);
        return existing != null ? existing : Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, id, feature);
    }

    public static void decorate(BiomeGenerationSettings.Builder genBuilder) {
    }

    public static void onBiomeLoading(final BiomeLoadingEvent event) {
        if (SRPBiomes.BIOME_PARASITE_KEY.location().equals(event.getName())) {
            if (treeConfigured == null) {
                treeConfigured = getOrRegister("parasite_tree", PARASITE_TREE_FEATURE.get().configured(NoFeatureConfig.INSTANCE)
                        .decorated(Features.Placements.HEIGHTMAP_SQUARE)
                        .decorated(Placement.COUNT_EXTRA.configured(new AtSurfaceWithExtraConfig(1, 0.1F, 1))));
                bigBallConfigured = getOrRegister("parasite_big_ball", PARASITE_BIG_BALL_FEATURE.get().configured(NoFeatureConfig.INSTANCE)
                        .decorated(Features.Placements.HEIGHTMAP_SQUARE)
                        .count(1));
                ballConfigured = getOrRegister("parasite_ball", PARASITE_BALL_FEATURE.get().configured(NoFeatureConfig.INSTANCE)
                        .decorated(Features.Placements.HEIGHTMAP_SQUARE)
                        .decorated(Placement.CHANCE.configured(new ChanceConfig(32))));
                vegetationConfigured = getOrRegister("parasite_vegetation", PARASITE_VEGETATION_FEATURE.get().configured(NoFeatureConfig.INSTANCE)
                        .decorated(Features.Placements.HEIGHTMAP_SQUARE)
                        .count(1));
            }
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, treeConfigured);
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, bigBallConfigured);
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, ballConfigured);
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, vegetationConfigured);
        }
    }
   protected BiomeParasiteBase biomeFather;

   public BiomeParasiteDecorator(BiomeParasiteBase biome) {
      this.biomeFather = biome;
   }
}


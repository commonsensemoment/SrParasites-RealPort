package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.biome.BiomeInfestedPlain;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPBiomes {
    public static final DeferredRegister<Biome> BIOMES =
            DeferredRegister.create(ForgeRegistries.BIOMES, SRPMain.MOD_ID);

    public static final RegistryObject<Biome> BIOME_PARASITE =
            BIOMES.register("biome_parasite", BiomeInfestedPlain::create);

    public static final RegistryKey<Biome> BIOME_PARASITE_KEY =
            RegistryKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(SRPMain.MOD_ID, "biome_parasite"));

    public static void init() {
        if (SRPConfigWorld.biomeRegster) {
            BiomeDictionary.addTypes(BIOME_PARASITE_KEY, BiomeDictionary.Type.SPOOKY);
            BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(BIOME_PARASITE_KEY, SRPConfigWorld.biomeweight));
        }
    }
}


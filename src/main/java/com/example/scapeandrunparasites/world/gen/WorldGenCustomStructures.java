package com.example.scapeandrunparasites.world.gen;

import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteGenAbstract;
import com.example.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class WorldGenCustomStructures {
    public void generate(Random random, int chunkX, int chunkZ, World world) {
    }

    @SuppressWarnings("unused")
    private void generateStructure(WorldGenParasiteGenAbstract generator, World world, Random random, int chunkX, int chunkZ, int chance, Block topBlock, Class<?>... classes) {
        ArrayList<Class<?>> classList = new ArrayList<Class<?>>(Arrays.asList(classes));
        int x = chunkX * 16 + random.nextInt(15);
        int z = chunkZ * 16 + random.nextInt(15);
        int y = calculateHeight(world, x, z, topBlock);
        BlockPos pos = new BlockPos(x, y, z);
        Class<?> biome = world.getBiome(pos).getClass();
        boolean debug = true;
        boolean isFlat = world instanceof ServerWorld && ((ServerWorld) world).isFlat();
        if ((!isFlat || debug) && (classList.contains(biome) || debug) && random.nextInt(chance) == 0) {
            generator.generate(world, random, pos);
        }
    }

    private static int calculateHeight(World world, int x, int z, Block topBlock) {
        int y = world.getMaxBuildHeight();

        Block block;
        for (boolean flag = false; !flag && y-- >= 0; flag = block == topBlock) {
            block = world.getBlockState(new BlockPos(x, y, z)).getBlock();
        }

        return y;
    }

   public static void generateInPosition(WorldGenStructure generator, Random random, World world, BlockPos pos, int offsetX, int offsetY, int offsetZ) {
      generator.generate(world, random, new BlockPos(pos.getX() + offsetX, pos.getY() + offsetY, pos.getZ() + offsetZ));
   }
}

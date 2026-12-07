package com.example.scapeandrunparasites.world.gen.structure;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;
import net.minecraft.world.server.ServerWorld;

public class WorldGenStructure {
    public static String structureName;

    public WorldGenStructure(String name) {
        structureName = name;
    }

    public boolean generate(World worldIn, Random rand, BlockPos position) {
        generate(worldIn, position);
        return true;
    }

    public static void generate(World world, BlockPos pos) {
        if (world instanceof ServerWorld) {
            ServerWorld worldServer = (ServerWorld) world;
            TemplateManager manager = worldServer.getStructureManager();
            ResourceLocation location = new ResourceLocation("srparasites", structureName);
            Template template = manager.get(location);
            if (template != null) {
                BlockState state = world.getBlockState(pos);
                world.sendBlockUpdated(pos, state, state, 3);
                PlacementSettings setting = (new PlacementSettings())
                        .setChunkPos((ChunkPos) null)
                        .setIgnoreEntities(false)
                        .setMirror(Mirror.NONE)
                        .setRotation(Rotation.NONE);
                template.placeInWorldChunk(worldServer, pos, setting, worldServer.random);
            }
        }
    }
}
